package com.lukeneedham.bar.nicknames

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidInstalledApps(private val context: Context) : InstalledAppsGateway {

    override suspend fun load(): List<InstalledApp> = withContext(Dispatchers.Default) {
        val packages = context.packageManager
        packages.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .distinctBy { it.activityInfo.packageName }
            .filter { it.activityInfo.packageName != context.packageName }
            .map { info ->
                InstalledApp(info.activityInfo.packageName, info.loadLabel(packages).toString(), bitmapOf(info.loadIcon(packages)))
            }
            .sortedBy { it.label.lowercase() }
    }

    private fun bitmapOf(drawable: Drawable): androidx.compose.ui.graphics.ImageBitmap {
        val bitmap = Bitmap.createBitmap(iconPx, iconPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, iconPx, iconPx)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }

    private companion object {
        const val iconPx = 96
    }
}
