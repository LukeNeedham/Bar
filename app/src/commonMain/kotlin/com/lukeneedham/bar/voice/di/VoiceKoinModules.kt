package com.lukeneedham.bar.voice.di

import com.lukeneedham.bar.voice.VoiceSession
import com.lukeneedham.bar.voice.bike.BikeModeController
import com.lukeneedham.bar.voice.bike.CommandExecutor
import com.lukeneedham.bar.voice.bike.ConfirmationParser
import com.lukeneedham.bar.voice.bike.ContactResolver
import com.lukeneedham.bar.voice.bike.CurrentTime
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.SystemCurrentTime
import com.lukeneedham.bar.voice.bike.VoiceMessageFlow
import com.lukeneedham.bar.voice.llm.KtorLlmClient
import com.lukeneedham.bar.voice.llm.LlmClient
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

/** The platform independent bindings of the voice commands. The platform ones are in `AndroidVoiceModule`. */
object VoiceKoinModules {

    private val voice = module {
        single { IntentParser() }
        singleOf(::ConfirmationParser)
        singleOf(::ContactResolver)
        single<CurrentTime> { SystemCurrentTime() }
        singleOf(::CommandExecutor)
        singleOf(::VoiceMessageFlow)
        singleOf(::BikeModeController)
        singleOf(::VoiceSession)
        single<LlmClient> { KtorLlmClient(get(), get()) }
    }

    val modules: List<Module> = listOf(voice)
}
