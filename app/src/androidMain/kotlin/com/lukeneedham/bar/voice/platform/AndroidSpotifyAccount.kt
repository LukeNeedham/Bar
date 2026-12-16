package com.lukeneedham.bar.voice.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import com.lukeneedham.bar.voice.spotify.SpotifyAccount
import com.lukeneedham.bar.voice.spotify.SpotifyWebApi
import com.lukeneedham.common.logger.Logger
import java.security.MessageDigest
import java.security.SecureRandom
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** The Spotify sign in (authorization code with PKCE) in the browser. The browser comes back to the app with `bikemode://spotify`. */
class AndroidSpotifyAccount(
    private val context: Context,
    private val api: SpotifyWebApi,
    private val scope: CoroutineScope,
) : SpotifyAccount {

    @Volatile
    private var verifier: String? = null

    override fun startLogin(clientId: String): Boolean {
        if (clientId.isBlank()) return false
        val newVerifier = randomVerifier()
        verifier = newVerifier
        val uri = Uri.parse(SpotifyWebApi.authorizeUrl).buildUpon()
            .appendQueryParameter("client_id", clientId.trim())
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("redirect_uri", SpotifyWebApi.redirectUri)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("code_challenge", challenge(newVerifier))
            .appendQueryParameter("scope", SpotifyWebApi.scopes)
            .build()
        return try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (e: ActivityNotFoundException) {
            Logger.e("No browser for the Spotify sign in", e, tag = "BikeMode")
            false
        }
    }

    override suspend fun isConnected(): Boolean = api.isConnected()

    /** The browser came back: [uri] carries the code of the sign in. Anything else is ignored. */
    fun handleRedirect(uri: Uri?) {
        if (uri == null || uri.scheme != "bikemode" || uri.host != "spotify") return
        val code = uri.getQueryParameter("code")
        val currentVerifier = verifier
        if (code == null || currentVerifier == null) {
            Logger.w("Spotify sign in did not finish: ${uri.getQueryParameter("error")}", tag = "BikeMode")
            return
        }
        verifier = null
        scope.launch {
            val connected = api.completeLogin(code, currentVerifier)
            Logger.i("Spotify connected: $connected", tag = "BikeMode")
        }
    }

    private fun randomVerifier(): String {
        val bytes = ByteArray(64).also { SecureRandom().nextBytes(it) }
        return Base64.encodeToString(bytes, base64Flags)
    }

    private fun challenge(verifier: String): String {
        val hash = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        return Base64.encodeToString(hash, base64Flags)
    }

    private companion object {
        const val base64Flags = Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
    }
}
