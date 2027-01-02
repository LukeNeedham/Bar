package com.lukeneedham.bar.voice.spotify

import com.lukeneedham.bar.voice.taste.TasteApi
import com.lukeneedham.bar.voice.taste.TasteCall
import com.lukeneedham.bar.voice.taste.TasteTrack
import com.lukeneedham.common.logger.Logger
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Asks Spotify about the user's own music (top artists and tracks, recently played, saved tracks). A 403 means that the token on the phone
 * was made before Bar asked for these permissions: it is answered as [TasteCall.NeedsLogin], never as a failure of playing.
 */
class SpotifyTasteApi(
    private val client: HttpClient,
    private val web: SpotifyWebApi,
) : TasteApi {

    override suspend fun topArtists(): TasteCall<List<String>> =
        decode(call("/me/top/artists", "limit" to listLimit.toString())) { response ->
            response.body<SpotifyItemsDto>().items.orEmpty().mapNotNull { it?.name }
        }

    override suspend fun topTracks(): TasteCall<List<TasteTrack>> =
        decode(call("/me/top/tracks", "limit" to listLimit.toString())) { response ->
            response.body<SpotifyItemsDto>().items.orEmpty().mapNotNull { it.toTasteTrack() }
        }

    override suspend fun recentTracks(): TasteCall<List<TasteTrack>> =
        decode(call("/me/player/recently-played", "limit" to recentLimit.toString())) { response ->
            response.body<SpotifyPlayHistoryDto>().items.orEmpty().mapNotNull { it?.track.toTasteTrack() }
        }

    override suspend fun savedAmong(uris: List<String>): TasteCall<Set<String>> {
        val ids = uris.filter { it.startsWith(trackPrefix) }.distinct().take(maxContainsIds)
        if (ids.isEmpty()) return TasteCall.Ok(emptySet())
        val result = call("/me/tracks/contains", "ids" to ids.joinToString(",") { it.removePrefix(trackPrefix) })
        return decode(result) { response ->
            val flags = response.body<List<Boolean?>>()
            ids.filterIndexed { index, _ -> flags.getOrNull(index) == true }.toSet()
        }
    }

    private fun SpotifyItemDto?.toTasteTrack(): TasteTrack? {
        val uri = this?.uri ?: return null
        val title = name ?: return null
        return TasteTrack(uri = uri, title = title, artist = artists.orEmpty().mapNotNull { it?.name }.joinToString(", "))
    }

    private suspend fun call(path: String, vararg params: Pair<String, String>): TasteCall<HttpResponse> {
        val token = web.accessToken() ?: return TasteCall.NotConnected
        return try {
            val response = withTimeoutOrNull(timeoutMs) {
                client.get("$apiUrl$path") {
                    header(HttpHeaders.Authorization, "Bearer $token")
                    params.forEach { (name, value) -> parameter(name, value) }
                }
            } ?: return TasteCall.Failed("Timed out after ${timeoutMs / 1000} s")
            when {
                response.status == HttpStatusCode.Forbidden -> TasteCall.NeedsLogin
                !response.status.isSuccess() -> TasteCall.Failed("HTTP ${response.status.value} ${response.status.description}")
                else -> TasteCall.Ok(response)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Spotify call $path failed", e, tag = "Taste")
            TasteCall.Failed("${e::class.simpleName}: ${e.message}")
        }
    }

    private suspend fun <R> decode(result: TasteCall<HttpResponse>, map: suspend (HttpResponse) -> R): TasteCall<R> = when (result) {
        is TasteCall.Ok -> try {
            TasteCall.Ok(map(result.value))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Spotify answer could not be read", e, tag = "Taste")
            TasteCall.Failed("${e::class.simpleName}: ${e.message}")
        }
        TasteCall.NotConnected -> TasteCall.NotConnected
        TasteCall.NeedsLogin -> TasteCall.NeedsLogin
        is TasteCall.Failed -> result
    }

    private companion object {
        const val apiUrl = "https://api.spotify.com/v1"
        const val trackPrefix = "spotify:track:"
        const val timeoutMs = 10000L
        const val listLimit = 20
        const val recentLimit = 50
        const val maxContainsIds = 50
    }
}
