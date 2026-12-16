package com.lukeneedham.bar.voice.bike

/** The life of one Signal voice message: recorded, then heard, sent, recorded again or cancelled by what the rider says. */
class VoiceMessageFlow(
    private val recorder: MessageRecorder,
    private val speaker: Speaker,
    private val player: VoicePlayer,
    private val signal: SignalSender,
) {
    private var contact: String? = null
    private var message: RecordedMessage? = null

    /** Whether a message waits for the rider to say what to do with it. */
    val hasPending: Boolean get() = message != null

    suspend fun begin(contactName: String) {
        discard()
        contact = contactName
        speaker.say(Phrase.RecordingFor, contactName)
    }

    /** Ends the recording and says how long it was. */
    suspend fun finishRecording() {
        val recorded = recorder.stop()
        if (recorded == null || recorded.durationMs < minDurationMs) {
            recorded?.let(recorder::discard)
            contact = null
            speaker.say(Phrase.MessageTooShort)
            return
        }
        message = recorded
        speaker.say(Phrase.MessageRecorded, (recorded.durationMs / 1000).toInt())
    }

    /** Acts on the rider's answer. True when the message is to be recorded again. */
    suspend fun handle(answer: ConfirmationAnswer): Boolean {
        val recorded = message ?: return false
        val name = contact ?: return false
        when (answer) {
            ConfirmationAnswer.Hear -> {
                player.play(recorded.path)
                speaker.say(Phrase.AfterPreview)
            }

            ConfirmationAnswer.Send -> {
                speaker.say(Phrase.Sending, name)
                if (signal.send(name, recorded.path)) {
                    discard()
                    speaker.say(Phrase.Sent, name)
                } else {
                    speaker.say(Phrase.SendFailed)
                }
            }

            ConfirmationAnswer.Cancel -> {
                discard()
                speaker.say(Phrase.Cancelled)
            }

            ConfirmationAnswer.Rerecord -> {
                recorder.discard(recorded)
                message = null
                speaker.say(Phrase.RecordingFor, name)
                return true
            }

            ConfirmationAnswer.Unknown -> speaker.say(Phrase.ConfirmHelp)
        }
        return false
    }

    /** Drops the recording and the file, if there is one. */
    fun discard() {
        message?.let(recorder::discard)
        message = null
        contact = null
    }

    private companion object {
        const val minDurationMs = 1000L
    }
}
