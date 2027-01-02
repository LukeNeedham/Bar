package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.voice.songs.MusicKind

/** The filled-in parameters of a [VoiceCommand], as name and value, to show what a transcript became. */
class VoiceCommandParameters {

    fun of(command: VoiceCommand): List<Pair<String, String>> = when (command) {
        is VoiceCommand.VolumeUp -> listOf("steps" to command.steps.toString())
        is VoiceCommand.VolumeDown -> listOf("steps" to command.steps.toString())
        is VoiceCommand.PlaySong -> listOfNotNull("query" to command.query, command.kind.takeIf { it != MusicKind.Any }?.let { "kind" to it.name.lowercase() })
        is VoiceCommand.Navigate -> listOf("destination" to command.destination)
        is VoiceCommand.OpenApp -> listOf("appName" to command.appName)
        is VoiceCommand.SendSignalVoice -> listOf("contact" to command.contact)
        is VoiceCommand.CallContact -> listOf("contact" to command.contact)
        is VoiceCommand.MessageContact -> listOf("contact" to command.contact)
        is VoiceCommand.MakeNote -> listOf("text" to command.text)
        is VoiceCommand.AddWishlistItem -> listOfNotNull("app" to command.app, command.text?.let { "text" to it })
        is VoiceCommand.SetTimer -> listOf("seconds" to command.seconds.toString())
        is VoiceCommand.SetAlarm -> listOf(
            "hour" to command.time.hour.toString(),
            "minute" to command.time.minute.toString(),
            "isAmbiguous" to command.time.isAmbiguous.toString(),
        )
        is VoiceCommand.AskLlm -> listOf("question" to command.question)
        is VoiceCommand.Unmatched -> listOf("transcript" to command.transcript)
        is VoiceCommand.Speak -> listOf("text" to command.text)
        is VoiceCommand.Say -> listOf("phrase" to command.phrase.name)
        VoiceCommand.PauseMusic, VoiceCommand.ResumeMusic, VoiceCommand.NextTrack, VoiceCommand.PreviousTrack, VoiceCommand.RestartTrack,
        VoiceCommand.CurrentTime, VoiceCommand.CurrentDate, VoiceCommand.CurrentWeekday, VoiceCommand.CancelTimer, VoiceCommand.CancelAlarm,
        VoiceCommand.ListAlarms, VoiceCommand.ShowAlarms, VoiceCommand.NewConversation, VoiceCommand.PlayAnything,
        -> emptyList()
    }
}
