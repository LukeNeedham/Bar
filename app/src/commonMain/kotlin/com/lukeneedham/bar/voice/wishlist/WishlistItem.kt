package com.lukeneedham.bar.voice.wishlist

/** What goes into the wishlist: the short [title] (the heading and the name of the file) and the Markdown [text] below it. */
data class WishlistItem(val title: String, val text: String)
