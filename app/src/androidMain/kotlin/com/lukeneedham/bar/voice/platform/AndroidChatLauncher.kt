package com.lukeneedham.bar.voice.platform

import android.content.ActivityNotFoundException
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
class AndroidChatLauncher(private val context: Context) : ChatLauncher {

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

    private companion object {
        const val signalPackage = "org.thoughtcrime.securesms"
        const val whatsAppPackage = "com.whatsapp"
    }
}
