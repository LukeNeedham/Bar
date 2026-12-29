package com.lukeneedham.bar

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.lukeneedham.bar.voice.bike.BikeModeController
import com.lukeneedham.bar.voice.bike.BikeModeState
import com.lukeneedham.bar.voice.platform.AndroidSpotifyAccount
import com.lukeneedham.bar.voice.platform.ExitGesture
import com.lukeneedham.bar.voice.platform.ListeningCue
import com.lukeneedham.bar.ui.Root
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

/**
 * The only activity. It shows Bar's pages. While Bike Mode runs it keeps the screen on, black and dim, swallows every touch (except the exit gesture) and turns the
 * held headset button into [BikeModeController.onTrigger] (a short press stays play/pause).
 */
class MainActivity : ComponentActivity() {

    private val bikeMode: BikeModeController by inject()
    private val cue: ListeningCue by inject()
    private val spotifyAccount: AndroidSpotifyAccount by inject()
    private val exitGesture = ExitGesture(onProgress = { bikeMode.onExitProgress(it) }) { bikeMode.exit() }
    /** The app whose settings the bar's long press menu asked to open, until the navigation has opened that page. */
    private var appSettingsRequest by mutableStateOf<String?>(null)
    private val requestMicrophone = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // A recreated activity (a rotation) must not open the page again.
        if (savedInstanceState == null) appSettingsRequest = intent?.getStringExtra(EXTRA_APP_SETTINGS_PACKAGE)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        lifecycleScope.launch {
            bikeMode.state.collect { state ->
                if (state == BikeModeState.Inactive) {
                    restoreWindow()
                } else {
                    shieldWindow()
                    // Only asked for when Bike Mode is started, not when the app is opened
                    if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                        requestMicrophone.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            }
        }
        spotifyAccount.handleRedirect(intent?.data)
        keepSystemBarsHidden()
        setContent { Root(appSettingsRequest = appSettingsRequest, onAppSettingsRequestHandled = { appSettingsRequest = null }) }
    }

    /**
     * The microphone indicator and swipes from the edge bring the system bars back. While Bike Mode runs they are hidden again at once,
     * so the screen is not left open to presses on them. The indicator itself cannot be switched off by an app.
     */
    private fun keepSystemBarsHidden() {
        ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { view, insets ->
            if (bikeMode.state.value != BikeModeState.Inactive && insets.isVisible(WindowInsetsCompat.Type.systemBars())) {
                WindowInsetsControllerCompat(window, window.decorView).hide(WindowInsetsCompat.Type.systemBars())
            }
            ViewCompat.onApplyWindowInsets(view, insets)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(EXTRA_APP_SETTINGS_PACKAGE)?.let { appSettingsRequest = it }
        spotifyAccount.handleRedirect(intent.data)
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (bikeMode.state.value == BikeModeState.Inactive) return super.dispatchTouchEvent(event)
        exitGesture.onTouch(event)
        return true
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (bikeMode.state.value == BikeModeState.Inactive) return super.onKeyDown(keyCode, event)
        // Which keys the earphones send is to be confirmed on the phone: every key is logged
        if (event.repeatCount == 0) Logger.d("Key down: ${KeyEvent.keyCodeToString(keyCode)}", tag = "BikeMode")
        if (keyCode in triggerKeys) {
            // Tracking is what makes a long press arrive in onKeyLongPress
            event.startTracking()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    /** Holding the button is what activates Bike Mode. */
    override fun onKeyLongPress(keyCode: Int, event: KeyEvent): Boolean {
        if (bikeMode.state.value != BikeModeState.Inactive && keyCode in triggerKeys) {
            // Tells the rider the hold was long enough: a tick to start, a double beep to stop recording
            if (bikeMode.state.value == BikeModeState.Recording) cue.stopped() else cue.held()
            bikeMode.onTrigger()
            return true
        }
        return super.onKeyLongPress(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (bikeMode.state.value != BikeModeState.Inactive && keyCode in triggerKeys) {
            // A press that was not a long press: the button does what it always does
            if (event.isTracking && !event.isCanceled) bikeMode.onShortPress()
            return true
        }
        return super.onKeyUp(keyCode, event)
    }

    private fun shieldWindow() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.attributes = window.attributes.also { it.screenBrightness = shieldBrightness }
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun restoreWindow() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.attributes = window.attributes.also { it.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE }
        WindowInsetsControllerCompat(window, window.decorView).show(WindowInsetsCompat.Type.systemBars())
    }

    companion object {
        /** The package of the app whose settings page to open. */
        const val EXTRA_APP_SETTINGS_PACKAGE = "app_settings_package"
        private const val shieldBrightness = 0.01f
        private val triggerKeys = setOf(
            KeyEvent.KEYCODE_HEADSETHOOK,
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
            KeyEvent.KEYCODE_MEDIA_PLAY,
            KeyEvent.KEYCODE_MEDIA_PAUSE,
        )
    }
}
