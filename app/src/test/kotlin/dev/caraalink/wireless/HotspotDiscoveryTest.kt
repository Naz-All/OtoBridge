package dev.caraalink.wireless

import java.net.Inet4Address
import java.net.InetAddress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class HotspotDiscoveryTest {
    private fun v4(ip: String) = InetAddress.getByName(ip) as Inet4Address
    private fun net(iface: String, ip: String) = HotspotDiscovery.LocalNetwork(iface, v4(ip))

    @Test
    fun scansEveryHostOnTheSubnetExceptThePhone() {
        val hosts = HotspotDiscovery.hostsToScan(v4("192.168.43.1"))
        assertEquals(253, hosts.size)
        assertEquals("192.168.43.2", hosts.first())
        assertEquals("192.168.43.254", hosts.last())
        assertFalse(hosts.contains("192.168.43.1"))
    }

    // Interfaces, addresses and capabilities read off a Poco F7 on Android 16.
    private val wifi = net("wlan0", "192.168.1.72")
    private val mobile = net("rmnet_data3", "10.65.79.35")
    private val hotspot = net("wlan2", "10.160.116.213")
    private val wifiListed = HotspotDiscovery.ListedNetwork("wlan0", internet = true)
    private val mobileListed = HotspotDiscovery.ListedNetwork("rmnet_data3", internet = true)

    @Test
    fun picksTheHotspotOutOfThePhonesInterfaces() {
        val listed = listOf(wifiListed, mobileListed)
        assertEquals(listOf(hotspot), HotspotDiscovery.hotspotsAmong(listOf(wifi, mobile, hotspot), listed))
        assertEquals(emptyList<Any>(), HotspotDiscovery.hotspotsAmong(listOf(wifi, mobile), listed))
        // Mobile data that Android does not list is still not a hotspot, nor is a Wi-Fi Direct group.
        val others = listOf(mobile, net("p2p-wlan0-0", "192.168.49.1"))
        assertEquals(emptyList<Any>(), HotspotDiscovery.hotspotsAmong(others, emptyList()))
    }

    // Android 16 lists the phone's own hotspot next to the networks it joined, without internet.
    @Test
    fun findsAHotspotThatAndroidListsAsANetwork() {
        val hotspotListed = HotspotDiscovery.ListedNetwork("wlan2", internet = false)
        val networks = listOf(wifi, mobile, hotspot)
        assertEquals(listOf(hotspot), HotspotDiscovery.hotspotsAmong(networks, listOf(wifiListed, mobileListed, hotspotListed)))
        assertEquals(listOf(hotspot), HotspotDiscovery.hotspotsAmong(listOf(mobile, hotspot), listOf(mobileListed, hotspotListed)))
    }
}
