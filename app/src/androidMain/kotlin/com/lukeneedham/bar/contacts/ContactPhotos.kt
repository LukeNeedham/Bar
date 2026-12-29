package com.lukeneedham.bar.contacts

import android.content.Context
import android.net.Uri
import com.lukeneedham.common.logger.Logger
import java.io.File

/** The copies of the contacts' photos that Bar keeps in its own files. */
object ContactPhotos {

    fun directory(context: Context) = File(context.filesDir, "contact-photos")

    /** Copies [photo] to Bar's files, named for [number]; the path of the copy, or null when it could not be read. */
    fun copy(context: Context, photo: Uri, number: String): String? = try {
        val file = File(directory(context).apply { mkdirs() }, "${number.filter { it.isDigit() }}.jpg")
        context.contentResolver.openInputStream(photo)?.use { input -> file.outputStream().use { input.copyTo(it) } }
        file.absolutePath.takeIf { file.length() > 0 }
    } catch (e: Exception) {
        Logger.e("Could not keep the photo of the contact", e, tag = "Contacts")
        null
    }
}
