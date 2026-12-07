package com.xiaoban.campus.data

import java.net.URI
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

internal object LocalConnectionProof {
    fun verifiedBytes(publicKey: String, payload: String, signature: String): ByteArray? = runCatching {
        require(publicKey.length in 80..1024 && payload.length in 1..2048 && signature.length in 1..256)
        val bytes = Base64.getDecoder().decode(payload)
        val key = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(Base64.getDecoder().decode(publicKey)))
        require(Signature.getInstance("SHA256withECDSA").run {
            initVerify(key); update(bytes); verify(Base64.getDecoder().decode(signature))
        })
        bytes
    }.getOrNull()

    fun ipv4(host: String): Long? {
        val parts = host.split('.')
        if (parts.size != 4 || parts.any { !it.matches(Regex("[0-9]{1,3}")) || it.toInt() !in 0..255 }) return null
        return parts.fold(0L) { value, part -> (value shl 8) or part.toLong() }
    }
    fun privateAddress(host: String): Boolean {
        val ip = ipv4(host) ?: return false
        return ip ushr 24 == 10L || ip ushr 16 == 0xc0a8L || ip ushr 20 == 0xac1L
    }
    fun localEndpoint(url: String): Boolean = runCatching {
        val uri = URI(url)
        uri.scheme in listOf("http", "https") && uri.rawUserInfo == null && uri.rawQuery == null && uri.rawFragment == null &&
            (uri.host in listOf("localhost", "127.0.0.1") || privateAddress(uri.host.orEmpty()))
    }.getOrDefault(false)
    fun sameSubnet(first: String, second: String, prefix: Int): Boolean {
        if (prefix !in 8..30) return false
        val a = ipv4(first) ?: return false; val b = ipv4(second) ?: return false
        val mask = (0xffffffffL shl (32-prefix)) and 0xffffffffL
        return (a and mask) == (b and mask)
    }
    fun broadcast(address: String, prefix: Int): String? {
        if (prefix !in 8..30) return null
        val ip = ipv4(address) ?: return null
        val result = ip or ((1L shl (32-prefix))-1)
        return listOf(24,16,8,0).joinToString(".") { ((result ushr it) and 255).toString() }
    }
}
