package com.lukeneedham.bar.voice.wishlist

/** One of the user's apps, as `apps.json` of ci-workflows lists it: [name] is what the user says, [repo] is `owner/name`. */
data class WishlistApp(val name: String, val repo: String)
