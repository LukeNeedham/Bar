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
import com.lukeneedham.bar.contacts.ContactKey
import com.lukeneedham.bar.contacts.ContactRepository
import com.lukeneedham.bar.contacts.SavedContact
import com.lukeneedham.bar.voice.bike.ChatApp
import com.lukeneedham.bar.voice.bike.ChatLauncher
import com.lukeneedham.bar.voice.bike.ChatLink
import com.lukeneedham.bar.voice.bike.NavigationLauncher
import com.lukeneedham.bar.voice.bike.Phrase
import com.lukeneedham.bar.voice.bike.RecordedMessage
import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.bike.SignalSender
import com.lukeneedham.bar.voice.bike.SongChoiceFlow
import com.lukeneedham.bar.voice.bike.SongChoiceParser
import com.lukeneedham.bar.voice.songs.MusicKind
import com.lukeneedham.bar.voice.songs.SongCandidate
import com.lukeneedham.bar.voice.songs.SongRanker
import com.lukeneedham.bar.voice.songs.SongSearch
import com.lukeneedham.bar.voice.bike.Speaker
import com.lukeneedham.bar.voice.bike.SpeechHints
import com.lukeneedham.bar.voice.bike.SpeechToText
import com.lukeneedham.bar.nicknames.NicknameRepository
import com.lukeneedham.bar.voice.bike.VoiceMessageFlow
import com.lukeneedham.bar.voice.bike.VoicePlayer
import com.lukeneedham.bar.voice.llm.LlmClient
import com.lukeneedham.bar.voice.llm.LlmRoute
import com.lukeneedham.bar.voice.notes.Note
import com.lukeneedham.bar.voice.notes.NoteRepository
import com.lukeneedham.bar.voice.wishlist.WishlistAnswerParser
import com.lukeneedham.bar.voice.wishlist.WishlistApp
import com.lukeneedham.bar.voice.wishlist.WishlistAppMatcher
import com.lukeneedham.bar.voice.wishlist.WishlistApps
import com.lukeneedham.bar.voice.wishlist.WishlistFlow
import com.lukeneedham.bar.voice.wishlist.WishlistGateway
import com.lukeneedham.bar.voice.wishlist.WishlistItemWriter
import com.lukeneedham.bar.voice.wishlist.WishlistLauncher
import com.lukeneedham.common.wishlist.WishlistRequest
import com.lukeneedham.common.wishlist.WishlistRequestStatus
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
    val chats = FakeChatLauncher()
    val savedContacts = FakeContactRepository()
    val clock = FakeClock()
    val settings = FakeSettings()
    val notes = FakeNotes()
    val recorder = FakeRecorder()
    val signal = FakeSignal()
    val llm = FakeLlm()
    val wishlistApps = FakeWishlistApps()
    val gateway = FakeWishlistGateway()
    val wishlistLauncher = FakeWishlistLauncher()
    val taste = com.lukeneedham.bar.voice.taste.FakeTasteSource()

    val speechHints: SpeechHints
    val controller: BikeModeController
    val session: VoiceSession
    val wishlist: WishlistFlow
    val executor: CommandExecutor

    init {
        val player = FakePlayer()
        val hints = SpeechHints(settings, FakeNicknames(), scope)
        speechHints = hints
        val contacts = ContactResolver(settings, savedContacts)
        val songs = SongChoiceFlow(music, speaker, focus, SongRanker(), SongChoiceParser(), picker = com.lukeneedham.bar.voice.songs.RandomSongPicker(taste, kotlin.random.Random(1)))
        executor = CommandExecutor(music, navigation, apps, FakeForeground(), llm, speaker, focus, contacts, time, notes, clock, songs, chats)
        val messages = VoiceMessageFlow(recorder, speaker, player, signal)
        wishlist = WishlistFlow(
            wishlistApps, WishlistAppMatcher(), WishlistItemWriter(llm), gateway, wishlistLauncher, WishlistAnswerParser(), speaker,
            pollMillis = 10, maxPolls = 3,
        )
        session = VoiceSession(speech, speaker, focus, recorder, contacts, messages, ConfirmationParser(), IntentParser(), hints, executor, wishlist, scope)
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
            wishlist = wishlist,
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

        override suspend fun searchSongs(query: String, kind: MusicKind): SongSearch {
            calls += if (kind == MusicKind.Any) "search $query" else "search ${kind.name.lowercase()} $query"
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

    class FakeContactRepository : ContactRepository {
        private val all = MutableStateFlow<List<SavedContact>>(emptyList())
        override val contacts: Flow<List<SavedContact>> = all
        override suspend fun save(contact: SavedContact) {
            all.value = if (all.value.any { it.key == contact.key }) all.value.map { if (it.key == contact.key) contact else it } else all.value + contact
        }

        override suspend fun setApp(key: ContactKey, app: ChatApp) {
            all.value = all.value.map { if (it.key == key) it.copy(app = app) else it }
        }

        override suspend fun remove(key: ContactKey) {
            all.value = all.value.filterNot { it.key == key }
        }
    }

    class FakeChatLauncher : ChatLauncher {
        val opened = mutableListOf<ChatLink>()
        val called = mutableListOf<ChatLink>()
        var works = true
        var callWorks = true
        override fun open(link: ChatLink): Boolean {
            opened += link
            return works
        }

        override fun call(link: ChatLink): Boolean {
            called += link
            return callWorks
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
        /** The requests that fitted no command and were routed. */
        val routed = mutableListOf<String>()
        var newConversations = 0

        override fun newConversation() {
            newConversations++
        }
        var route: LlmRoute = LlmRoute.Reply("It is sunny.")

        /** What a plain question ([complete]) answers with, and what it was asked. */
        var completion: String? = null
        val completed = mutableListOf<String>()

        override suspend fun complete(system: String, text: String): String? {
            completed += text
            return completion
        }

        override suspend fun route(transcript: String): LlmRoute {
            routed += transcript
            return route
        }
    }

    class FakeWishlistApps(
        var apps: List<WishlistApp>? = listOf(
            WishlistApp("LyricTutor", "LukeNeedham/LyricTutor"),
            WishlistApp("FlagTutor", "LukeNeedham/FlagTutor"),
            WishlistApp("LT Companion", "LukeNeedham/LT-Companion"),
            WishlistApp("Bar", "LukeNeedham/Bar"),
        ),
    ) : WishlistApps {
        override suspend fun list(): List<WishlistApp>? = apps
    }

    class FakeWishlistGateway : WishlistGateway {
        override var available = true

        /** What the requests become: [WishlistRequestStatus.Pending] stays pending for ever. */
        var outcome = WishlistRequestStatus.Added
        var fileName: String? = "show-the-back-button-in-pink.md"
        var error: String? = null

        /** The number of asks for the status that answer pending before [outcome] is reached. */
        var pendingAsks = 0
        var retries = 0
        var submitFails = false
        val submitted = mutableListOf<WishlistRequest>()
        private var asks = 0

        override suspend fun submit(repo: String, title: String, text: String): WishlistRequest {
            if (submitFails) throw IllegalStateException("The outbox is full")
            val request = WishlistRequest("id-${submitted.size}", repo, title, text, WishlistRequestStatus.Pending)
            submitted += request
            return request
        }

        override suspend fun status(id: String): WishlistRequest? {
            val request = submitted.firstOrNull { it.id == id } ?: return null
            if (asks++ < pendingAsks) return request.copy(error = "Waiting to reach AppHub")
            return when (outcome) {
                WishlistRequestStatus.Added -> request.copy(status = outcome, fileName = fileName)
                WishlistRequestStatus.Failed -> request.copy(status = outcome, error = error)
                WishlistRequestStatus.Pending -> request.copy(error = "Waiting to reach AppHub")
            }
        }

        override suspend fun retryQueued() {
            retries++
        }
    }

    class FakeWishlistLauncher : WishlistLauncher {
        var opens = true
        val started = mutableListOf<Pair<String, String>>()

        override fun start(url: String, prompt: String): Boolean {
            started += url to prompt
            return opens
        }
    }
}
