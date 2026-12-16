package com.lukeneedham.bar.voice.platform

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lukeneedham.bar.voice.spotify.SpotifyAuth
import com.lukeneedham.bar.voice.spotify.SpotifyAuthStore
import kotlinx.coroutines.flow.first

private val Context.spotifyDataStore by preferencesDataStore(name = "spotify_auth")

class DataStoreSpotifyAuthStore(private val context: Context) : SpotifyAuthStore {

    override suspend fun load(): SpotifyAuth {
        val preferences = context.spotifyDataStore.data.first()
        return SpotifyAuth(
            accessToken = preferences[accessTokenKey].orEmpty(),
            refreshToken = preferences[refreshTokenKey].orEmpty(),
            expiresAtMs = preferences[expiresAtKey] ?: 0,
        )
    }

    override suspend fun save(auth: SpotifyAuth) {
        context.spotifyDataStore.edit {
            it[accessTokenKey] = auth.accessToken
            it[refreshTokenKey] = auth.refreshToken
            it[expiresAtKey] = auth.expiresAtMs
        }
    }

    private companion object {
        val accessTokenKey = stringPreferencesKey("access_token")
        val refreshTokenKey = stringPreferencesKey("refresh_token")
        val expiresAtKey = longPreferencesKey("expires_at_ms")
    }
}
