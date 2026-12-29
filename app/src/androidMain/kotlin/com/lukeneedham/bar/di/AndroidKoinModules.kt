package com.lukeneedham.bar.di

import com.lukeneedham.bar.AndroidSetupStatus
import com.lukeneedham.bar.AndroidSystemSettings
import com.lukeneedham.bar.SetupStatus
import com.lukeneedham.bar.SystemSettings
import com.lukeneedham.bar.contacts.AndroidContactDevice
import com.lukeneedham.bar.contacts.ContactDevice
import com.lukeneedham.bar.contacts.ContactRepository
import com.lukeneedham.bar.contacts.DataStoreContactRepository
import com.lukeneedham.bar.apps.DataStoreHiddenAppsRepository
import com.lukeneedham.bar.apps.HiddenAppsRepository
import com.lukeneedham.bar.nicknames.AndroidInstalledApps
import com.lukeneedham.bar.nicknames.DataStoreNicknameRepository
import com.lukeneedham.bar.nicknames.InstalledAppsGateway
import com.lukeneedham.bar.nicknames.NicknameRepository
import com.lukeneedham.bar.voice.di.AndroidVoiceModule
import com.lukeneedham.bar.voice.di.NetworkModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/** The bindings of what only Android provides. */
internal object AndroidKoinModules {

    private val platform = module {
        single<SetupStatus> { AndroidSetupStatus(androidContext()) }
        single<SystemSettings> { AndroidSystemSettings(androidContext()) }
        single<NicknameRepository> { DataStoreNicknameRepository(androidContext()) }
        single<ContactRepository> { DataStoreContactRepository(androidContext()) }
        single<ContactDevice> { AndroidContactDevice(androidContext()) }
        single<HiddenAppsRepository> { DataStoreHiddenAppsRepository(androidContext()) }
        single<InstalledAppsGateway> { AndroidInstalledApps(androidContext()) }
    }

    val modules: List<Module> = listOf(platform, AndroidVoiceModule.bindings, NetworkModule.bindings)
}

actual fun platformModules(): List<Module> = AndroidKoinModules.modules
