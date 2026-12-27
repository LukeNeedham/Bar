package com.lukeneedham.bar.voice.wishlist

import com.lukeneedham.common.wishlist.WishlistRequest

/** Hands wishlist items to AppHub, which holds the GitHub token and makes the commit: Bar never has one. */
interface WishlistGateway {
    /** False where AppHub cannot be asked. */
    val available: Boolean

    /** Keeps the request until AppHub has it and returns it as pending. */
    suspend fun submit(repo: String, title: String, text: String): WishlistRequest

    /** The request as it stands now: pending while it waits, then added or failed. Null when nobody knows it. */
    suspend fun status(id: String): WishlistRequest?

    /** Tries again to hand over the requests that were kept. Never throws. */
    suspend fun retryQueued()
}
