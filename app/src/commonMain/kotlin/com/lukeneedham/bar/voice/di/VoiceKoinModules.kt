package com.lukeneedham.bar.voice.di

import com.lukeneedham.bar.di.KoinQualifier
import com.lukeneedham.bar.voice.VoiceSession
import com.lukeneedham.bar.voice.dictation.DictationSession
import com.lukeneedham.bar.voice.bike.BikeModeController
import com.lukeneedham.bar.voice.bike.CaptionBoard
import com.lukeneedham.bar.voice.bike.CaptionSpeaker
import com.lukeneedham.bar.voice.bike.CapturingSpeaker
import com.lukeneedham.bar.voice.bike.CommandExecutor
import com.lukeneedham.bar.voice.bike.CommandRunner
import com.lukeneedham.bar.voice.bike.ManualCommandRunner
import com.lukeneedham.bar.voice.bike.ConfirmationParser
import com.lukeneedham.bar.voice.bike.ContactResolver
import com.lukeneedham.bar.voice.bike.CurrentTime
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.PhraseBuilder
import com.lukeneedham.bar.voice.bike.SpeechHints
import com.lukeneedham.bar.voice.bike.SongChoiceFlow
import com.lukeneedham.bar.voice.bike.SongChoiceParser
import com.lukeneedham.bar.voice.songs.QueryRespacer
import com.lukeneedham.bar.voice.songs.RandomSongPicker
import com.lukeneedham.bar.voice.songs.SongRanker
import com.lukeneedham.bar.voice.songs.SongRankingExplainer
import com.lukeneedham.bar.voice.songs.TitleNormalizer
import com.lukeneedham.bar.voice.taste.TasteAge
import com.lukeneedham.bar.voice.taste.TasteHintChooser
import com.lukeneedham.bar.voice.taste.TasteRepository
import com.lukeneedham.bar.voice.taste.TasteSource
import com.lukeneedham.bar.voice.taste.TastedSongSearch
import com.lukeneedham.bar.voice.bike.Speaker
import com.lukeneedham.bar.voice.bike.SystemCurrentTime
import com.lukeneedham.bar.voice.bike.VoiceMessageFlow
import com.lukeneedham.bar.voice.chat.ConversationRecorder
import com.lukeneedham.bar.voice.llm.Conversation
import com.lukeneedham.bar.voice.dictation.DictationCleaner
import com.lukeneedham.bar.voice.dictation.DictationStyler
import com.lukeneedham.bar.voice.dictation.LlmDictationStyler
import com.lukeneedham.bar.voice.llm.KtorLlmClient
import com.lukeneedham.bar.voice.llm.LlmClient
import com.lukeneedham.bar.voice.bike.CommandSheetBuilder
import com.lukeneedham.bar.voice.models.ui.AccountViewModel
import com.lukeneedham.bar.voice.models.ui.ModelViewModel
import com.lukeneedham.bar.voice.models.ui.ModelsViewModel
import com.lukeneedham.bar.voice.ui.BikeModeViewModel
import com.lukeneedham.bar.voice.ui.CommandsViewModel
import com.lukeneedham.bar.voice.ui.ConversationViewModel
import com.lukeneedham.bar.voice.ui.ConversationsViewModel
import com.lukeneedham.bar.voice.ui.MusicTasteViewModel
import com.lukeneedham.bar.voice.ui.NotesViewModel
import com.lukeneedham.bar.voice.ui.VoiceTestViewModel
import com.lukeneedham.bar.voice.bike.VoiceCommandParameters
import com.lukeneedham.bar.voice.ui.SpotifySettingsViewModel
import com.lukeneedham.bar.voice.ui.VoiceSettingsViewModel
import com.lukeneedham.bar.voice.wishlist.AppHubWishlistGateway
import com.lukeneedham.bar.voice.wishlist.KtorWishlistApps
import com.lukeneedham.bar.voice.wishlist.WishlistAnswerParser
import com.lukeneedham.bar.voice.wishlist.WishlistAppMatcher
import com.lukeneedham.bar.voice.wishlist.WishlistApps
import com.lukeneedham.bar.voice.wishlist.WishlistFlow
import com.lukeneedham.bar.voice.wishlist.WishlistGateway
import com.lukeneedham.bar.voice.wishlist.WishlistItemWriter
import com.lukeneedham.bar.voice.tts.ActiveVoice
import com.lukeneedham.bar.voice.tts.CachingSpeechSynthesizer
import com.lukeneedham.bar.voice.tts.ModelsActiveVoice
import com.lukeneedham.bar.voice.tts.RoutingSpeechSynthesizer
import com.lukeneedham.bar.voice.tts.SpeechSynthesizer
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** The platform independent bindings of the voice commands. The platform ones are in `AndroidVoiceModule`. */
object VoiceKoinModules {

    private val voice = module {
        single { IntentParser() }
        single { SpeechHints(get(), get(), get(), wishlistApps = get(), taste = get(), contacts = get()) }
        single { TasteAge() }
        singleOf(::TasteHintChooser)
        single<TasteSource> { TasteRepository(get(), get(), get()) }
        singleOf(::QueryRespacer)
        singleOf(::TastedSongSearch)
        singleOf(::ConfirmationParser)
        singleOf(::ContactResolver)
        single<CurrentTime> { SystemCurrentTime() }
        singleOf(::CommandExecutor)
        singleOf(::VoiceMessageFlow)
        singleOf(::TitleNormalizer)
        singleOf(::SongRanker)
        single { RandomSongPicker(get()) }
        singleOf(::SongRankingExplainer)
        singleOf(::SongChoiceParser)
        single { SongChoiceFlow(get(), get(), get(), get(), get(), picker = get()) }
        single<WishlistApps> { KtorWishlistApps(get()) }
        single<WishlistGateway> { AppHubWishlistGateway() }
        singleOf(::WishlistAppMatcher)
        singleOf(::WishlistItemWriter)
        singleOf(::WishlistAnswerParser)
        single { WishlistFlow(get(), get(), get(), get(), get(), get(), get()) }
        single(named(KoinQualifier.commandWishlist)) {
            WishlistFlow(get(), get(), get(), get(), get(), get(), get(named(KoinQualifier.captionSpeaker)))
        }
        singleOf(::BikeModeController)
        single { CaptionBoard(get()) }
        single<Speaker>(named(KoinQualifier.captionSpeaker)) { CaptionSpeaker(get()) }
        single { CapturingSpeaker() }
        single(named(KoinQualifier.capturingExecutor)) {
            CommandExecutor(
                get(), get(), get(), get(), get(), get<CapturingSpeaker>(), get(), get(), get(), get(), get(),
                SongChoiceFlow(get(), get<CapturingSpeaker>(), get(), get(), get(), asks = false, picker = get()),
                get(),
            )
        }
        single(named(KoinQualifier.capturingWishlist)) {
            WishlistFlow(get(), get(), get(), get(), get(), get(), get<CapturingSpeaker>())
        }
        single<CommandRunner> {
            ManualCommandRunner(get(named(KoinQualifier.capturingExecutor)), get(), get(), get(), get(), get(named(KoinQualifier.capturingWishlist)))
        }
        single(named(KoinQualifier.commandExecutor)) {
            CommandExecutor(
                get(), get(), get(), get(), get(), get(named(KoinQualifier.captionSpeaker)), get(), get(), get(), get(), get(),
                SongChoiceFlow(get(), get(named(KoinQualifier.captionSpeaker)), get(), get(), get(), asks = false, picker = get()),
                get(),
            )
        }
        single(named(KoinQualifier.commandMessages)) { VoiceMessageFlow(get(), get(named(KoinQualifier.captionSpeaker)), get(), get()) }
        single {
            VoiceSession(
                get(named(KoinQualifier.commandSpeech)),
                get(named(KoinQualifier.captionSpeaker)),
                get(),
                get(),
                get(),
                get(named(KoinQualifier.commandMessages)),
                get(),
                get(),
                get(),
                get(named(KoinQualifier.commandExecutor)),
                get(named(KoinQualifier.commandWishlist)),
                get(),
            )
        }
        single<DictationStyler> { LlmDictationStyler(get()) }
        singleOf(::DictationCleaner)
        single { DictationSession(get(named(KoinQualifier.dictationSpeech)), get(), get(), get(), get()) }
        single { Conversation() }
        single { ConversationRecorder(get(), get()) }
        single<ActiveVoice> { ModelsActiveVoice(get()) }
        single<SpeechSynthesizer>(named(KoinQualifier.uncachedSynthesizer)) { RoutingSpeechSynthesizer.create(get()) }
        single<SpeechSynthesizer> { CachingSpeechSynthesizer(get(named(KoinQualifier.uncachedSynthesizer)), get()) }
        single<LlmClient> { KtorLlmClient(get(), get(), get(), get(), get()) }
    }

    private val pages = module {
        viewModelOf(::VoiceSettingsViewModel)
        viewModelOf(::SpotifySettingsViewModel)
        viewModelOf(::MusicTasteViewModel)
        viewModelOf(::ModelsViewModel)
        viewModel { params -> AccountViewModel(params.getOrNull(), get()) }
        viewModel { params -> ModelViewModel(params.get<String>(), get(), get(named(KoinQualifier.uncachedSynthesizer)), get()) }
        viewModelOf(::BikeModeViewModel)
        viewModelOf(::CommandsViewModel)
        single { PhraseBuilder() }
        viewModelOf(::VoiceTestViewModel)
        singleOf(::VoiceCommandParameters)
        singleOf(::CommandSheetBuilder)
        viewModelOf(::NotesViewModel)
        viewModelOf(::ConversationsViewModel)
        viewModelOf(::ConversationViewModel)
    }

    val modules: List<Module> = listOf(voice, pages)
}
