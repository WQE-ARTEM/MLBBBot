package com.mlbbbot

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.provider.MediaStore

object Util {
    /** Сохраняет кадр в Загрузки/MLBBBot, чтобы можно было посмотреть, что видит бот. */
    fun savePng(ctx: Context, bmp: Bitmap, name: String) {
        val v = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, "$name.png")
            put(MediaStore.Downloads.MIME_TYPE, "image/png")
            put(MediaStore.Downloads.RELATIVE_PATH, "Download/MLBBBot")
        }
        val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v) ?: return
        ctx.contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG, 90, it) }
    }
}
