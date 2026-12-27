package com.lukeneedham.bar.voice.platform

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.lukeneedham.bar.voice.bike.ChatApp
import com.lukeneedham.bar.voice.bike.ChatLauncher
import com.lukeneedham.bar.voice.bike.ChatLink
import com.lukeneedham.common.logger.Logger

/**
 * Opens a chat with a deep link to the messaging app itself (the package is set, so no chooser shows): Signal's `signal.me` link and
 * WhatsApp's `wa.me` link both take the phone number of the person.
 */
class AndroidChatLauncher(private val context: Context, private val whatsAppCall: WhatsAppCallHandoff) : ChatLauncher {

    override fun open(link: ChatLink): Boolean {
        val digits = link.number.filter { it.isDigit() }
        val intent = when (link.app) {
            ChatApp.Signal -> Intent(Intent.ACTION_VIEW, Uri.parse("https://signal.me/#p/+$digits")).setPackage(signalPackage)
            ChatApp.WhatsApp -> Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits")).setPackage(whatsAppPackage)
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            Logger.e("${link.app} is not installed", e, tag = "BikeMode")
            false
        }
    }

    /**
     * Signal and WhatsApp add a row to the phone's contacts for each person they know, that starts a voice call when it is viewed (there is no
     * public link for a call). The row is found by the number, so it needs the contacts permission and a person that the app has in the phone.
     */
    override fun call(link: ChatLink): Boolean {
        // Signal's call screen can only be started by an app that may make phone calls, and the call row is found in the contacts
        val missing = callPermissions.filter { context.checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) {
            Logger.w("Calling needs the permissions $missing: asking for them, the next call can start", tag = "BikeMode")
            CallPermissionActivity.launch(context, missing)
            return false
        }
        val (mimeType, packageName) = when (link.app) {
            ChatApp.Signal -> signalCallMime to signalPackage
            ChatApp.WhatsApp -> whatsAppCallMime to whatsAppPackage
        }
        val row = callRow(mimeType, link.number.filter { it.isDigit() }) ?: run {
            Logger.w("${link.app} has no call row for that number in the contacts", tag = "BikeMode")
            return false
        }
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(row, mimeType)
            .setPackage(packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        // WhatsApp asks "Call?" first: the accessibility service confirms it, when it is on
        if (link.app == ChatApp.WhatsApp) whatsAppCall.begin()
        return try {
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            whatsAppCall.finish()
            Logger.e("${link.app} could not start the call", e, tag = "BikeMode")
            false
        } catch (e: SecurityException) {
            // The app refuses a caller without its permission: said as a failed call, never a crash
            whatsAppCall.finish()
            Logger.e("${link.app} refused the call", e, tag = "BikeMode")
            false
        }
    }

    private fun callRow(mimeType: String, digits: String): Uri? {
        val cursor = context.contentResolver.query(
            ContactsContract.Data.CONTENT_URI,
            arrayOf(ContactsContract.Data._ID),
            "${ContactsContract.Data.MIMETYPE} = ? AND ${ContactsContract.Data.DATA1} LIKE ?",
            arrayOf(mimeType, "%$digits%"),
            null,
        )
        return cursor?.use { if (it.moveToFirst()) ContentUris.withAppendedId(ContactsContract.Data.CONTENT_URI, it.getLong(0)) else null }
    }

    private companion object {
        val callPermissions = listOf(Manifest.permission.READ_CONTACTS, Manifest.permission.CALL_PHONE)
        const val signalCallMime = "vnd.android.cursor.item/vnd.org.thoughtcrime.securesms.call"
        const val whatsAppCallMime = "vnd.android.cursor.item/vnd.com.whatsapp.voip.call"
        const val signalPackage = "org.thoughtcrime.securesms"
        const val whatsAppPackage = "com.whatsapp"
    }
}
