package com.lukeneedham.bar.voice.spotify

import com.lukeneedham.bar.voice.bike.PlayResult
import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.songs.SongCandidate
import com.lukeneedham.bar.voice.songs.SongSearch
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
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.http.parameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Plays music in the Spotify app through the Spotify Web API, in the background: the app never comes to the front. Needs Premium, and a
 * client ID of the user's own Spotify app (PKCE sign in, no secret). [now] is the time in milliseconds.
 */
class SpotifyWebApi(
    private val client: HttpClient,
    private val settings: SettingsRepository,
    private val store: SpotifyAuthStore,
    private val app: SpotifyApp,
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

    /** Searches [query] once and returns the tracks and artists found, for Bar to rank. Nothing plays. */
    suspend fun searchSongs(query: String): SongSearch {
        var stage = "getting the access token"
        return try {
            withTimeoutOrNull(timeoutMs) { search(query) { stage = it } } ?: run {
                Logger.w("Spotify timed out while $stage", tag = "BikeMode")
                SongSearch.Failed("Timed out after ${timeoutMs / 1000} s while $stage")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Spotify search failed", e, tag = "BikeMode")
            SongSearch.Failed("${e::class.simpleName}: ${e.message}")
        }
    }

    /** Plays [candidate] on the phone. */
    suspend fun playSong(candidate: SongCandidate): PlayResult {
        return try {
            withTimeoutOrNull(playTimeoutMs) { playCandidate(candidate) } ?: run {
                Logger.w("Spotify timed out", tag = "BikeMode")
                PlayResult.Failed("Timed out after ${playTimeoutMs / 1000} s")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Spotify play failed", e, tag = "BikeMode")
            PlayResult.Failed("${e::class.simpleName}: ${e.message}")
        }
    }

    private suspend fun playCandidate(candidate: SongCandidate): PlayResult {
        val token = accessToken() ?: return PlayResult.NotConnected
        val request = if (candidate.isArtist) {
            SpotifyPlayRequestDto(contextUri = candidate.uri)
        } else {
            SpotifyPlayRequestDto(uris = listOf(candidate.uri))
        }
        Logger.i("Spotify plays: $request", tag = "BikeMode")
        return play(token, request, candidate.uri)
    }

    /** [onStage] is told what is waited for, so that a timeout can say where it hung. */
    private suspend fun search(query: String, onStage: (String) -> Unit): SongSearch {
        val token = accessToken() ?: return SongSearch.NotConnected
        onStage("waiting for the search answer")
        val response = client.get("$apiUrl/search") {
            header(HttpHeaders.Authorization, "Bearer $token")
            parameter("q", query)
            parameter("type", "track,artist")
            parameter("limit", searchLimit)
            // No market: "from_token" needs the user-read-private scope, which Bar does not ask for, and the search answered 403 "Insufficient client scope".
            // With the user's own token Spotify uses the country of the account anyway, so what is not available there is still dropped.
        }
        if (!response.status.isSuccess()) {
            Logger.w("Spotify search answered ${response.status}", tag = "BikeMode")
            return SongSearch.Failed("HTTP ${response.status.value} ${response.status.description}")
        }
        return SongSearch.Found(response.body<SpotifySearchDto>().toCandidates())
    }

    private suspend fun play(token: String, request: SpotifyPlayRequestDto, uri: String): PlayResult {
        val first = putPlay(token, request, deviceId = null)
        if (first.status.isSuccess()) return PlayResult.Playing
        // Nothing is active: the Spotify app has to be running on the phone before it can be told to play, so it is started and waited for
        var deviceId = findDevice(token)
        var started = false
        if (deviceId == null) {
            started = app.launch()
            Logger.i("Spotify had no device (answered ${first.status.value}), the app was started: $started", tag = "BikeMode")
            if (started) deviceId = waitForDevice(token)
        }
        if (deviceId == null) {
            val answer = answerOf(first)
            Logger.w("Spotify has no device to play on (answered $answer)", tag = "BikeMode")
            if (!started) return PlayResult.Failed("No device to play on, and the Spotify app could not be started: Spotify answered $answer")
            // Last resort: the app opens on the song, and a ":play" uri starts it
            val opened = app.open("$uri:play")
            val hint = if (opened) ": the song was opened in the app, press play if it did not start" else ""
            return PlayResult.Failed("Spotify was started but did not show up as a device in ${deviceWaitMs / 1000} s (Spotify answered $answer)$hint")
        }
        var last = first
        for (attempt in 1..playAttempts) {
            val response = putPlay(token, request, deviceId)
            if (response.status.isSuccess()) return PlayResult.Playing
            last = response
            // An app that has just started may need a moment; a refusal (Premium, a bad request) will not change by waiting
            val status = response.status.value
            if (status != notFound && status < serverErrors) break
            if (attempt < playAttempts) delay(retryDelayMs)
        }
        if (last.status.value == notFound && !started && app.launch()) {
            // The account still listed a phone whose app is not running: start it, and try again once it is there
            Logger.i("Spotify listed a device that did not answer: the app was started", tag = "BikeMode")
            waitForDevice(token)?.let { fresh ->
                val response = putPlay(token, request, fresh)
                if (response.status.isSuccess()) return PlayResult.Playing
                last = response
            }
        }
        val answer = answerOf(last)
        Logger.w("Spotify play answered $answer", tag = "BikeMode")
        return PlayResult.Failed("Spotify refused to play: $answer")
    }

    /** Waits for the Spotify app that was just started to show up as a device, and returns it; null when it did not in time. */
    private suspend fun waitForDevice(token: String): String? {
        var waited = 0L
        while (waited < deviceWaitMs) {
            delay(devicePollMs)
            waited += devicePollMs
            findDevice(token)?.let { return it }
        }
        return null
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
        return SpotifyDevicePicker.pick(response.body<SpotifyDevicesDto>().devices.orEmpty())
    }

    /** "403 Forbidden: Player command failed: Premium required": the status, and the message that Spotify gives with it. */
    private suspend fun answerOf(response: HttpResponse): String {
        val message = try {
            response.bodyAsText().let { body -> Regex("\"message\"\\s*:\\s*\"([^\"]*)\"").find(body)?.groupValues?.get(1) ?: body.take(160) }
        } catch (e: Exception) {
            ""
        }
        val status = "${response.status.value} ${response.status.description}"
        return if (message.isBlank()) status else "$status: $message"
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

        /** Playing may have to start the Spotify app and wait for it, so it gets longer than a search. */
        private const val playTimeoutMs = 30000L

        /** How long a Spotify app that was just started is waited for, asking for the devices this often. */
        private const val deviceWaitMs = 15000L
        private const val devicePollMs = 1000L
        private const val playAttempts = 3
        private const val retryDelayMs = 1500L
        private const val notFound = 404
        private const val serverErrors = 500

        /** The most results per type that the search answers with today. */
        private const val searchLimit = 10
        private const val marginMs = 60000L
        private const val defaultLifetimeSeconds = 3600L
    }
}
