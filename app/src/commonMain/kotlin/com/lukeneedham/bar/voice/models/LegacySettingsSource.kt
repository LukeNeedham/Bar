package com.lukeneedham.bar.voice.models

/** Reads the old model settings without changing them. */
interface LegacySettingsSource {
    suspend fun read(): LegacyModelSettings
}
