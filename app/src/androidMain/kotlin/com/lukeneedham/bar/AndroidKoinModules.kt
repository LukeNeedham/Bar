package com.lukeneedham.bar

import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/** The bindings of what only Android provides. `App` starts Koin with them after the shared ones. */
object AndroidKoinModules {

    private val platform = module {
        single<SetupStatus> { AndroidSetupStatus(androidContext()) }
        single<SystemSettings> { AndroidSystemSettings(androidContext()) }
    }

    val modules: List<Module> = listOf(platform)
}
