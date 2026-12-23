package com.lukeneedham.bar.voice.bike

/** The filled-in parameters of a [VoiceCommand], as name and value, to show what a transcript became. */
class VoiceCommandParameters {

    fun of(command: VoiceCommand): List<Pair<String, String>> = when (command) {
        is VoiceCommand.VolumeUp -> listOf("steps" to command.steps.toString())
        is VoiceCommand.VolumeDown -> listOf("steps" to command.steps.toString())
        is VoiceCommand.PlaySong -> listOf("query" to command.query)
        is VoiceCommand.Navigate -> listOf("destination" to command.destination)
        is VoiceCommand.OpenApp -> listOf("appName" to command.appName)
        is VoiceCommand.SendSignalVoice -> listOf("contact" to command.contact)
        is VoiceCommand.MakeNote -> listOf("text" to command.text)
        is VoiceCommand.SetTimer -> listOf("seconds" to command.seconds.toString())
        is VoiceCommand.SetAlarm -> listOf(
            "hour" to command.time.hour.toString(),
            "minute" to command.time.minute.toString(),
            "isAmbiguous" to command.time.isAmbiguous.toString(),
        )
        is VoiceCommand.LlmFallback -> listOf("transcript" to command.transcript)
        VoiceCommand.PauseMusic, VoiceCommand.ResumeMusic, VoiceCommand.NextTrack, VoiceCommand.PreviousTrack, VoiceCommand.RestartTrack,
        VoiceCommand.CurrentTime, VoiceCommand.CurrentDate, VoiceCommand.CurrentWeekday, VoiceCommand.CancelTimer, VoiceCommand.CancelAlarm,
        VoiceCommand.ListAlarms, VoiceCommand.ShowAlarms,
        -> emptyList()
    }
}
