package com.xiaoban.campus.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.xiaoban.campus.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.InetAddress
import java.net.URI
import java.net.URL
import java.util.UUID

/** Discovery is anonymous; a fresh computer signature is checked before any API payload/token. */
internal class LocalConnection private constructor(context: Context) {
    private val prefs = context.getSharedPreferences("campus_api_v1", Context.MODE_PRIVATE)
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)
    private val mutex = Mutex()
    var activeBase by mutableStateOf(""); private set
    var status by mutableStateOf("正在自动查找电脑后台…"); private set
    private var failedUntil = 0L
    val automatic: Boolean get() = when (prefs.getString("connection_mode", null)) {
        "AUTO" -> true; "MANUAL" -> false
        else -> LocalConnectionProof.localEndpoint(prefs.getString("base_url", CampusApiClient.DEFAULT_BASE_URL).orEmpty())
    }
    val setting: String get() = if (automatic) "auto" else prefs.getString("base_url", CampusApiClient.DEFAULT_BASE_URL).orEmpty()
    val displayBase: String get() = if (!automatic) setting else activeBase.ifBlank { prefs.getString("auto_last_wifi_url", null) ?: "http://127.0.0.1:8082" }
    val ready: Boolean get() = !automatic || activeBase.isNotBlank()
    fun configure(server: String) {
        if (server == "auto") prefs.edit().putString("connection_mode", "AUTO").apply()
        else prefs.edit().putString("connection_mode", "MANUAL").putString("base_url", server).apply()
        failedUntil = 0
    }

    private data class Wifi(val network: Network, val address: String, val prefix: Int)
    @Suppress("DEPRECATION")
    private fun wifi(): Wifi? = connectivity.allNetworks.firstNotNullOfOrNull { network ->
        if (connectivity.getNetworkCapabilities(network)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) != true) null
        else connectivity.getLinkProperties(network)?.linkAddresses?.firstOrNull { it.address is Inet4Address && it.prefixLength in 8..30 }
            ?.let { Wifi(network, it.address.hostAddress.orEmpty(), it.prefixLength) }
    }
    fun open(url: String): HttpURLConnection {
        val target = URL(url)
        val wifi = runCatching { wifi() }.getOrNull()
        val useWifi = wifi != null && LocalConnectionProof.sameSubnet(target.host, wifi.address, wifi.prefix)
        return ((if (useWifi) wifi!!.network.openConnection(target) else target.openConnection()) as HttpURLConnection).apply {
            instanceFollowRedirects = false
        }
    }
    private fun proof(data: JSONObject, nonce: String): Boolean = runCatching {
        val bytes = LocalConnectionProof.verifiedBytes(BuildConfig.LOCAL_CONNECTION_PUBLIC_KEY, data.getString("payload"), data.getString("signature")) ?: return false
        val decoded = JSONObject(String(bytes, Charsets.UTF_8))
        decoded.getString("service") == "campus-local-v1" && decoded.getString("nonce") == nonce && decoded.getInt("port") == 8082
    }.getOrDefault(false)
    private fun verifyEndpoint(base: String): Boolean = runCatching {
        val nonce = UUID.randomUUID().toString().replace("-", "")
        val connection = open("$base/app/v1/connection?nonce=$nonce").apply {
            connectTimeout = if (URI(base).host == "127.0.0.1") 250 else 700
            readTimeout = 700; useCaches = false
        }
        try {
            if (connection.responseCode != 200) return false
            val bytes = connection.inputStream.use { input ->
                val out = java.io.ByteArrayOutputStream(); val buffer = ByteArray(1024)
                val deadline = SystemClock.elapsedRealtime()+1500
                while (out.size() <= 4096) {
                    if (SystemClock.elapsedRealtime() >= deadline) throw java.io.IOException("Connection proof timed out")
                    val count = input.read(buffer); if (count < 0) break; out.write(buffer,0,count)
                }
                out.toByteArray()
            }
            bytes.size <= 4096 && proof(JSONObject(String(bytes, Charsets.UTF_8)).getJSONObject("data"), nonce)
        } finally { connection.disconnect() }
    }.getOrDefault(false)

    private fun discover(wifi: Wifi): String? {
        val nonce = UUID.randomUUID().toString().replace("-", "")
        val query = JSONObject().put("service", "campus-discover-v1").put("nonce", nonce).toString().toByteArray()
        return runCatching {
            DatagramSocket(null).use { socket ->
                socket.reuseAddress = true; socket.bind(java.net.InetSocketAddress(0)); socket.broadcast = true
                wifi.network.bindSocket(socket)
                for (address in listOfNotNull(LocalConnectionProof.broadcast(wifi.address, wifi.prefix), "255.255.255.255").distinct())
                    socket.send(DatagramPacket(query, query.size, InetAddress.getByName(address), 42482))
                val deadline = SystemClock.elapsedRealtime() + 1200
                repeat(40) {
                    val remaining = deadline - SystemClock.elapsedRealtime()
                    if (remaining <= 0) return@runCatching null
                    socket.soTimeout = remaining.toInt()
                    val packet = DatagramPacket(ByteArray(4097), 4097); socket.receive(packet)
                    val address = packet.address.hostAddress.orEmpty()
                    if (packet.length <= 4096 && LocalConnectionProof.sameSubnet(address, wifi.address, wifi.prefix) &&
                        runCatching { proof(JSONObject(String(packet.data, 0, packet.length, Charsets.UTF_8)), nonce) }.getOrDefault(false)) {
                        val base = "http://$address:8082"
                        if (verifyEndpoint(base)) return@runCatching base
                    }
                }
                null
            }
        }.getOrNull()
    }

    suspend fun resolve(override: String? = null, force: Boolean = false): String = withContext(Dispatchers.IO) {
        if (override != null && override != "auto") return@withContext override
        if (override == null && !automatic) return@withContext setting
        mutex.withLock {
            if (!force && SystemClock.elapsedRealtime() < failedUntil) throw CampusApiException(status)
            val wifi = runCatching { wifi() }.getOrNull()
            val emulator = Build.FINGERPRINT.startsWith("generic") || Build.MODEL.contains("sdk_gphone") || Build.PRODUCT.contains("sdk")
            val candidates = linkedSetOf("http://127.0.0.1:8082")
            if (emulator) candidates.add("http://10.0.2.2:8082")
            listOf(activeBase, prefs.getString("auto_last_wifi_url", "").orEmpty(), prefs.getString("base_url", "").orEmpty()).forEach { base ->
                val host = runCatching { URI(base).host }.getOrNull()
                if (host != null && wifi != null && LocalConnectionProof.sameSubnet(host, wifi.address, wifi.prefix)) candidates.add(base)
            }
            val found = candidates.firstOrNull { verifyEndpoint(it) } ?: wifi?.let { discover(it) }
            if (found == null) {
                activeBase = ""; status = "未找到电脑后台，请打开后台，并连接同一 Wi-Fi 或插入已授权的 USB"
                failedUntil = SystemClock.elapsedRealtime()+2000
                throw CampusApiException(status)
            }
            activeBase = found; failedUntil = 0
            status = when (URI(found).host) { "127.0.0.1" -> "已自动连接 · USB"; "10.0.2.2" -> "已自动连接 · 模拟器"; else -> "已自动连接 · 同一 Wi-Fi" }
            if (URI(found).host !in listOf("127.0.0.1", "10.0.2.2")) prefs.edit().putString("auto_last_wifi_url", found).apply()
            found
        }
    }
    companion object {
        @Volatile private var instance: LocalConnection? = null
        fun get(context: Context): LocalConnection = instance ?: synchronized(this) {
            instance ?: LocalConnection(context.applicationContext).also { instance = it }
        }
    }
}
