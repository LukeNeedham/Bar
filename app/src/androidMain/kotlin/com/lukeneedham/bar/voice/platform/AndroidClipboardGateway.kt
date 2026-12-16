package com.lukeneedham.bar.voice.platform

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.lukeneedham.bar.voice.notes.ClipboardGateway

class AndroidClipboardGateway(private val context: Context) : ClipboardGateway {

    override fun copy(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("note", text))
    }
}
