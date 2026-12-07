package com.xiaoban.campus.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import com.xiaoban.campus.data.CampusApiClient
import com.xiaoban.campus.data.campusMediaSource

private val imageCache = object : LruCache<String, Bitmap>(16 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap) = value.byteCount
}

@Composable
fun MediaImage(source: String, modifier: Modifier = Modifier, description: String = "图片") {
    val context = LocalContext.current
    val backend = CampusApiClient(context).baseUrl
    val imageSource = campusMediaSource(source, backend)
    var failed by remember(imageSource) { mutableStateOf(false) }
    var bitmap by remember(imageSource) { mutableStateOf<Bitmap?>(imageCache.get(imageSource)) }
    LaunchedEffect(imageSource) {
        if (bitmap != null) return@LaunchedEffect
        bitmap = withContext(Dispatchers.IO) {
            runCatching {
                val bytes = if (imageSource.startsWith("content://")) {
                    context.contentResolver.openInputStream(Uri.parse(imageSource))?.use { it.readBytesLimited() }
                } else {
                    val connection = URL(imageSource).openConnection() as HttpURLConnection
                    connection.connectTimeout = 8_000; connection.readTimeout = 12_000
                    try { connection.inputStream.use { it.readBytesLimited() } } finally { connection.disconnect() }
                } ?: error("图片读取失败")
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                var sample = 1
                while (bounds.outWidth / sample > 1280 || bounds.outHeight / sample > 1280) sample *= 2
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
                    ?.also { imageCache.put(imageSource, it) }
            }.getOrNull()
        }
        failed = bitmap == null
    }
    val loaded = bitmap
    if (loaded != null) Image(loaded.asImageBitmap(), description, modifier, contentScale = ContentScale.Crop)
    else Box(modifier.background(BluePale), contentAlignment = Alignment.Center) { Text(if (failed) "图片暂不可用" else "加载图片…", color = Muted) }
}

private fun java.io.InputStream.readBytesLimited(): ByteArray {
    val bytes = java.io.ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val count = read(buffer); if (count < 0) break
        require(bytes.size() + count <= 10 * 1024 * 1024) { "图片不能超过10MB" }
        bytes.write(buffer, 0, count)
    }
    return bytes.toByteArray()
}
