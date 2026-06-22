package com.snapshop.app.core.merchant

import android.net.Uri

internal object MerchantUrlUtils {

    fun hostContains(url: String, vararg domains: String): Boolean {
        val host = runCatching { Uri.parse(url).host?.lowercase().orEmpty() }.getOrDefault("")
        if (host.isBlank()) return false
        return domains.any { domain -> host.contains(domain.lowercase()) }
    }

    fun baseOrigin(url: String): String? {
        return runCatching {
            val uri = Uri.parse(url)
            val scheme = uri.scheme ?: return null
            val host = uri.host ?: return null
            "$scheme://$host"
        }.getOrNull()
    }

    fun appendPath(origin: String, path: String): String {
        val normalizedPath = if (path.startsWith("/")) path else "/$path"
        return origin.trimEnd('/') + normalizedPath
    }
}
