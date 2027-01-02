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

    /** The Spotify client ID, the sign in for searching and letting Spotify allow Bar. */
    @Serializable
    data object SpotifySettings : Route

    /** What Bar knows about the user's own music: top artists, top songs and what was played lately. */
    @Serializable
    data object MusicTaste : Route

    /** The accounts and models, and the active model of each job. */
    @Serializable
    data object Models : Route

    /** One account to edit, or a new one when [id] is null. */
    @Serializable
    data class Account(val id: String? = null) : Route

    /** One model to edit, or a new one when [id] is null. */
    @Serializable
    data class Model(val id: String) : Route

    @Serializable
    data object Commands : Route

    @Serializable
    data object VoiceTest : Route

    @Serializable
    data object Notes : Route

    /** The conversations with the language model. */
    @Serializable
    data object Conversations : Route

    /** One conversation with the language model, read like a messaging app. */
    @Serializable
    data class Conversation(val id: Long) : Route

    /** Every app, to pick the one whose settings to open. */
    @Serializable
    data object Apps : Route

    /** The settings of the app [packageName] within Bar: its nicknames, and whether Bar shows it. */
    @Serializable
    data class AppSettings(val packageName: String) : Route

    /** The people that "message ..." opens a chat with, each with the phone's photo of them. */
    @Serializable
    data object Contacts : Route

    @Serializable
    data object Debug : Route

    @Serializable
    data object Logs : Route

    @Serializable
    data object Crashes : Route

    @Serializable
    data object Network : Route
}
