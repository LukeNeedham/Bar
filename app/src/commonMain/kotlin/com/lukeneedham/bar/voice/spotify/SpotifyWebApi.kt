package com.lukeneedham.bar.voice.spotify

import com.lukeneedham.bar.voice.bike.PlayResult
import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.common.logger.Logger
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.http.parameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Plays music in the Spotify app through the Spotify Web API, in the background: the app never comes to the front. Needs Premium, and a
 * client ID of the user's own Spotify app (PKCE sign in, no secret). [now] is the time in milliseconds.
 */
class SpotifyWebApi(
    private val client: HttpClient,
    private val settings: SettingsRepository,
    private val store: SpotifyAuthStore,
    private val now: () -> Long,
) {

    suspend fun isConnected(): Boolean = store.load().refreshToken.isNotBlank()

    /** Trades the [code] of the sign in for tokens. */
    suspend fun completeLogin(code: String, verifier: String): Boolean {
        val clientId = settings.load().spotifyClientId
        if (clientId.isBlank()) return false
        return try {
            val response = client.submitForm(
                url = tokenUrl,
                formParameters = parameters {
                    append("grant_type", "authorization_code")
                    append("code", code)
                    append("redirect_uri", redirectUri)
                    append("client_id", clientId)
                    append("code_verifier", verifier)
                },
            )
            saveTokens(response, previousRefreshToken = "")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Spotify sign in failed", e, tag = "BikeMode")
            false
        }
    }

    /** Searches [query]: an artist when the name is the same, else the best song. Plays it on the phone. */
    suspend fun playSearch(query: String): PlayResult {
        return try {
            withTimeoutOrNull(timeoutMs) { search(query) } ?: run {
                Logger.w("Spotify timed out", tag = "BikeMode")
                PlayResult.Failed
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Spotify play failed", e, tag = "BikeMode")
            PlayResult.Failed
        }
    }

    private suspend fun search(query: String): PlayResult {
        val token = accessToken() ?: return PlayResult.NotConnected
        val response = client.get("$apiUrl/search") {
            header(HttpHeaders.Authorization, "Bearer $token")
            parameter("q", query)
            parameter("type", "track,artist")
            parameter("limit", 1)
        }
        if (!response.status.isSuccess()) {
            Logger.w("Spotify search answered ${response.status}", tag = "BikeMode")
            return PlayResult.Failed
        }
        val result = response.body<SpotifySearchDto>()
        val artist = result.artists?.items?.firstOrNull { it?.uri != null }
        val track = result.tracks?.items?.firstOrNull { it?.uri != null }
        val request = when {
            artist != null && (track == null || artist.name.orEmpty().trim().equals(query.trim(), ignoreCase = true)) ->
                SpotifyPlayRequestDto(contextUri = artist.uri)
            track != null -> SpotifyPlayRequestDto(uris = listOf(track.uri.orEmpty()))
            else -> {
                Logger.w("Spotify found nothing for: $query", tag = "BikeMode")
                return PlayResult.Failed
            }
        }
        Logger.i("Spotify plays: $request for: $query", tag = "BikeMode")
        return play(token, request)
    }

    private suspend fun play(token: String, request: SpotifyPlayRequestDto): PlayResult {
        val first = putPlay(token, request, deviceId = null)
        if (first.status.isSuccess()) return PlayResult.Playing
        // 404: no device is active right now, pick the phone from the devices that are signed in
        val deviceId = findDevice(token)
        if (deviceId == null) {
            Logger.w("Spotify has no device to play on (answered ${first.status})", tag = "BikeMode")
            return PlayResult.Failed
        }
        val second = putPlay(token, request, deviceId)
        if (!second.status.isSuccess()) Logger.w("Spotify play answered ${second.status}", tag = "BikeMode")
        return if (second.status.isSuccess()) PlayResult.Playing else PlayResult.Failed
    }

    private suspend fun putPlay(token: String, request: SpotifyPlayRequestDto, deviceId: String?): HttpResponse =
        client.put("$apiUrl/me/player/play") {
            header(HttpHeaders.Authorization, "Bearer $token")
            if (deviceId != null) parameter("device_id", deviceId)
            contentType(ContentType.Application.Json)
            setBody(request)
        }

    private suspend fun findDevice(token: String): String? {
        val response = client.get("$apiUrl/me/player/devices") { header(HttpHeaders.Authorization, "Bearer $token") }
        if (!response.status.isSuccess()) return null
        val devices = response.body<SpotifyDevicesDto>().devices.orEmpty().filter { it.id != null }
        val device = devices.firstOrNull { it.isActive == true }
            ?: devices.firstOrNull { it.type.equals("Smartphone", ignoreCase = true) }
            ?: devices.firstOrNull()
        return device?.id
    }

    /** A token that is still valid, refreshed when it ran out. Null when not connected. */
    private suspend fun accessToken(): String? {
        val auth = store.load()
        if (auth.refreshToken.isBlank()) return null
        if (auth.accessToken.isNotBlank() && now() < auth.expiresAtMs - marginMs) return auth.accessToken
        val clientId = settings.load().spotifyClientId
        if (clientId.isBlank()) return null
        val response = client.submitForm(
            url = tokenUrl,
            formParameters = parameters {
                append("grant_type", "refresh_token")
                append("refresh_token", auth.refreshToken)
                append("client_id", clientId)
            },
        )
        if (!saveTokens(response, previousRefreshToken = auth.refreshToken)) return null
        return store.load().accessToken.ifBlank { null }
    }

    private suspend fun saveTokens(response: HttpResponse, previousRefreshToken: String): Boolean {
        if (!response.status.isSuccess()) {
            Logger.w("Spotify token request answered ${response.status}", tag = "BikeMode")
            return false
        }
        val tokens = response.body<SpotifyTokenDto>()
        val accessToken = tokens.accessToken ?: return false
        val refreshToken = tokens.refreshToken ?: previousRefreshToken
        if (refreshToken.isBlank()) return false
        val lifetimeMs = (tokens.expiresIn ?: defaultLifetimeSeconds) * 1000
        store.save(SpotifyAuth(accessToken = accessToken, refreshToken = refreshToken, expiresAtMs = now() + lifetimeMs))
        return true
    }

    companion object {
        const val redirectUri = "bikemode://spotify"
        const val authorizeUrl = "https://accounts.spotify.com/authorize"
        const val scopes = "user-modify-playback-state user-read-playback-state"
        private const val tokenUrl = "https://accounts.spotify.com/api/token"
        private const val apiUrl = "https://api.spotify.com/v1"
        private const val timeoutMs = 10000L
        private const val marginMs = 60000L
        private const val defaultLifetimeSeconds = 3600L
    }
}
