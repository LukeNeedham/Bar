package com.lukeneedham.bar.di

import com.lukeneedham.bar.contacts.ui.ContactsViewModel
import com.lukeneedham.bar.apps.AppSettingsViewModel
import com.lukeneedham.bar.apps.AppsViewModel
import com.lukeneedham.bar.ui.SettingsViewModel
import com.lukeneedham.bar.voice.di.VoiceKoinModules
import com.lukeneedham.common.DebugKit
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** All of the app's Koin modules: `App` starts Koin with [modules]. A feature with many bindings gets an object of its own that this one lists. */
object KoinModules {

    private val app = module {
        viewModel { SettingsViewModel(isDebugEnabled = DebugKit.enabled, setupStatus = get(), systemSettings = get()) }
        viewModelOf(::AppsViewModel)
        viewModel { (packageName: String) -> AppSettingsViewModel(packageName, get(), get(), get()) }
        viewModelOf(::ContactsViewModel)
    }

    val modules: List<Module> = listOf(app) + VoiceKoinModules.modules + platformModules()
}
