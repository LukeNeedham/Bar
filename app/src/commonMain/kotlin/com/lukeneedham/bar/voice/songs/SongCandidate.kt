package com.lukeneedham.bar.voice.songs

/** One result of a music search: a track (with its artists), an album (with its artists) or an artist on its own. */
data class SongCandidate(
    val uri: String,
    val title: String,
    val artist: String,
    val isArtist: Boolean = false,
    val isAlbum: Boolean = false,
) {

    /** How it is said aloud: "Stand by Me by Ben E. King", or just the name of an artist. */
    val spoken: String get() = if (isArtist || artist.isBlank()) title else "$title by $artist"
}
