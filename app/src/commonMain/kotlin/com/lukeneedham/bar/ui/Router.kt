package com.lukeneedham.bar.ui

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.lukeneedham.bar.contacts.ui.ContactsPage
import com.lukeneedham.bar.apps.AppSettingsPage
import com.lukeneedham.bar.apps.AppsPage
import com.lukeneedham.bar.voice.models.ui.AccountPage
import com.lukeneedham.bar.voice.models.ui.ModelPage
import com.lukeneedham.bar.voice.models.ui.ModelsPage
import com.lukeneedham.bar.voice.ui.BikeModePage
import com.lukeneedham.bar.voice.ui.CommandsPage
import com.lukeneedham.bar.voice.ui.ConversationPage
import com.lukeneedham.bar.voice.ui.ConversationsPage
import com.lukeneedham.bar.voice.ui.MusicTastePage
import com.lukeneedham.bar.voice.ui.NotesPage
import com.lukeneedham.bar.voice.ui.SpotifySettingsPage
import com.lukeneedham.bar.voice.ui.VoiceSettingsPage
import com.lukeneedham.bar.voice.ui.VoiceTestPage
import com.lukeneedham.common.ui.CrashesPage
import com.lukeneedham.common.ui.DebugPage
import com.lukeneedham.common.ui.LogsPage
import com.lukeneedham.common.ui.NetworkPage

/** Calls the page of [route], with the navigation as lambdas. The only place that calls a page. */
@Composable
fun Router(backStack: NavBackStack<NavKey>, route: Route) {
    // The common actions are defined once here, never repeated in each branch
    fun navigateTo(target: Route) { backStack.add(target) }
    fun onBack() { backStack.removeLastOrNull() }

    when (route) { // exhaustive: no `else`
        Route.Settings -> SettingsPage(
            onOpenDebug = { navigateTo(Route.Debug) },
            onOpenVoiceSettings = { navigateTo(Route.VoiceSettings) },
            onOpenModels = { navigateTo(Route.Models) },
            onOpenSpotify = { navigateTo(Route.SpotifySettings) },
            onOpenApps = { navigateTo(Route.Apps) },
            onOpenContacts = { navigateTo(Route.Contacts) },
        )

        Route.Contacts -> ContactsPage(onBack = ::onBack)

        Route.Apps -> AppsPage(onOpenApp = { navigateTo(Route.AppSettings(it)) }, onBack = ::onBack)

        is Route.AppSettings -> AppSettingsPage(packageName = route.packageName, onBack = ::onBack)

        Route.VoiceSettings -> VoiceSettingsPage(
            onOpenCommands = { navigateTo(Route.Commands) },
            onOpenVoiceTest = { navigateTo(Route.VoiceTest) },
            onOpenNotes = { navigateTo(Route.Notes) },
            onOpenConversations = { navigateTo(Route.Conversations) },
            onOpenBikeMode = { navigateTo(Route.BikeMode) },
        )

        Route.SpotifySettings -> SpotifySettingsPage(onOpenMusic = { navigateTo(Route.MusicTaste) }, onBack = ::onBack)

        Route.MusicTaste -> MusicTastePage(onBack = ::onBack)

        Route.Models -> ModelsPage(
            onBack = ::onBack,
            onOpenAccount = { navigateTo(Route.Account(it)) },
            onOpenModel = { navigateTo(Route.Model(it)) },
        )

        is Route.Account -> AccountPage(accountId = route.id, onBack = ::onBack)

        is Route.Model -> ModelPage(modelId = route.id, onBack = ::onBack)

        Route.Commands -> CommandsPage(onBack = ::onBack)

        Route.VoiceTest -> VoiceTestPage(onBack = ::onBack)

        Route.Notes -> NotesPage(onBack = ::onBack)

        Route.Conversations -> ConversationsPage(onOpen = { navigateTo(Route.Conversation(it)) }, onBack = ::onBack)

        is Route.Conversation -> ConversationPage(conversationId = route.id, onBack = ::onBack)

        Route.BikeMode -> BikeModePage(onExit = ::onBack)

        Route.Debug -> DebugPage(
            onBack = ::onBack,
            onOpenLogs = { navigateTo(Route.Logs) },
            onOpenCrashes = { navigateTo(Route.Crashes) },
            onOpenNetwork = { navigateTo(Route.Network) },
        )

        Route.Logs -> LogsPage(onBack = ::onBack)

        Route.Crashes -> CrashesPage(onBack = ::onBack)

        Route.Network -> NetworkPage(onBack = ::onBack)
    }
}
