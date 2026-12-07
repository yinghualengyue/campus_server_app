package com.xiaoban.campus.data

import java.net.URI

/** Render local uploaded media through the selected backend without changing stored ownership URLs. */
fun campusMediaSource(source: String, backend: String): String {
    if (source.startsWith("/profile/")) return backend.trimEnd('/') + source
    val uri = runCatching { URI(source) }.getOrNull() ?: return source
    if (uri.scheme !in listOf("http", "https") || uri.rawUserInfo != null || !uri.rawPath.orEmpty().startsWith("/profile/")) return source
    val host = uri.host.orEmpty()
    val octets = host.split('.').mapNotNull { it.toIntOrNull()?.takeIf { part -> part in 0..255 } }
    val localHost = host in listOf("localhost", "127.0.0.1", "10.0.2.2") ||
        (octets.size == 4 && (octets[0] == 10 || (octets[0] == 192 && octets[1] == 168) || (octets[0] == 172 && octets[1] in 16..31)))
    if (!localHost || uri.port !in listOf(8080, 8082, 8083)) return source
    return backend.trimEnd('/') + uri.rawPath + (uri.rawQuery?.let { "?$it" } ?: "")
}
