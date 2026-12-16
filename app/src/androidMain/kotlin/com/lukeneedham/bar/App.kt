package com.lukeneedham.bar

import android.app.Application
import com.lukeneedham.bar.di.KoinModules
import com.lukeneedham.bar.nav.AccessibilityRestorer
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // First, so that the logger and the crash handler are there for everything after it
        initDebugKit(BuildConfig.DEBUG)
        startKoin {
            androidContext(this@App)
            modules(KoinModules.modules)
        }
        // Also at every start, in case the update's own broadcast came before the system finished switching the services off
        AccessibilityRestorer.restore(this)
    }
}
