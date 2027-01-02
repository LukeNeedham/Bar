package com.lukeneedham.bar.voice.llm

import com.lukeneedham.bar.voice.songs.MusicKind
import com.lukeneedham.bar.voice.bike.SpokenTime
import com.lukeneedham.bar.voice.bike.VoiceCommand
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

/**
 * The commands that the language model may call when a request fits no phrase of the command book: what each tool is called and
 * what it is for ([definitions]), and the [VoiceCommand] that a call of it is ([toCommand]), which is carried out as if the
 * rider had said the phrase of the book. Nothing here does anything itself.
 */
object VoiceTools {

    private class Tool(val name: String, val description: String, val parameters: List<Parameter> = emptyList())

    private class Parameter(val name: String, val type: String, val description: String)

    private val tools = listOf(
        Tool("pause_music", "Pause the music."),
        Tool("resume_music", "Resume the music."),
        Tool("next_track", "Skip to the next song."),
        Tool("previous_track", "Go back to the previous song."),
        Tool("restart_track", "Start the current song again."),
        Tool("volume_up", "Raise the volume.", listOf(Parameter("steps", "integer", "How many steps, 1 for a little, 5 for a lot."))),
        Tool("volume_down", "Lower the volume.", listOf(Parameter("steps", "integer", "How many steps, 1 for a little, 5 for a lot."))),
        Tool("current_time", "Say the time now."),
        Tool("current_date", "Say today's date."),
        Tool("current_weekday", "Say which day of the week it is."),
        Tool(
            "play_song",
            "Search Spotify and play a song, an artist or an album.",
            listOf(
                Parameter("query", "string", "What to play, as said, without the words song, artist or album."),
                Parameter("kind", "string", "What the user asked for: \"song\", \"artist\" or \"album\" when they said which (\"play the artist ...\"), \"any\" when they did not."),
            ),
        ),
        Tool("play_anything", "Play a random song from what the user listened to lately, when they ask to play anything or something without saying what."),
        Tool("navigate", "Start cycling directions to a place.", listOf(Parameter("destination", "string", "The place or the name of a person, as said."))),
        Tool("open_app", "Open an app on the phone.", listOf(Parameter("app", "string", "The name of the app, as said."))),
        Tool("send_signal_voice", "Record a voice message and send it to a contact on Signal.", listOf(Parameter("contact", "string", "The contact, as said."))),
        Tool(
            "call_contact",
            "Start a voice call with a person in the messaging app (Signal or WhatsApp) that they are always called in.",
            listOf(Parameter("contact", "string", "The person, as said.")),
        ),
        Tool(
            "message_contact",
            "Open the chat with a person in the messaging app (Signal or WhatsApp) that they are always messaged in, to write to them.",
            listOf(Parameter("contact", "string", "The person, as said.")),
        ),
        Tool("make_note", "Save a note.", listOf(Parameter("text", "string", "The text of the note."))),
        Tool(
            "add_wishlist_item",
            "Add an item to the wishlist of one of the user's apps (a wanted feature or change), on its repo, and offer to start work on it.",
            listOf(
                Parameter("app", "string", "The name of the app, as said."),
                Parameter("text", "string", "What is wanted, when it was said in the same request; leave it out when only the app was named."),
            ),
        ),
        Tool("set_timer", "Start a timer in the clock app.", listOf(Parameter("seconds", "integer", "The length of the timer in seconds."))),
        Tool(
            "set_alarm",
            "Set an alarm in the clock app.",
            listOf(
                Parameter("hour", "integer", "The hour, 0 to 23 (as a 24 hour clock)."),
                Parameter("minute", "integer", "The minute, 0 to 59."),
            ),
        ),
        Tool("cancel_timer", "Cancel the running timer."),
        Tool("cancel_alarm", "Cancel the next alarm."),
        Tool("list_alarms", "Say when the next alarm is."),
        Tool("show_alarms", "Open the list of alarms in the clock app."),
        Tool("new_conversation", "Forget the conversation so far, because the rider wants to talk about something different."),
    )

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /** What is sent to the model: a name, a description and a schema of the arguments of each tool. */
    val definitions: List<ToolDto> = tools.map { tool ->
        ToolDto(
            type = "function",
            function = ToolFunctionDto(
                name = tool.name,
                description = tool.description,
                parameters = buildJsonObject {
                    put("type", "object")
                    putJsonObject("properties") {
                        tool.parameters.forEach { parameter ->
                            putJsonObject(parameter.name) {
                                put("type", parameter.type)
                                put("description", parameter.description)
                            }
                        }
                    }
                    put("required", buildJsonArray { tool.parameters.forEach { add(JsonPrimitive(it.name)) } })
                },
            ),
        )
    }

    /** What the language model named, or [MusicKind.Any] when it left it out or said something else. */
    private fun kindOf(name: String?): MusicKind = when (name?.lowercase()) {
        "song", "track" -> MusicKind.Song
        "artist" -> MusicKind.Artist
        "album" -> MusicKind.Album
        else -> MusicKind.Any
    }

    /** The command that a call of [name] with [argumentsJson] is, or null when the tool is not known or an argument is missing or out of range. */
    fun toCommand(name: String, argumentsJson: String): VoiceCommand? {
        val arguments = parse(argumentsJson) ?: return null
        fun text(key: String): String? = arguments[key]?.let { it as? JsonPrimitive }?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
        fun number(key: String): Int? = (arguments[key] as? JsonPrimitive)?.let { it.intOrNull ?: it.contentOrNull?.toDoubleOrNull()?.toInt() }
        return when (name) {
            "pause_music" -> VoiceCommand.PauseMusic
            "resume_music" -> VoiceCommand.ResumeMusic
            "next_track" -> VoiceCommand.NextTrack
            "previous_track" -> VoiceCommand.PreviousTrack
            "restart_track" -> VoiceCommand.RestartTrack
            "volume_up" -> VoiceCommand.VolumeUp((number("steps") ?: 1).coerceIn(1, 10))
            "volume_down" -> VoiceCommand.VolumeDown((number("steps") ?: 1).coerceIn(1, 10))
            "current_time" -> VoiceCommand.CurrentTime
            "current_date" -> VoiceCommand.CurrentDate
            "current_weekday" -> VoiceCommand.CurrentWeekday
            "play_song" -> text("query")?.let { VoiceCommand.PlaySong(it, kindOf(text("kind"))) }
            "play_anything" -> VoiceCommand.PlayAnything
            "navigate" -> text("destination")?.let { VoiceCommand.Navigate(it) }
            "open_app" -> text("app")?.let { VoiceCommand.OpenApp(it) }
            "send_signal_voice" -> text("contact")?.let { VoiceCommand.SendSignalVoice(it) }
            "call_contact" -> text("contact")?.let { VoiceCommand.CallContact(it) }
            "message_contact" -> text("contact")?.let { VoiceCommand.MessageContact(it) }
            "make_note" -> text("text")?.let { VoiceCommand.MakeNote(it) }
            "add_wishlist_item" -> text("app")?.let { VoiceCommand.AddWishlistItem(it, text("text")) }
            "set_timer" -> number("seconds")?.takeIf { it > 0 }?.let { VoiceCommand.SetTimer(it) }
            "set_alarm" -> {
                val hour = number("hour")?.takeIf { it in 0..23 }
                val minute = (number("minute") ?: 0).takeIf { it in 0..59 }
                if (hour == null || minute == null) null else VoiceCommand.SetAlarm(SpokenTime(hour, minute, isAmbiguous = false))
            }
            "cancel_timer" -> VoiceCommand.CancelTimer
            "cancel_alarm" -> VoiceCommand.CancelAlarm
            "list_alarms" -> VoiceCommand.ListAlarms
            "show_alarms" -> VoiceCommand.ShowAlarms
            "new_conversation" -> VoiceCommand.NewConversation
            else -> null
        }
    }

    private fun parse(argumentsJson: String): JsonObject? = try {
        json.parseToJsonElement(argumentsJson) as? JsonObject
    } catch (e: IllegalArgumentException) {
        null
    }
}
