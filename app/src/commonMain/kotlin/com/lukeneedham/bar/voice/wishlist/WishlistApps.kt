package com.lukeneedham.bar.voice.wishlist

/** The list of the user's apps, which is where a wishlist item can be added. */
interface WishlistApps {
    /** The apps, or null when the list cannot be had (no signal, a bad answer). */
    suspend fun list(): List<WishlistApp>?
}
