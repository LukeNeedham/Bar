package com.lukeneedham.bar.voice.platform

import android.content.Context
import android.os.SystemClock
import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.spotify.RemoteResult
import com.lukeneedham.bar.voice.spotify.SpotifyRemote
import com.lukeneedham.common.logger.Logger
import com.spotify.android.appremote.api.ConnectionParams
import com.spotify.android.appremote.api.Connector
import com.spotify.android.appremote.api.SpotifyAppRemote
import com.spotify.protocol.client.CallResult
import kotlinx.coroutines.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/** [SpotifyRemote] with Spotify's App Remote SDK. The client id is the one of the settings, and the redirect uri is the one of the Web API login. */
class AndroidSpotifyRemote(
    private val context: Context,
    private val settings: SettingsRepository,
) : SpotifyRemote {

    override suspend fun connect(): RemoteResult = withRemote { _, connectMillis ->
        RemoteResult.Connected(connectMillis)
    }

    override suspend fun play(uri: String): RemoteResult = withRemote { remote, connectMillis ->
        val canPlayOnDemand = try {
            await(remote.userApi.capabilities).canPlayOnDemand
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Logger.w("Could not read the capabilities: ${e.message}", tag = "SpotifyRemote")
            null
        }
        await(remote.playerApi.play(uri))
        RemoteResult.Played(connectMillis, canPlayOnDemand)
    }

    /** Connects, runs [block] and disconnects. A failure of either is the result, with the stage it happened at. */
    private suspend fun withRemote(block: suspend (SpotifyAppRemote, Long) -> RemoteResult): RemoteResult {
        val clientId = settings.load().spotifyClientId
        if (clientId.isBlank()) return RemoteResult.Failed("setup", "NoClientId", "No Spotify client ID in the settings")
        val started = SystemClock.elapsedRealtime()
        val remote = try {
            connect(clientId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Logger.e("Spotify App Remote could not connect", e, tag = "SpotifyRemote")
            return failed("connect", e)
        }
        val connectMillis = SystemClock.elapsedRealtime() - started
        Logger.i("Spotify App Remote connected in $connectMillis ms", tag = "SpotifyRemote")
        return try {
            block(remote, connectMillis)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Logger.e("Spotify App Remote could not play", e, tag = "SpotifyRemote")
            failed("play", e)
        } finally {
            SpotifyAppRemote.disconnect(remote)
        }
    }

    private fun failed(stage: String, error: Throwable) =
        RemoteResult.Failed(stage, error::class.java.name, error.message.orEmpty())

    private suspend fun connect(clientId: String): SpotifyAppRemote = suspendCancellableCoroutine { continuation ->
        val params = ConnectionParams.Builder(clientId)
            .setRedirectUri(redirectUri)
            .showAuthView(true)
            .build()
        SpotifyAppRemote.connect(
            context,
            params,
            object : Connector.ConnectionListener {
                override fun onConnected(spotifyAppRemote: SpotifyAppRemote) {
                    continuation.resume(spotifyAppRemote)
                }

                override fun onFailure(error: Throwable) {
                    continuation.resumeWithException(error)
                }
            },
        )
    }

    private suspend fun <T : Any> await(call: CallResult<T>): T = suspendCancellableCoroutine { continuation ->
        call.setResultCallback { value -> continuation.resume(value) }
            .setErrorCallback { error -> continuation.resumeWithException(error) }
        continuation.invokeOnCancellation { call.cancel() }
    }

    private companion object {
        const val redirectUri = "bikemode://spotify"
    }
}
