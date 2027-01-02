package com.lukeneedham.bar.voice.songs

/** What a play command asks for: [Any] (a song or an artist, as "play X" always did), or only songs, only artists or only albums. */
enum class MusicKind {
    Any,
    Song,
    Artist,
    Album,
}
