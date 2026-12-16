package com.lukeneedham.bar.voice.spotify

interface SpotifyAuthStore {
    suspend fun load(): SpotifyAuth
    suspend fun save(auth: SpotifyAuth)
}
