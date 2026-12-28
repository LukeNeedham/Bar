package com.lukeneedham.bar.apps

import androidx.compose.ui.graphics.ImageBitmap

/** One app of the list, with its nicknames as typed, and whether Bar leaves it out. */
class AppItem(val packageName: String, val label: String, val icon: ImageBitmap?, val nicknames: String, val isHidden: Boolean = false)
