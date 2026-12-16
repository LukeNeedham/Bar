package com.lukeneedham.bar.voice.platform

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.lukeneedham.bar.voice.bike.BikeModeForeground
import com.lukeneedham.bar.voice.bike.SignalSender
import com.lukeneedham.bar.voice.permission.Permission
import com.lukeneedham.bar.voice.permission.PermissionsGateway
import com.lukeneedham.common.logger.Logger
import java.io.File
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Signal has no API for voice notes, so the message is shared to Signal as an audio file ("Send" to Signal), and the accessibility service picks
 * the contact and taps send, behind a touch shield. Then Bike Mode comes back.
 */
class AndroidSignalSender(
    private val context: Context,
    private val handoff: SignalHandoff,
    private val overlay: TouchShieldOverlay,
    private val foreground: BikeModeForeground,
    private val permissions: PermissionsGateway,
) : SignalSender {

    override suspend fun send(contact: String, filePath: String): Boolean {
        if (!permissions.isGranted(Permission.Accessibility) || !permissions.isGranted(Permission.Overlay)) {
            Logger.w("Signal handoff needs the accessibility service and the overlay permission", tag = "BikeMode")
            return false
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(filePath))
        val result = handoff.begin(contact)
        overlay.show()
        try {
            val intent = Intent(Intent.ACTION_SEND)
                .setType("audio/mp4")
                .setPackage(signalPackage)
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.clipData = ClipData.newRawUri("", uri)
            context.startActivity(intent)
            return withTimeoutOrNull(timeoutMs) { result.await() } ?: false
        } catch (e: ActivityNotFoundException) {
            Logger.e("Signal is not installed", e, tag = "BikeMode")
            return false
        } finally {
            handoff.clear()
            overlay.hide()
            foreground.bringToFront()
        }
    }

    override fun cancel() {
        handoff.finish(false)
    }

    private companion object {
        const val signalPackage = "org.thoughtcrime.securesms"
        const val timeoutMs = 40_000L
    }
}
