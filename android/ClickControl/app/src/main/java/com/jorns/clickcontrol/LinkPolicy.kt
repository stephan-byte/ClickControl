package com.jorns.clickcontrol

import java.net.URI
import java.util.Locale

object LinkPolicy {
    fun normalizeHttpUrl(raw: String?): String? {
        if (raw == null) return null
        val input = raw.trim()
        if (input.isEmpty() || input.any { it.isISOControl() } || '\\' in input) return null
        val uri = try { URI(input) } catch (_: Exception) { return null }
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return null
        if (scheme != "http" && scheme != "https") return null
        if (uri.isOpaque || uri.rawAuthority.isNullOrBlank() || uri.host.isNullOrBlank()) return null
        if (uri.rawUserInfo != null || '@' in uri.rawAuthority) return null
        if (uri.port < -1 || uri.port > 65535) return null
        val colon = input.indexOf(':')
        if (colon <= 0) return null
        return scheme + ":" + input.substring(colon + 1)
    }
}
