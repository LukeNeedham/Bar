package com.lukeneedham.bar.voice.platform

import android.content.Context
import android.content.Intent
import com.lukeneedham.bar.MainActivity
import com.lukeneedham.bar.voice.bike.BikeModeForeground
import com.lukeneedham.common.logger.Logger

/** Allowed from the background because the app may draw over other apps. */
class AndroidBikeModeForeground(private val context: Context) : BikeModeForeground {

    override fun bringToFront() {
        val intent = Intent(context, MainActivity::class.java).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP,
        )
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Logger.e("Could not bring Bike Mode back to the front", e, tag = "BikeMode")
        }
    }
}
