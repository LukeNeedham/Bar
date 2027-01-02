package com.lukeneedham.bar.voice.di

import com.lukeneedham.bar.di.KoinQualifier
import com.lukeneedham.bar.voice.bike.AppLauncher
import com.lukeneedham.bar.voice.bike.ChatLauncher
import com.lukeneedham.bar.voice.bike.AudioFocus
import com.lukeneedham.bar.voice.bike.BikeModeForeground
import com.lukeneedham.bar.voice.bike.ClockLauncher
import com.lukeneedham.bar.voice.bike.HeadsetMonitor
import com.lukeneedham.bar.voice.bike.MessageRecorder
import com.lukeneedham.bar.voice.bike.MusicController
import com.lukeneedham.bar.voice.bike.NavigationLauncher
import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.bike.SignalSender
import com.lukeneedham.bar.voice.bike.Speaker
import com.lukeneedham.bar.voice.bike.SpeechToText
import com.lukeneedham.bar.voice.bike.VoicePlayer
import com.lukeneedham.bar.voice.dictation.FieldInserter
import com.lukeneedham.bar.voice.notes.ClipboardGateway
import com.lukeneedham.bar.voice.notes.NoteRepository
import com.lukeneedham.bar.voice.permission.PermissionsGateway
import com.lukeneedham.bar.voice.platform.AccessibilityFieldInserter
import com.lukeneedham.bar.voice.platform.AndroidAppLauncher
import com.lukeneedham.bar.voice.platform.AndroidChatLauncher
import com.lukeneedham.bar.voice.platform.AndroidWishlistLauncher
import com.lukeneedham.bar.voice.wishlist.WishlistLauncher
import com.lukeneedham.bar.voice.platform.AndroidAudioFocus
import com.lukeneedham.bar.voice.platform.AndroidClipPlayer
import com.lukeneedham.bar.voice.tts.AudioCache
import com.lukeneedham.bar.voice.tts.AudioClipPlayer
import com.lukeneedham.bar.voice.platform.AudioCacheFactory
import com.lukeneedham.bar.voice.tts.CloudSpeaker
import com.lukeneedham.bar.voice.platform.AndroidAudioRecorder
import com.lukeneedham.bar.voice.platform.AndroidNetworkStatus
import com.lukeneedham.bar.voice.platform.AndroidBikeModeForeground
import com.lukeneedham.bar.voice.platform.AndroidClipboardGateway
import com.lukeneedham.bar.voice.platform.AndroidClockLauncher
import com.lukeneedham.bar.voice.platform.AndroidHeadsetMonitor
import com.lukeneedham.bar.voice.platform.AndroidMessageRecorder
import com.lukeneedham.bar.voice.platform.AndroidMusicController
import com.lukeneedham.bar.voice.platform.AndroidNavigationLauncher
import com.lukeneedham.bar.voice.platform.AndroidPermissionsGateway
import com.lukeneedham.bar.voice.platform.AndroidSignalSender
import com.lukeneedham.bar.voice.platform.AndroidSpeaker
import com.lukeneedham.bar.voice.platform.AndroidSpotifyAccount
import com.lukeneedham.bar.voice.platform.AndroidSpotifyRemote
import com.lukeneedham.bar.voice.spotify.SpotifyRemote
import com.lukeneedham.bar.voice.platform.AndroidSpeechToText
import com.lukeneedham.bar.voice.platform.AndroidVoicePlayer
import com.lukeneedham.bar.voice.platform.AppScopeFactory
import com.lukeneedham.bar.voice.platform.DataStoreNoteRepository
import com.lukeneedham.bar.voice.platform.DataStoreLegacySettingsSource
import com.lukeneedham.bar.voice.platform.DataStoreModelRepository
import com.lukeneedham.bar.voice.platform.DataStoreSettingsRepository
import com.lukeneedham.bar.voice.models.LegacySettingsSource
import com.lukeneedham.bar.voice.models.ModelRepository
import com.lukeneedham.bar.voice.platform.DataStoreSpotifyAuthStore
import com.lukeneedham.bar.voice.platform.DataStoreTasteStore
import com.lukeneedham.bar.voice.spotify.SpotifyTasteApi
import com.lukeneedham.bar.voice.taste.TasteApi
import com.lukeneedham.bar.voice.taste.TasteStore
import com.lukeneedham.bar.voice.platform.ListeningCue
import com.lukeneedham.bar.voice.platform.ListeningRecordingCue
import com.lukeneedham.bar.voice.platform.SignalHandoff
import com.lukeneedham.bar.voice.platform.WhatsAppCallHandoff
import com.lukeneedham.bar.voice.platform.SpotifyWebApiFactory
import com.lukeneedham.bar.voice.platform.TouchShieldOverlay
import com.lukeneedham.bar.voice.spotify.SpotifyAccount
import com.lukeneedham.bar.voice.spotify.SpotifyAuthStore
import com.lukeneedham.bar.voice.whisper.AudioRecorder
import com.lukeneedham.bar.voice.whisper.NetworkStatus
import com.lukeneedham.bar.voice.whisper.RecordingCue
import com.lukeneedham.bar.voice.whisper.SpeechUse
import com.lukeneedham.bar.voice.whisper.WhisperClient
import com.lukeneedham.bar.voice.whisper.WhisperJson
import com.lukeneedham.bar.voice.whisper.WhisperSpeechToText
import kotlinx.coroutines.CoroutineScope
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import com.lukeneedham.bar.voice.platform.DataStoreSpeechUsageRepository
import com.lukeneedham.bar.voice.usage.SpeechUsageRepository
import com.lukeneedham.bar.voice.whisper.ExplicitSpeechToText
import com.lukeneedham.bar.voice.whisper.ReportingSpeechToText
import com.lukeneedham.bar.voice.chat.ChatDatabaseFactory
import com.lukeneedham.bar.voice.chat.ConversationLog
import com.lukeneedham.bar.voice.chat.LogClock
import com.lukeneedham.bar.voice.chat.RoomConversationLog
import com.lukeneedham.bar.voice.chat.SystemLogClock
import org.koin.dsl.module

/** The Android side of the ports that the voice commands are written against. */
object AndroidVoiceModule {
    val bindings = module {
        single<CoroutineScope> { AppScopeFactory.create() }
        single<SettingsRepository> { DataStoreSettingsRepository(androidContext()) }
        single<LegacySettingsSource> { DataStoreLegacySettingsSource(androidContext()) }
        single<ModelRepository> { DataStoreModelRepository(androidContext(), get()) }
        single<NoteRepository> { DataStoreNoteRepository(androidContext()) }
        single { ChatDatabaseFactory.create(androidContext()) }
        single<ConversationLog> { RoomConversationLog(get()) }
        single<LogClock> { SystemLogClock() }
        single<ClipboardGateway> { AndroidClipboardGateway(androidContext()) }
        single { ListeningCue(androidContext()) }
        single<SpeechToText>(named(KoinQualifier.phoneSpeech)) { AndroidSpeechToText(androidContext(), get()) }
        single<SpeechToText>(named(KoinQualifier.phoneCommandSpeech)) { AndroidSpeechToText(androidContext(), get(), playsCue = false) }
        single<SpeechToText>(named(KoinQualifier.phoneDictationSpeech)) {
            AndroidSpeechToText(androidContext(), get(), playsCue = false, endsOnTimeout = false)
        }
        single<ReportingSpeechToText>(named(KoinQualifier.onDeviceTestSpeech)) {
            AndroidSpeechToText(androidContext(), get(), playsCue = false, onDeviceOnly = true)
        }
        single { ExplicitSpeechToText(get(), get<WhisperClient>(), get(), get(), get(named(KoinQualifier.onDeviceTestSpeech)), get()) }
        factory<AudioRecorder> { AndroidAudioRecorder() }
        single<NetworkStatus> { AndroidNetworkStatus(androidContext()) }
        single<SpeechUsageRepository> { DataStoreSpeechUsageRepository(androidContext()) }
        single { WhisperClient(get(), WhisperJson.json, get()) }
        single<RecordingCue> { ListeningRecordingCue(get()) }
        single<SpeechToText> {
            WhisperSpeechToText(SpeechUse.Command, get(), get(), get(), get(), get(), get(named(KoinQualifier.phoneSpeech)), get(), get<RecordingCue>())
        }
        single<SpeechToText>(named(KoinQualifier.commandSpeech)) {
            WhisperSpeechToText(SpeechUse.Command, get(), get(), get(), get(), get(), get(named(KoinQualifier.phoneCommandSpeech)), get())
        }
        single<SpeechToText>(named(KoinQualifier.dictationSpeech)) {
            WhisperSpeechToText(SpeechUse.Dictate, get(), get(), get(), get(), get(), get(named(KoinQualifier.phoneDictationSpeech)), get())
        }
        single { AccessibilityFieldInserter(get()) }
        single<FieldInserter> { get<AccessibilityFieldInserter>() }
        single<MessageRecorder> { AndroidMessageRecorder(androidContext()) }
        single<Speaker>(named(KoinQualifier.phoneSpeaker)) { AndroidSpeaker(androidContext(), get()) }
        single<AudioCache> { AudioCacheFactory.create(androidContext()) }
        single<AudioClipPlayer> { AndroidClipPlayer(androidContext(), get()) }
        single<Speaker> { CloudSpeaker(get(), get(), get(), get(), get(named(KoinQualifier.phoneSpeaker))) }
        single<AudioFocus> { AndroidAudioFocus(androidContext()) }
        single<HeadsetMonitor> { AndroidHeadsetMonitor(androidContext()) }
        single<VoicePlayer> { AndroidVoicePlayer() }
        single<BikeModeForeground> { AndroidBikeModeForeground(androidContext()) }
        single<SpotifyAuthStore> { DataStoreSpotifyAuthStore(androidContext()) }
        single<SpotifyRemote> { AndroidSpotifyRemote(androidContext(), get()) }
        single { SpotifyWebApiFactory.create(get(), get(), get()) }
        single { AndroidSpotifyAccount(androidContext(), get(), get()) }
        single<SpotifyAccount> { get<AndroidSpotifyAccount>() }
        single<TasteStore> { DataStoreTasteStore(androidContext()) }
        single<TasteApi> { SpotifyTasteApi(get(), get()) }
        single<MusicController> { AndroidMusicController(androidContext(), get(), get()) }
        single<AppLauncher> { AndroidAppLauncher(androidContext()) }
        single<WishlistLauncher> { AndroidWishlistLauncher(androidContext()) }
        single<ClockLauncher> { AndroidClockLauncher(androidContext()) }
        singleOf(::WhatsAppCallHandoff)
        single<ChatLauncher> { AndroidChatLauncher(androidContext(), get()) }
        single<NavigationLauncher> { AndroidNavigationLauncher(androidContext()) }
        single<PermissionsGateway> { AndroidPermissionsGateway(androidContext()) }
        singleOf(::SignalHandoff)
        single { TouchShieldOverlay(androidContext(), get()) }
        single<SignalSender> { AndroidSignalSender(androidContext(), get(), get(), get(), get()) }
    }
}
