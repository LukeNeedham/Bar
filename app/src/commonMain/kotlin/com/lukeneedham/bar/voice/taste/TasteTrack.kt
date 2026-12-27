package com.lukeneedham.bar.voice.taste

import kotlinx.serialization.Serializable

/** One song of the user's listening. */
@Serializable
data class TasteTrack(
    val uri: String = "",
    val title: String = "",
    val artist: String = "",
)
