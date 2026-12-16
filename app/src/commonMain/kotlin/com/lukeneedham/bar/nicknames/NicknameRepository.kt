package com.lukeneedham.bar.nicknames

import kotlinx.coroutines.flow.Flow

/** Where the nicknames of apps are kept. */
interface NicknameRepository {
    /** The nicknames of each app that has some, as typed (separated by commas), by package name. Emits again on every change. */
    val nicknames: Flow<Map<String, String>>

    /** Sets the nicknames of the app [packageName] to [text]; blank text removes them. */
    suspend fun set(packageName: String, text: String)
}
