package com.lukeneedham.bar.voice.platform

import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.spotify.SpotifyAuthStore
import com.lukeneedham.bar.voice.spotify.SpotifyWebApi
import io.ktor.client.HttpClient

object SpotifyWebApiFactory {
    fun create(client: HttpClient, settings: SettingsRepository, store: SpotifyAuthStore) =
        SpotifyWebApi(client, settings, store) { System.currentTimeMillis() }
}
