package com.lukeneedham.bar.voice.di

import com.lukeneedham.bar.voice.network.HttpClientFactory
import org.koin.dsl.module

object NetworkModule {
    val bindings = module {
        single { HttpClientFactory.create() }
    }
}
