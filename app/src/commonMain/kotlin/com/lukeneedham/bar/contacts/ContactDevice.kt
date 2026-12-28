package com.lukeneedham.bar.contacts

import androidx.compose.ui.graphics.ImageBitmap

/** What only the phone can do with contacts. */
interface ContactDevice {
    /** Asks for the contacts permission when it is missing, shows the phone's contact picker (one row for each phone number) and keeps a copy of the photo of the one picked. */
    suspend fun pick(): PickResult

    /** The photo kept at [path] by [pick], or null when there is none. Runs off the main thread. */
    suspend fun photo(path: String): ImageBitmap?
}
