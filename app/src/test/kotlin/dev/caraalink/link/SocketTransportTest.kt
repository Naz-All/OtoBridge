package dev.caraalink.link

import java.net.InetAddress
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SocketTransportTest {
    private fun ip(address: String) = InetAddress.getByName(address)

    @Test
    fun acceptsOnlyTheWifiDirectInterface() {
        assertTrue(SocketTransport.acceptsInterface("p2p-wlan0-0"))
        assertFalse(SocketTransport.acceptsInterface("wlan0"))
        assertFalse(SocketTransport.acceptsInterface("lo"))
        assertFalse(SocketTransport.acceptsInterface(null))
    }

    @Test
    fun hotspotModeAlsoAcceptsTheCarOnTheHotspot() {
        val hotspot = setOf("wlan2")
        assertTrue(SocketTransport.acceptsPeer("wlan2", ip("10.160.116.105"), hotspot))
        assertFalse(SocketTransport.acceptsPeer("wlan2", ip("8.8.8.8"), hotspot))
        // Someone on the Wi-Fi the phone has joined stays out, hotspot mode or not.
        assertFalse(SocketTransport.acceptsPeer("wlan0", ip("192.168.1.50"), hotspot))
        assertFalse(SocketTransport.acceptsPeer("lo", ip("127.0.0.1"), hotspot))
        assertFalse(SocketTransport.acceptsPeer(null, ip("10.160.116.105"), hotspot))
        assertFalse(SocketTransport.acceptsPeer("wlan2", ip("10.160.116.105"), emptySet()))
        // Wi-Fi Direct always passes.
        assertTrue(SocketTransport.acceptsPeer("p2p-wlan0-0", ip("192.168.49.1"), emptySet()))
    }

    @Test
    fun privateAddressesAreTheRfc1918RangesAndLinkLocal() {
        assertTrue(SocketTransport.isPrivateAddress(ip("10.1.2.3")))
        assertTrue(SocketTransport.isPrivateAddress(ip("172.16.0.1")))
        assertTrue(SocketTransport.isPrivateAddress(ip("172.31.255.255")))
        assertTrue(SocketTransport.isPrivateAddress(ip("192.168.43.1")))
        assertTrue(SocketTransport.isPrivateAddress(ip("169.254.1.1")))
        assertFalse(SocketTransport.isPrivateAddress(ip("172.32.0.1")))
        assertFalse(SocketTransport.isPrivateAddress(ip("100.64.0.1")))
        assertFalse(SocketTransport.isPrivateAddress(ip("8.8.8.8")))
    }
}
