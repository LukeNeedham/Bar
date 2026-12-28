package com.lukeneedham.bar.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import com.lukeneedham.common.ui.navBackTransition
import com.lukeneedham.common.ui.navForwardTransition
import com.lukeneedham.common.ui.navPredictiveBackTransition

/**
 * Saving the back stack needs every route registered: iOS and the web have no reflection to find them. A new [Route] member is
 * added here too (docs/app-shell.md in LukeNeedham/ci-workflows).
 */
private val backStackConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Route.Settings::class, Route.Settings.serializer())
            subclass(Route.VoiceSettings::class, Route.VoiceSettings.serializer())
            subclass(Route.BikeMode::class, Route.BikeMode.serializer())
            subclass(Route.SpotifySettings::class, Route.SpotifySettings.serializer())
            subclass(Route.MusicTaste::class, Route.MusicTaste.serializer())
            subclass(Route.Apps::class, Route.Apps.serializer())
            subclass(Route.AppSettings::class, Route.AppSettings.serializer())
            subclass(Route.Contacts::class, Route.Contacts.serializer())
            subclass(Route.Models::class, Route.Models.serializer())
            subclass(Route.Account::class, Route.Account.serializer())
            subclass(Route.Model::class, Route.Model.serializer())
            subclass(Route.Commands::class, Route.Commands.serializer())
            subclass(Route.VoiceTest::class, Route.VoiceTest.serializer())
            subclass(Route.Notes::class, Route.Notes.serializer())
            subclass(Route.Conversations::class, Route.Conversations.serializer())
            subclass(Route.Conversation::class, Route.Conversation.serializer())
            subclass(Route.Debug::class, Route.Debug.serializer())
            subclass(Route.Logs::class, Route.Logs.serializer())
            subclass(Route.Crashes::class, Route.Crashes.serializer())
            subclass(Route.Network::class, Route.Network.serializer())
        }
    }
}

/** Owns the back stack and the [NavDisplay]. Called only by [Root]. */
@Composable
fun AppNavigation(appSettingsRequest: String?, onAppSettingsRequestHandled: () -> Unit) {
    val backStack = rememberNavBackStack(backStackConfig, Route.Settings)
    LaunchedEffect(appSettingsRequest) {
        if (appSettingsRequest != null) {
            backStack.add(Route.AppSettings(appSettingsRequest))
            onAppSettingsRequestHandled()
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = navForwardTransition(),
        popTransitionSpec = navBackTransition(),
        predictivePopTransitionSpec = navPredictiveBackTransition(),
        entryProvider = { key -> routeEntryProvider(backStack, key) },
    )
}

private fun routeEntryProvider(backStack: NavBackStack<NavKey>, key: NavKey): NavEntry<NavKey> {
    val route = key as Route
    return NavEntry(route) {
        Router(backStack, route)
    }
}
