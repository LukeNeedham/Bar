package com.lukeneedham.bar.voice.platform

import com.lukeneedham.bar.voice.whisper.RecordingCue

/** The two beeps of Bike Mode. */
class ListeningRecordingCue(private val cue: ListeningCue) : RecordingCue {
    override fun ready() = cue.ready()
}
