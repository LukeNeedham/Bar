package com.lukeneedham.bar.voice.platform

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

object AppScopeFactory {
    /** The scope of Bike Mode: the main thread, because speech recognition and the media controls need it. */
    fun create(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
}
