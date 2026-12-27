package com.lukeneedham.bar.voice.bike

/** The part of a command that comes after a first part and needs a listening of its own: what the voice test page offers a button for. */
enum class CommandStage {
    /** The words of a wishlist item. */
    WishlistItem,

    /** The yes or no to "Start work on it now?". */
    WishlistAnswer,
}
