package com.lukeneedham.bar

import android.app.Application
import com.lukeneedham.bar.di.KoinModules
import com.lukeneedham.bar.voice.wishlist.WishlistGateway
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App : Application() {
    private val appScope: CoroutineScope by inject()
    private val wishlist: WishlistGateway by inject()

    override fun onCreate() {
        super.onCreate()
        // First, so that the logger and the crash handler are there for everything after it
        initDebugKit(BuildConfig.DEBUG)
        startKoin {
            androidContext(this@App)
            modules(KoinModules.modules)
        }
        // A wishlist item that was kept on the phone because AppHub could not take it then is handed over now
        appScope.launch { wishlist.retryQueued() }
    }
}
