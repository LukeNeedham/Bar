package com.lukeneedham.bar.voice.wishlist

/** Which app a spoken name means. */
sealed interface WishlistMatch {
    /** [app] is clearly the one; [rest] is what was said after its name (the start of the item, said in the same breath), possibly empty. */
    data class Found(val app: WishlistApp, val rest: String) : WishlistMatch

    /** Not clear: it could be any of [apps], best first. */
    data class Unclear(val apps: List<WishlistApp>) : WishlistMatch

    data object None : WishlistMatch
}
