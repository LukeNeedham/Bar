package com.lukeneedham.bar.contacts

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidContactDevice(private val context: Context) : ContactDevice {

    override suspend fun pick(): PickResult = ContactPickActivity.pick(context)

    override suspend fun photo(path: String): ImageBitmap? = withContext(Dispatchers.IO) {
        // Only a photo that Bar itself kept is read
        val file = File(path)
        if (file.parentFile != ContactPickActivity.photoDirectory(context) || !file.exists()) return@withContext null
        BitmapFactory.decodeFile(path)?.asImageBitmap()
    }
}
