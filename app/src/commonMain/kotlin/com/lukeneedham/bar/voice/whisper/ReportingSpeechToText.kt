package com.lukeneedham.bar.voice.whisper

import com.lukeneedham.bar.voice.bike.SpeechToText

/** A recognizer that can say why a listening gave no text. */
interface ReportingSpeechToText : SpeechToText {
    /** Why the last listening failed (an error of the recognizer), or null when it worked or only heard nothing. */
    val lastFailure: String?
}
