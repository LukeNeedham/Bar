package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.voice.songs.MusicKind

/** What a transcript asks for. */
sealed interface VoiceCommand {
    data object PauseMusic : VoiceCommand
    data object ResumeMusic : VoiceCommand
    data object NextTrack : VoiceCommand
    data object PreviousTrack : VoiceCommand
    data object RestartTrack : VoiceCommand
    data class VolumeUp(val steps: Int) : VoiceCommand
    data class VolumeDown(val steps: Int) : VoiceCommand
    data object CurrentTime : VoiceCommand
    data object CurrentDate : VoiceCommand
    data object CurrentWeekday : VoiceCommand
    /** Plays what [query] names: only a [kind] of music when one was said ("play artist X"), a song or an artist otherwise. */
    data class PlaySong(val query: String, val kind: MusicKind = MusicKind.Any) : VoiceCommand
    /** "Play anything": a song of the user's own listening, at random. */
    data object PlayAnything : VoiceCommand
    data class Navigate(val destination: String) : VoiceCommand
    data class OpenApp(val appName: String) : VoiceCommand
    data class SendSignalVoice(val contact: String) : VoiceCommand

    /** Starts a voice call with [contact] (as said) in the messaging app that the alias or saved contact of that name sets. */
    data class CallContact(val contact: String) : VoiceCommand

    /** Opens the chat with [contact] (as said) in the messaging app that the alias of that name sets. */
    data class MessageContact(val contact: String) : VoiceCommand
    data class MakeNote(val text: String) : VoiceCommand

    /** A new wishlist item for the app that [app] names (as said); [text] is the item, when it was said apart from the name. */
    data class AddWishlistItem(val app: String, val text: String? = null) : VoiceCommand
    data class SetTimer(val seconds: Int) : VoiceCommand
    data class SetAlarm(val time: SpokenTime) : VoiceCommand
    data object CancelTimer : VoiceCommand
    data object CancelAlarm : VoiceCommand
    data object ListAlarms : VoiceCommand
    data object ShowAlarms : VoiceCommand
    /** A transcript that fits no command of the book: [CommandExecutor.resolve] asks the language model, which calls a tool (a command of this list) or answers. */
    data class Unmatched(val transcript: String) : VoiceCommand

    /** Forgets the conversation with the language model: the next question starts a new topic. */
    data object NewConversation : VoiceCommand

    /** Says [text], the words of the language model. */
    data class Speak(val text: String) : VoiceCommand

    /** Says [phrase]: what the language model could not do. */
    data class Say(val phrase: Phrase) : VoiceCommand

    /** The language model command: [question] is what came after its trigger word. */
    data class AskLlm(val question: String) : VoiceCommand
}
