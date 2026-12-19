package com.lukeneedham.bar.nav

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

/** An app as the bar shows it. The icon is already an [ImageBitmap]: the bar knows nothing of Android's drawables. [packageName] says which app it is. */
@Immutable
class NavBarApp(val packageName: String, val label: String, val icon: ImageBitmap)
