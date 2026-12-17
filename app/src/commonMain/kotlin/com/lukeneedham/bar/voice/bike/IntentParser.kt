package com.lukeneedham.bar.voice.bike

import kotlinx.serialization.json.Json

/**
 * Turns a transcript into a [VoiceCommand] with the phrases of the command book ([CommandDefinitions]): free, offline and predictable.
 * Anything else is left to the language model.
 */
class IntentParser(commandBookJson: String = CommandDefinitions.json) {

    private class Entry(val command: CommandDto, val phrases: List<Regex>)

    private val book = Json.decodeFromString<CommandBookDto>(commandBookJson)

    private val entries: List<Entry> = run {
        val compiler = PhraseCompiler()
        book.commands.map { command ->
            Entry(command, command.say.map { compiler.compile(it) })
        }
    }

    fun parse(transcript: String): VoiceCommand {
        val text = withoutPoliteWords(normalize(transcript))
        // The compiled phrases expect a space in front of every word
        val padded = " $text"
        for (entry in entries) {
            for (phrase in entry.phrases) {
                val match = phrase.matchEntire(padded) ?: continue
                val slot = match.groupValues.getOrNull(1)?.let { cleanSlot(it, entry.command.dropSuffix) }
                val command = build(entry.command, slot, text)
                if (command != null) return command
            }
        }
        return VoiceCommand.LlmFallback(transcript.trim())
    }

    private fun build(command: CommandDto, slot: String?, text: String): VoiceCommand? = when (command.action) {
        CommandAction.pause -> VoiceCommand.PauseMusic
        CommandAction.resume -> VoiceCommand.ResumeMusic
        CommandAction.next -> VoiceCommand.NextTrack
        CommandAction.previous -> VoiceCommand.PreviousTrack
        CommandAction.currentTime -> VoiceCommand.CurrentTime
        CommandAction.currentDate -> VoiceCommand.CurrentDate
        CommandAction.currentWeekday -> VoiceCommand.CurrentWeekday
        CommandAction.restart -> VoiceCommand.RestartTrack
        CommandAction.volumeUp -> VoiceCommand.VolumeUp(steps(command, text))
        CommandAction.volumeDown -> VoiceCommand.VolumeDown(steps(command, text))
        CommandAction.playSong -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.PlaySong(it) }
        CommandAction.navigate -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.Navigate(it) }
        CommandAction.openApp -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.OpenApp(it) }
        CommandAction.sendSignalVoice -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.SendSignalVoice(it) }
        CommandAction.makeNote -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.MakeNote(it) }
        CommandAction.setTimer -> slot?.let { DurationParser.parse(it) }?.let { VoiceCommand.SetTimer(it) }
        CommandAction.setAlarm -> slot?.let { ClockTimeParser.parse(it) }?.let { VoiceCommand.SetAlarm(it) }
        CommandAction.cancelTimer -> VoiceCommand.CancelTimer
        CommandAction.cancelAlarm -> VoiceCommand.CancelAlarm
        CommandAction.listAlarms -> VoiceCommand.ListAlarms
        CommandAction.showAlarms -> VoiceCommand.ShowAlarms
    }

    private fun steps(command: CommandDto, text: String): Int {
        val variant = command.variants.firstOrNull { variant ->
            val words = variant.words.joinToString(separator = "|") { Regex.escape(it) }
            Regex("\\b(?:$words)\\b").containsMatchIn(text)
        }
        return variant?.steps ?: command.steps
    }

    private fun cleanSlot(slot: String, dropSuffix: List<String>): String {
        var result = slot.trim()
        for (suffix in dropSuffix) {
            if (result.endsWith(" $suffix")) result = result.removeSuffix(" $suffix").trim()
        }
        return result
    }

    /** "please" in front of or behind a command changes nothing (but a transcript of only "please" stays as it is). */
    private fun withoutPoliteWords(text: String): String {
        var result = text
        for (word in book.politeWords.map { it.lowercase() }) {
            val rest = result.removePrefix("$word ")
            if (rest != result) { result = rest.trim(); break }
        }
        for (word in book.politeWords.map { it.lowercase() }) {
            val rest = result.removeSuffix(" $word")
            if (rest != result) { result = rest.trim(); break }
        }
        return result
    }

    private fun normalize(transcript: String): String =
        transcript.lowercase().replace(punctuation, "").replace(spaces, " ").trim()

    private companion object {
        val punctuation = Regex("[.,!?]")
        val spaces = Regex("\\s+")
    }
}
