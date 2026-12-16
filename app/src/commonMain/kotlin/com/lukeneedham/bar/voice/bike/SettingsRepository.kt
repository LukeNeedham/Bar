package com.lukeneedham.bar.voice.bike

interface SettingsRepository {
    suspend fun load(): BikeSettings
    suspend fun save(settings: BikeSettings)
}
