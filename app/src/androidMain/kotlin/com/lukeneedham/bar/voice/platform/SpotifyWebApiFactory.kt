package com.lukeneedham.bar.voice.platform

import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.spotify.SpotifyApp
import com.lukeneedham.bar.voice.spotify.SpotifyAuthStore
import com.lukeneedham.bar.voice.spotify.SpotifyWebApi
import io.ktor.client.HttpClient

object SpotifyWebApiFactory {
    fun create(client: HttpClient, settings: SettingsRepository, store: SpotifyAuthStore, app: SpotifyApp) =
        SpotifyWebApi(client, settings, store, app) { System.currentTimeMillis() }
}
