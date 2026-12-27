package com.lukeneedham.bar.voice.platform

import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.view.KeyEvent
import com.lukeneedham.bar.voice.bike.MusicController
import com.lukeneedham.bar.voice.bike.PlayResult
import com.lukeneedham.bar.voice.songs.MusicKind
import com.lukeneedham.bar.voice.songs.SongCandidate
import com.lukeneedham.bar.voice.songs.SongSearch
import com.lukeneedham.bar.voice.spotify.RemoteResult
import com.lukeneedham.bar.voice.spotify.SpotifyRemote
import com.lukeneedham.bar.voice.taste.TastedSongSearch
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.delay

/** Controls the active media session (Spotify first), which needs notification access. Without a session it sends the media keys. */
class AndroidMusicController(
    private val context: Context,
    private val search: TastedSongSearch,
    private val remote: SpotifyRemote,
) : MusicController {

    private val audioManager = context.getSystemService(AudioManager::class.java)

    override fun pause() {
        val controller = activeController()
        if (controller != null) controller.transportControls.pause() else sendKey(KeyEvent.KEYCODE_MEDIA_PAUSE)
    }

    override fun resume() {
        val controller = activeController()
        if (controller != null) controller.transportControls.play() else sendKey(KeyEvent.KEYCODE_MEDIA_PLAY)
    }

    override fun skipToNext() {
        val controller = activeController()
        if (controller != null) controller.transportControls.skipToNext() else sendKey(KeyEvent.KEYCODE_MEDIA_NEXT)
    }

    /**
     * Players go back to the start of the current song when it has played for a few seconds, and only go to the song before when it is near
     * its start. So the song is first moved to its start, which makes the previous-song call mean the song before.
     */
    override suspend fun skipToPrevious() {
        val controller = activeController()
        if (controller == null) {
            sendKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            return
        }
        controller.transportControls.seekTo(0)
        delay(seekSettleMs)
        controller.transportControls.skipToPrevious()
    }

    override fun restartTrack() {
        val controller = activeController()
        if (controller != null) controller.transportControls.seekTo(0) else Logger.w("No media session: cannot restart the song", tag = "BikeMode")
    }

    override fun volumeUp(steps: Int) = adjustVolume(AudioManager.ADJUST_RAISE, steps)

    override fun volumeDown(steps: Int) = adjustVolume(AudioManager.ADJUST_LOWER, steps)

    private fun adjustVolume(direction: Int, steps: Int) {
        // No volume panel: the screen is black
        repeat(steps) { audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, 0) }
    }

    override fun togglePlayPause() {
        val controller = activeController()
        if (controller == null) {
            sendKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        } else if (controller.playbackState?.state == PlaybackState.STATE_PLAYING) {
            controller.transportControls.pause()
        } else {
            controller.transportControls.play()
        }
    }

    /** The search is the one thing that still goes through the Web API: the App Remote has no text search. It also carries the user's own music, for the ranking. */
    override suspend fun searchSongs(query: String, kind: MusicKind): SongSearch = search.search(query, kind)

    /** Plays through the Spotify App Remote only, which starts the Spotify app when it is not running; there is no other route. */
    override suspend fun play(candidate: SongCandidate): PlayResult = when (val result = remote.play(candidate.uri)) {
        is RemoteResult.Played -> PlayResult.Playing
        is RemoteResult.Connected -> PlayResult.Failed("Spotify connected but did not play")
        is RemoteResult.Failed -> PlayResult.Failed(result.reason)
    }

    private fun activeController(): MediaController? {
        val sessions = context.getSystemService(MediaSessionManager::class.java)
        val listener = ComponentName(context, BikeNotificationListener::class.java)
        val controllers = try {
            sessions.getActiveSessions(listener)
        } catch (e: SecurityException) {
            Logger.w("No notification access: cannot find the media session", e, tag = "BikeMode")
            return null
        }
        return controllers.firstOrNull { it.packageName == spotifyPackage } ?: controllers.firstOrNull()
    }

    private fun sendKey(keyCode: Int) {
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private companion object {
        const val spotifyPackage = "com.spotify.music"
        const val seekSettleMs = 400L
    }
}
