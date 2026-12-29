package com.lukeneedham.bar.contacts

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import com.lukeneedham.common.logger.Logger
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
        if (file.parentFile != ContactPhotos.directory(context) || !file.exists()) return@withContext null
        BitmapFactory.decodeFile(path)?.asImageBitmap()
    }

    override suspend fun refresh(contacts: List<SavedContact>): List<SavedContact> = withContext(Dispatchers.IO) {
        if (context.checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return@withContext contacts
        contacts.map { lookUp(it) ?: it }
    }

    /** The contact with the name and photo the phone has for its number now, or null when the phone does not know the number. */
    private fun lookUp(contact: SavedContact): SavedContact? {
        return try {
            val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(contact.number))
            val columns = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME, ContactsContract.PhoneLookup.PHOTO_URI)
            context.contentResolver.query(uri, columns, null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return@use null
                val photoUri = cursor.getString(1)
                val photoPath = if (photoUri == null) null else ContactPhotos.copy(context, Uri.parse(photoUri), contact.number) ?: contact.photoPath
                contact.copy(name = cursor.getString(0).orEmpty().ifBlank { contact.name }, photoPath = photoPath)
            }
        } catch (e: Exception) {
            Logger.e("Could not read the contact again", e, tag = "Contacts")
            null
        }
    }
}
