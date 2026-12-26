package com.lukeneedham.bar.voice.wishlist

import com.lukeneedham.common.wishlist.AppHubWishlist
import com.lukeneedham.common.wishlist.WishlistRequest

/** The wishlist client of the `common` library, which talks to AppHub. */
class AppHubWishlistGateway : WishlistGateway {
    private val client get() = AppHubWishlist.client

    override val available: Boolean get() = client.available

    override suspend fun submit(repo: String, title: String, text: String): WishlistRequest = client.submit(repo, title, text)

    override suspend fun status(id: String): WishlistRequest? = client.status(id)

    override suspend fun retryQueued() = client.retryQueued()
}
