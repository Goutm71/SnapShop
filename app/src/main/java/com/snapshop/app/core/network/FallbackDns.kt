package com.snapshop.app.core.network

import okhttp3.Dns
import java.net.InetAddress
import java.net.UnknownHostException

/**
 * Uses system DNS first, then falls back to a known IP when device/emulator DNS fails.
 * TLS still validates against the original hostname (SNI is unchanged).
 */
class FallbackDns(
    private val hostname: String,
    private val fallbackIp: String,
) : Dns {

    override fun lookup(hostname: String): List<InetAddress> {
        return try {
            Dns.SYSTEM.lookup(hostname)
        } catch (error: UnknownHostException) {
            if (hostname == this.hostname && fallbackIp.isNotBlank()) {
                listOf(InetAddress.getByName(fallbackIp))
            } else {
                throw error
            }
        }
    }
}
