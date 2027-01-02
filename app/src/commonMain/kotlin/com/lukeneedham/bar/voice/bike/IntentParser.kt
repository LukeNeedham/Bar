package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.voice.songs.MusicKind

import kotlinx.serialization.json.Json

/**
 * Turns a transcript into a [VoiceCommand] with the phrases of the command book ([CommandDefinitions]): free, offline and predictable.
 * A transcript that fits none of the phrases is [IntentResult.NoMatch], which the callers send to the language model.
 * The language model is a command like the others ([CommandAction.askLlm]), with trigger words in the book.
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

    fun parse(transcript: String): IntentResult = explain(transcript).result

    /** Parses [transcript] as [parse] does, and keeps every step on the way: what was cleaned off, every phrase that fitted and what became of it. */
    fun explain(transcript: String): IntentTrace {
        val normalized = normalize(transcript)
        val (text, politeRemoved) = withoutPoliteWords(normalized)
        // The compiled phrases expect a space in front of every word
        val padded = " $text"
        val attempts = mutableListOf<IntentAttempt>()
        for (entry in entries) {
            for ((index, phrase) in entry.phrases.withIndex()) {
                val match = phrase.matchEntire(padded) ?: continue
                val rawSlot = match.groupValues.getOrNull(1)
                val slot = rawSlot?.let { cleanSlot(it, entry.command.dropSuffix) }
                val command = build(entry.command, slot, text)
                attempts += IntentAttempt(entry.command.action, entry.command.say[index], rawSlot, slot, command)
                if (command != null) return IntentTrace(transcript, normalized, politeRemoved, text, attempts, IntentResult.Matched(command))
            }
        }
        return IntentTrace(transcript, normalized, politeRemoved, text, attempts, IntentResult.NoMatch(transcript.trim()))
    }

    private fun build(command: CommandDto, slot: String?, text: String): VoiceCommand? = when (command.action) {
        CommandAction.pause -> VoiceCommand.PauseMusic
        CommandAction.newConversation -> VoiceCommand.NewConversation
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
        CommandAction.playOnlySong -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.PlaySong(it, MusicKind.Song) }
        CommandAction.playArtist -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.PlaySong(it, MusicKind.Artist) }
        CommandAction.playAnything -> VoiceCommand.PlayAnything
        CommandAction.playAlbum -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.PlaySong(it, MusicKind.Album) }
        CommandAction.navigate -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.Navigate(it) }
        CommandAction.openApp -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.OpenApp(it) }
        CommandAction.sendSignalVoice -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.SendSignalVoice(it) }
        CommandAction.callContact -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.CallContact(it) }
        CommandAction.messageContact -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.MessageContact(it) }
        CommandAction.addWishlistItem -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.AddWishlistItem(it) }
        CommandAction.makeNote -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.MakeNote(it) }
        CommandAction.setTimer -> slot?.let { DurationParser.parse(it) }?.let { VoiceCommand.SetTimer(it) }
        CommandAction.setAlarm -> slot?.let { ClockTimeParser.parse(it) }?.let { VoiceCommand.SetAlarm(it) }
        CommandAction.cancelTimer -> VoiceCommand.CancelTimer
        CommandAction.cancelAlarm -> VoiceCommand.CancelAlarm
        CommandAction.listAlarms -> VoiceCommand.ListAlarms
        CommandAction.showAlarms -> VoiceCommand.ShowAlarms
        // A trigger word with nothing after it has no slot, so it matches nothing
        CommandAction.askLlm -> slot?.takeIf { it.isNotEmpty() }?.let { VoiceCommand.AskLlm(it) }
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

    /** "please" in front of or behind a command changes nothing (but a transcript of only "please" stays as it is). Returns the text and the words cut off. */
    private fun withoutPoliteWords(text: String): Pair<String, List<String>> {
        var result = text
        val removed = mutableListOf<String>()
        for (word in book.politeWords.map { it.lowercase() }) {
            val rest = result.removePrefix("$word ")
            if (rest != result) { result = rest.trim(); removed += word; break }
        }
        for (word in book.politeWords.map { it.lowercase() }) {
            val rest = result.removeSuffix(" $word")
            if (rest != result) { result = rest.trim(); removed += word; break }
        }
        return result to removed
    }

    private fun normalize(transcript: String): String =
        transcript.lowercase().replace(punctuation, "").replace(spaces, " ").trim()

    private companion object {
        val punctuation = Regex("[.,!?]")
        val spaces = Regex("\\s+")
    }
}
