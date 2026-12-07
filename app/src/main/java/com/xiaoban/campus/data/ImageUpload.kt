package com.xiaoban.campus.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

suspend fun prepareImageUpload(context: Context, uri: Uri): ByteArray = withContext(Dispatchers.IO) {
    val inputBytes = context.contentResolver.openInputStream(uri)?.use { input ->
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer); if (count < 0) break
            require(output.size() + count <= 10 * 1024 * 1024) { "单张图片不能超过10MB" }
            output.write(buffer, 0, count)
        }
        output.toByteArray()
    } ?: error("图片读取失败，请重新选择")
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(inputBytes, 0, inputBytes.size, bounds)
    require(bounds.outWidth > 0 && bounds.outHeight > 0) { "请选择有效图片" }
    var sample = 1
    while (bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600) sample *= 2
    val bitmap = BitmapFactory.decodeByteArray(inputBytes, 0, inputBytes.size,
        BitmapFactory.Options().apply { inSampleSize = sample }) ?: error("图片解码失败")
    try { ByteArrayOutputStream().use { output -> bitmap.compress(Bitmap.CompressFormat.JPEG, 88, output); output.toByteArray() } }
    finally { bitmap.recycle() }
}
