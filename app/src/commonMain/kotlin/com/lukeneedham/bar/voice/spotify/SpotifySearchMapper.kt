package com.lukeneedham.bar.voice.spotify

import com.lukeneedham.bar.voice.songs.SongCandidate

/** Maps a search answer to candidates, dropping every item that cannot be played. */
fun SpotifySearchDto.toCandidates(): List<SongCandidate> {
    val tracks = tracks?.items.orEmpty().mapNotNull { item ->
        val uri = item?.uri ?: return@mapNotNull null
        val title = item.name ?: return@mapNotNull null
        SongCandidate(uri = uri, title = title, artist = item.artists.orEmpty().mapNotNull { it?.name }.joinToString(", "))
    }
    val artists = artists?.items.orEmpty().mapNotNull { item ->
        val uri = item?.uri ?: return@mapNotNull null
        val name = item.name ?: return@mapNotNull null
        SongCandidate(uri = uri, title = name, artist = "", isArtist = true)
    }
    val albums = albums?.items.orEmpty().mapNotNull { item ->
        val uri = item?.uri ?: return@mapNotNull null
        val title = item.name ?: return@mapNotNull null
        SongCandidate(uri = uri, title = title, artist = item.artists.orEmpty().mapNotNull { it?.name }.joinToString(", "), isAlbum = true)
    }
    return tracks + artists + albums
}
