package com.lukeneedham.bar.voice.wishlist

/** Starts work on a wishlist item: a new Claude Code session on the phone. */
interface WishlistLauncher {
    /** Copies [prompt] to the clipboard and opens [url]. False when nothing could open it. */
    fun start(url: String, prompt: String): Boolean
}
