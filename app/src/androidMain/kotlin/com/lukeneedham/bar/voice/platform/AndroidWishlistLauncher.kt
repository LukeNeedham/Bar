package com.lukeneedham.bar.voice.platform

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.lukeneedham.bar.voice.wishlist.WishlistLauncher
import com.lukeneedham.common.logger.Logger

/** Opens the Claude Code link of a wishlist item, and copies its prompt to the clipboard first, as AppHub does, in case the link does not fill it in. */
class AndroidWishlistLauncher(private val context: Context) : WishlistLauncher {

    override fun start(url: String, prompt: String): Boolean {
        copy(prompt)
        return try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (e: ActivityNotFoundException) {
            Logger.e("Nothing can open the Claude Code link", e, tag = "Wishlist")
            false
        }
    }

    private fun copy(prompt: String) {
        try {
            val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
            clipboard.setPrimaryClip(ClipData.newPlainText("Claude Code prompt", prompt))
        } catch (e: RuntimeException) {
            Logger.e("Could not copy the prompt", e, tag = "Wishlist")
        }
    }
}
