package com.lukeneedham.bar.nav

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.util.concurrent.ConcurrentHashMap

/**
 * Turns the apps of Android (with their drawable icons) into what the bar shows (with image bitmaps), at the size of an icon in the bar.
 * Part of the wiring [NavBarView] does: the bar itself never sees a drawable. An icon is drawn once and kept while its drawable is the same one.
 * Drawing is the slow part (an adaptive icon takes a moment), so the icons of every app are drawn ahead on a background thread ([of] may be called
 * from any thread), and a key typed in the search finds them ready instead of drawing the matches on the main thread.
 */
class NavBarIcons(context: Context) {

    private val sizePx = (ICON_DP * context.resources.displayMetrics.density).toInt()
    private val cache = ConcurrentHashMap<String, Pair<Drawable, ImageBitmap>>()

    fun of(app: RecentApps.App): NavBarApp {
        val cached = cache[app.packageName]?.takeIf { it.first === app.icon }
        val icon = cached?.second ?: app.icon.toImageBitmap(sizePx).also { cache[app.packageName] = app.icon to it }
        return NavBarApp(app.packageName, app.label, icon)
    }

    private fun Drawable.toImageBitmap(sizePx: Int): ImageBitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        // A copy, because the bounds of a shared drawable are not ours to change
        val copy = constantState?.newDrawable()?.mutate() ?: this
        copy.setBounds(0, 0, sizePx, sizePx)
        copy.draw(Canvas(bitmap))
        return bitmap.asImageBitmap()
    }

    private companion object {
        const val ICON_DP = 32
    }
}
