package com.lukeneedham.bar.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** The destinations of the app, one per page: [Settings] is `SettingsPage`, and so on. */
@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Settings : Route

    @Serializable
    data object VoiceSettings : Route

    @Serializable
    data object BikeMode : Route

    @Serializable
    data object Commands : Route

    @Serializable
    data object Notes : Route

    @Serializable
    data object Nicknames : Route

    @Serializable
    data object Debug : Route

    @Serializable
    data object Logs : Route

    @Serializable
    data object Crashes : Route

    @Serializable
    data object Network : Route
}
