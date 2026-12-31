package com.qcenaman.spanscreen

import org.junit.Assert.assertEquals
import org.junit.Test

class NetAddressTest {
    private fun c(iface: String, ip: String) = NetAddress.Candidate(iface, ip)

    @Test fun wifiComesFirstAndVpnAndMobileDataAreSkipped() {
        val all = listOf(c("tun0", "100.118.39.99"), c("rmnet_data0", "10.20.30.40"), c("swlan0", "192.168.43.1"), c("wlan0", "192.168.1.187"))
        assertEquals(listOf("192.168.1.187", "192.168.43.1"), NetAddress.pick(all))
    }

    @Test fun describesAddressAndPort() {
        assertEquals("IP: 192.168.1.187\nPort: 47810", NetAddress.describe(listOf("192.168.1.187"), 47810))
        assertEquals("Not hosting", NetAddress.describe(listOf("192.168.1.187"), null))
    }

    @Test fun parsesTypedAddressWithAndWithoutPort() {
        assertEquals("192.168.1.20" to CONTROL_PORT, NetAddress.parse(" 192.168.1.20 "))
        assertEquals("192.168.1.20" to 5000, NetAddress.parse("192.168.1.20:5000"))
        assertEquals("fe80::1" to CONTROL_PORT, NetAddress.parse("fe80::1"))
    }
}
