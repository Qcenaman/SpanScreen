package com.qcenaman.spanscreen

import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.SocketException

/** This device's addresses on the local network, and parsing of addresses typed by hand. */
object NetAddress {
    data class Candidate(val iface: String, val ip: String)

    // VPN, mobile data and virtual interfaces: other devices in the room can't reach these.
    private val notLocal = listOf("tun", "tap", "ppp", "wg", "rmnet", "ccmni", "v4-", "clat", "dummy", "lo")

    /** Reachable addresses, Wi-Fi first, then hotspot, cable and the rest. */
    fun pick(all: List<Candidate>): List<String> = all
        .filter { c -> notLocal.none { c.iface.startsWith(it) } }
        .sortedBy { if (it.iface.startsWith("wlan")) 0 else 1 }
        .map { it.ip }
        .distinct()

    fun local(): List<String> = try {
        pick(NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            .filter { it.isUp && !it.isLoopback }
            .flatMap { n ->
                n.inetAddresses.toList().filterIsInstance<Inet4Address>()
                    .filter { !it.isLoopbackAddress && !it.isLinkLocalAddress }
                    .mapNotNull { a -> a.hostAddress?.let { Candidate(n.name, it) } }
            })
    } catch (_: SocketException) {
        emptyList()
    }

    /** What the host screen shows; port is null when the host isn't listening. */
    fun describe(ips: List<String>, port: Int?): String = when {
        port == null -> "Not hosting"
        ips.isEmpty() -> "No network. Connect to Wi-Fi or turn on the hotspot.\nPort: $port"
        else -> "IP: ${ips.joinToString("\nor ")}\nPort: $port"
    }

    /** Splits "192.168.1.20:47810" into address and port; without a port the usual one is used. */
    fun parse(text: String): Pair<String, Int> {
        val t = text.trim()
        val port = if (t.count { it == ':' } == 1) t.substringAfter(':').trim().toIntOrNull()?.takeIf { it in 1..65535 } else null
        return if (port != null) t.substringBefore(':').trim() to port else t to CONTROL_PORT
    }
}
