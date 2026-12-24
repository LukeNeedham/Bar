package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.AudioFocus
import com.lukeneedham.bar.voice.bike.BikeModeController
import com.lukeneedham.bar.voice.bike.BikeModeForeground
import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.ClockLauncher
import com.lukeneedham.bar.voice.bike.CommandExecutor
import com.lukeneedham.bar.voice.bike.CurrentTime
import kotlinx.datetime.LocalDateTime
import com.lukeneedham.bar.voice.bike.ConfirmationParser
import com.lukeneedham.bar.voice.bike.ContactResolver
import com.lukeneedham.bar.voice.bike.HeadsetMonitor
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.MessageRecorder
import com.lukeneedham.bar.voice.bike.MusicController
import com.lukeneedham.bar.voice.bike.PlayResult
import com.lukeneedham.bar.voice.bike.AppLauncher
import com.lukeneedham.bar.voice.bike.NavigationLauncher
import com.lukeneedham.bar.voice.bike.Phrase
import com.lukeneedham.bar.voice.bike.RecordedMessage
import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.bike.SignalSender
import com.lukeneedham.bar.voice.bike.SongChoiceFlow
import com.lukeneedham.bar.voice.bike.SongChoiceParser
import com.lukeneedham.bar.voice.songs.SongCandidate
import com.lukeneedham.bar.voice.songs.SongRanker
import com.lukeneedham.bar.voice.songs.SongSearch
import com.lukeneedham.bar.voice.bike.Speaker
import com.lukeneedham.bar.voice.bike.SpeechHints
import com.lukeneedham.bar.voice.bike.SpeechToText
import com.lukeneedham.bar.nicknames.NicknameRepository
import com.lukeneedham.bar.voice.bike.VoiceMessageFlow
import com.lukeneedham.bar.voice.bike.VoicePlayer
import com.lukeneedham.bar.voice.llm.LlmAnswer
import com.lukeneedham.bar.voice.llm.LlmClient
import com.lukeneedham.bar.voice.llm.LlmRoute
import com.lukeneedham.bar.voice.notes.Note
import com.lukeneedham.bar.voice.notes.NoteRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** A [BikeModeController] built on fakes that only record what they were asked. */
internal class BikeModeTestRig(scope: CoroutineScope, isHeadsetConnected: Boolean = true) {

    val speech = FakeSpeech()
    val speaker = FakeSpeaker()
    val time = object : CurrentTime {
        var value = LocalDateTime(2026, 11, 12, 13, 22)
        override fun now() = value
    }
    val focus = FakeFocus()
    val headset = FakeHeadset(isHeadsetConnected)
    val music = FakeMusic()
    val navigation = FakeNavigation()
    val apps = FakeAppLauncher()
    val clock = FakeClock()
    val settings = FakeSettings()
    val notes = FakeNotes()
    val recorder = FakeRecorder()
    val signal = FakeSignal()
    val llm = FakeLlm()

    val speechHints: SpeechHints
    val controller: BikeModeController
    val session: VoiceSession

    init {
        val player = FakePlayer()
        val hints = SpeechHints(settings, FakeNicknames(), scope)
        speechHints = hints
        val contacts = ContactResolver(settings)
        val songs = SongChoiceFlow(music, speaker, focus, SongRanker(), SongChoiceParser())
        val executor = CommandExecutor(music, navigation, apps, FakeForeground(), llm, speaker, focus, contacts, time, notes, clock, songs)
        val messages = VoiceMessageFlow(recorder, speaker, player, signal)
        session = VoiceSession(speech, speaker, focus, recorder, contacts, messages, ConfirmationParser(), IntentParser(), hints, executor, scope)
        controller = BikeModeController(
            speech = speech,
            recorder = recorder,
            speaker = speaker,
            player = player,
            signal = signal,
            focus = focus,
            music = music,
            headset = headset,
            intentParser = IntentParser(),
            hints = hints,
            confirmationParser = ConfirmationParser(),
            executor = executor,
            contacts = contacts,
            messages = messages,
            songs = songs,
            scope = scope,
        )
    }

    class FakeNicknames(initial: Map<String, String> = emptyMap()) : NicknameRepository {
        override val nicknames = MutableStateFlow(initial)
        override suspend fun set(packageName: String, text: String) {
            nicknames.value = nicknames.value + (packageName to text)
        }
    }

    class FakeSpeech : SpeechToText {
        var result = CompletableDeferred<String?>()
        var stopRequested = false

        /** The hints of every listening that was started, in order. */
        val startedWith = mutableListOf<List<String>>()
        override fun start(hints: List<String>) {
            startedWith += hints
            result = CompletableDeferred()
        }

        override suspend fun awaitResult(): String? = result.await()
        override fun stopListening() {
            stopRequested = true
        }

        override fun cancel() {
            result.complete(null)
        }
    }

    class FakeSpeaker : Speaker {
        val said = mutableListOf<Phrase>()
        val texts = mutableListOf<String>()
        val args = mutableListOf<List<Any>>()

        /** While set, what is said does not end until it is completed: the phone is still speaking. */
        var speaking: CompletableDeferred<Unit>? = null
        var stopCount = 0

        override suspend fun say(phrase: Phrase, vararg args: Any) {
            said += phrase
            this.args += args.toList()
            speaking?.await()
        }

        override suspend fun speakText(text: String) {
            texts += text
            speaking?.await()
        }

        override fun stop() {
            stopCount++
        }
    }

    class FakeFocus : AudioFocus {
        var isHeld = false
        override fun requestTransient() {
            isHeld = true
        }

        override fun abandon() {
            isHeld = false
        }
    }

    class FakeHeadset(private val connected: Boolean) : HeadsetMonitor {
        var onUnplugged: (() -> Unit)? = null
        override fun isConnected() = connected
        override fun start(onUnplugged: () -> Unit) {
            this.onUnplugged = onUnplugged
        }

        override fun stop() {
            onUnplugged = null
        }
    }

    class FakeMusic : MusicController {
        val calls = mutableListOf<String>()
        override fun pause() {
            calls += "pause"
        }

        override fun resume() {
            calls += "resume"
        }

        override fun skipToNext() {
            calls += "next"
        }

        override suspend fun skipToPrevious() {
            calls += "previous"
        }

        override fun restartTrack() {
            calls += "restart"
        }

        override fun volumeUp(steps: Int) {
            calls += "volume up $steps"
        }

        override fun volumeDown(steps: Int) {
            calls += "volume down $steps"
        }

        override fun togglePlayPause() {
            calls += "toggle"
        }

        /** What a search answers with, whatever was asked. */
        var candidates = listOf(SongCandidate("spotify:artist:1", "Daft Punk", "", isArtist = true))

        /** When set, the search answers with this instead of [candidates]. */
        var searchAnswer: SongSearch? = null

        override suspend fun searchSongs(query: String): SongSearch {
            calls += "search $query"
            return searchAnswer ?: SongSearch.Found(candidates)
        }

        override suspend fun play(candidate: SongCandidate): PlayResult {
            calls += "play ${candidate.title}"
            return PlayResult.Playing
        }
    }

    class FakeAppLauncher : AppLauncher {
        val opened = mutableListOf<String>()
        override fun open(name: String): String? {
            opened += name
            return name.takeIf { it == "spotify" }
        }
    }

    class FakeClock : ClockLauncher {
        val calls = mutableListOf<String>()
        var works = true
        var next: LocalDateTime? = null
        override fun setTimer(seconds: Int): Boolean { calls += "timer $seconds"; return works }
        override fun setAlarm(hour: Int, minute: Int): Boolean { calls += "alarm $hour:$minute"; return works }
        override fun showAlarms(): Boolean { calls += "show alarms"; return works }
        override fun nextAlarm(): LocalDateTime? = next
        override fun cancelTimer(): Boolean { calls += "cancel timer"; return works }
        override fun cancelAlarm(): Boolean { calls += "cancel alarm"; return works }
    }

    class FakeNavigation : NavigationLauncher {
        val destinations = mutableListOf<String>()
        override fun navigate(destination: String): Boolean {
            destinations += destination
            return true
        }
    }

    class FakeSettings(var value: BikeSettings = BikeSettings()) : SettingsRepository {
        override suspend fun load() = value
        override suspend fun save(settings: BikeSettings) {
            value = settings
        }
    }

    class FakeNotes : NoteRepository {
        val added = mutableListOf<String>()
        private val all = MutableStateFlow<List<Note>>(emptyList())
        override val notes: Flow<List<Note>> = all
        override suspend fun add(text: String) {
            added += text
            all.value = listOf(Note(added.size.toLong(), text, 0L)) + all.value
        }

        override suspend fun delete(id: Long) {
            all.value = all.value.filterNot { it.id == id }
        }
    }

    class FakeRecorder : MessageRecorder {
        var isRecording = false
        var next: RecordedMessage? = null
        val discarded = mutableListOf<RecordedMessage>()

        override fun start(): Boolean {
            isRecording = true
            return true
        }

        override fun stop(): RecordedMessage? {
            isRecording = false
            return next
        }

        override fun cancel() {
            isRecording = false
        }

        override fun discard(message: RecordedMessage) {
            discarded += message
        }
    }

    private class FakePlayer : VoicePlayer {
        override suspend fun play(filePath: String) = Unit
        override fun stop() = Unit
    }

    class FakeSignal : SignalSender {
        val sent = mutableListOf<Pair<String, String>>()

        override suspend fun send(contact: String, filePath: String): Boolean {
            sent += contact to filePath
            return true
        }

        override fun cancel() = Unit
    }

    private class FakeForeground : BikeModeForeground {
        override fun bringToFront() = Unit
    }

    class FakeLlm : LlmClient {
        val asked = mutableListOf<String>()

        /** The requests that fitted no command and were routed. */
        val routed = mutableListOf<String>()
        var newConversations = 0

        override fun newConversation() {
            newConversations++
        }
        var route: LlmRoute = LlmRoute.Reply("It is sunny.")

        override suspend fun route(transcript: String): LlmRoute {
            routed += transcript
            return route
        }

        override suspend fun ask(transcript: String): LlmAnswer {
            asked += transcript
            return LlmAnswer.Reply("It is sunny.")
        }
    }
}
