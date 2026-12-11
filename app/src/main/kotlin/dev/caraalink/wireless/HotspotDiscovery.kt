package dev.caraalink.wireless

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import dev.caraalink.link.SocketTransport
import java.io.IOException
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.util.Collections
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Finds the car on the phone's own hotspot. Ported from AA Bridge 1.4.5, where it was
 * decompiled from the release APK.
 *
 * The car joins the hotspot and takes a private address, so it is found two ways: its
 * `_EasyConn._tcp` mDNS record, or a TCP probe of every host on the hotspot subnet.
 */
object HotspotDiscovery {
    const val CONNECT_TIMEOUT_MS = 350
    const val MDNS_TIMEOUT_MS = 5_000L
    const val SCAN_BUDGET_MS = 20_000L
    const val SCAN_THREADS = 32
    const val SERVICE_TYPE = "_EasyConn._tcp."

    /** Ports the car answers on: its mDNS-advertised port, the hello port, and the PXC port. */
    val HELLO_PORTS: List<Int> = listOf(10931, CarHello.PORT, SocketTransport.PXC_PORT)

    /** What phones name the interface their hotspot runs on: wlan2 on a Poco F7, swlan0 on Samsung, ap0 elsewhere. */
    private val HOTSPOT_PREFIXES = listOf("wlan", "swlan", "softap", "ap")

    data class LocalNetwork(val iface: String, val address: Inet4Address) {
        val host: String get() = address.hostAddress.orEmpty()
    }

    /** An interface Android lists as a network, and whether that network offers internet. */
    internal data class ListedNetwork(val iface: String, val internet: Boolean)

    data class CarEndpoint(val host: String, val port: Int)

    /** Where the car is, and which of our own addresses to send the hello from. */
    data class Found(val endpoint: CarEndpoint, val local: Inet4Address)

    /** The phone's own hotspot, or empty while it is off. */
    fun hotspotNetworks(context: Context): List<LocalNetwork> = hotspotsAmong(privateNetworks(), listedNetworks(context))

    /**
     * The phone's own hotspot hands out internet instead of getting it: Android 16 lists it without the
     * internet capability, older versions do not list it at all. A Wi-Fi the phone joined has the capability.
     */
    internal fun hotspotsAmong(networks: List<LocalNetwork>, listed: List<ListedNetwork>): List<LocalNetwork> {
        val joined = listed.filter { it.internet }.map { it.iface }
        return networks.filter { n -> n.iface !in joined && HOTSPOT_PREFIXES.any { n.iface.startsWith(it) } }
    }

    private fun privateNetworks(): List<LocalNetwork> = runCatching {
        Collections.list(NetworkInterface.getNetworkInterfaces())
            .filter { it.isUp && !it.isLoopback }
            .flatMap { iface ->
                Collections.list(iface.inetAddresses)
                    .filterIsInstance<Inet4Address>()
                    .filter { SocketTransport.isPrivateAddress(it) }
                    .map { LocalNetwork(iface.name, it) }
            }
    }.getOrDefault(emptyList())

    @Suppress("DEPRECATION")
    private fun listedNetworks(context: Context): List<ListedNetwork> = runCatching {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        cm.allNetworks.mapNotNull { network ->
            val iface = cm.getLinkProperties(network)?.interfaceName ?: return@mapNotNull null
            val internet = cm.getNetworkCapabilities(network)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            ListedNetwork(iface, internet ?: true)
        }
    }.getOrDefault(emptyList())

    /** Every host on the /24 of [address], except the phone itself. */
    fun hostsToScan(address: Inet4Address): List<String> {
        val bytes = address.address
        val prefix = "${bytes[0].toInt() and 0xff}.${bytes[1].toInt() and 0xff}.${bytes[2].toInt() and 0xff}"
        val own = bytes[3].toInt() and 0xff
        return (1..254).filter { it != own }.map { "$prefix.$it" }
    }

    fun isOpen(host: String, port: Int, timeoutMs: Int = CONNECT_TIMEOUT_MS): Boolean =
        try {
            Socket().use { it.connect(InetSocketAddress(host, port), timeoutMs) }
            true
        } catch (e: IOException) {
            false
        }

    /** Probes every host on [network] for a car port, in parallel and within [SCAN_BUDGET_MS]. */
    fun sweep(network: LocalNetwork, cancelled: () -> Boolean): CarEndpoint? {
        val pool = Executors.newFixedThreadPool(SCAN_THREADS) { r -> Thread(r, "hotspot-sweep").apply { isDaemon = true } }
        try {
            val tasks = hostsToScan(network.address).map { host ->
                Callable<CarEndpoint?> {
                    HELLO_PORTS.firstOrNull { port -> !cancelled() && isOpen(host, port) }?.let { CarEndpoint(host, it) }
                }
            }
            return pool.invokeAll(tasks, SCAN_BUDGET_MS, TimeUnit.MILLISECONDS)
                .mapNotNull { runCatching { it.get() }.getOrNull() }
                .firstOrNull()
        } finally {
            pool.shutdownNow()
        }
    }

    /** Waits up to [timeoutMs] for the car's `_EasyConn._tcp` record. */
    fun mdnsLookup(context: Context, timeoutMs: Long, log: (String) -> Unit): CarEndpoint? {
        val nsd = context.getSystemService(NsdManager::class.java) ?: return null
        val found = AtomicReference<CarEndpoint?>(null)
        val done = CountDownLatch(1)
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(type: String) = log("mDNS: looking for $type")
            override fun onDiscoveryStopped(type: String) {}
            override fun onStartDiscoveryFailed(type: String, code: Int) {
                log("mDNS: start failed $code")
                done.countDown()
            }
            override fun onStopDiscoveryFailed(type: String, code: Int) {}
            override fun onServiceLost(s: NsdServiceInfo) {}
            override fun onServiceFound(s: NsdServiceInfo) {
                @Suppress("DEPRECATION")
                nsd.resolveService(s, object : NsdManager.ResolveListener {
                    override fun onResolveFailed(s: NsdServiceInfo, code: Int) = log("mDNS: resolve failed $code")
                    override fun onServiceResolved(s: NsdServiceInfo) {
                        @Suppress("DEPRECATION")
                        val host = s.host?.hostAddress ?: return
                        log("mDNS: '${s.serviceName}' at $host:${s.port}")
                        if (found.compareAndSet(null, CarEndpoint(host, s.port))) done.countDown()
                    }
                })
            }
        }
        nsd.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        try {
            done.await(timeoutMs, TimeUnit.MILLISECONDS)
        } finally {
            runCatching { nsd.stopServiceDiscovery(listener) }
        }
        return found.get()
    }

    /** One pass over [hotspots]: mDNS first, then a sweep. Null when nothing answered or [cancelled] turned true. */
    fun discover(context: Context, hotspots: List<LocalNetwork>, log: (String) -> Unit, cancelled: () -> Boolean): Found? {
        hotspots.forEach { log("hotspot: local ${it.iface} ${it.host}") }
        val mdns = if (cancelled()) null else mdnsLookup(context, MDNS_TIMEOUT_MS, log)
        // mDNS also hears the Wi-Fi the phone has joined; only a car on the hotspot counts.
        val home = mdns?.let { car -> hotspots.firstOrNull { it.host.substringBeforeLast('.') == car.host.substringBeforeLast('.') } }
        if (mdns != null && home != null) {
            log("hotspot: mDNS found the car at ${mdns.host}:${mdns.port}")
            return Found(mdns, home.address)
        }
        for (network in hotspots) {
            if (cancelled()) return null
            sweep(network, cancelled)?.let { return Found(it, network.address) }
        }
        log("hotspot: the car did not turn up -- leave its phone-link page open and try again")
        return null
    }
}
