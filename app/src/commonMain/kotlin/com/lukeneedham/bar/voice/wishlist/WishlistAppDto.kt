package com.lukeneedham.bar.voice.wishlist

import kotlinx.serialization.Serializable

/** An entry of `apps.json` of ci-workflows. */
@Serializable
data class WishlistAppDto(
    val name: String? = null,
    val repo: String? = null,
)

/** The app, or null when the entry has no name or no repo. */
fun WishlistAppDto.toDomain(): WishlistApp? {
    val appName = name?.trim().orEmpty()
    val appRepo = repo?.trim().orEmpty()
    return if (appName.isEmpty() || appRepo.isEmpty()) null else WishlistApp(appName, appRepo)
}
