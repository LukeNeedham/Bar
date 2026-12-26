package com.lukeneedham.bar.voice.bike

import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException

/**
 * Carries out a command like a turn of Bike Mode: the music pauses while it runs (audio focus), the language model is asked for what the book
 * does not know and its tool calls are run. The [executor] speaks into the [capture], so that nothing is heard until [speak] says it with the
 * [speaker] (the voice of the app). A voice message is not sent from here.
 */
class ManualCommandRunner(
    private val executor: CommandExecutor,
    private val capture: CapturingSpeaker,
    private val focus: AudioFocus,
    private val speaker: Speaker,
    private val parameters: VoiceCommandParameters,
) : CommandRunner {

    override suspend fun carryOut(command: VoiceCommand?, transcript: String): RunReport {
        capture.clear()
        focus.requestTransient()
        try {
            val resolved = executor.resolve(command ?: VoiceCommand.Unmatched(transcript))
            val name = resolved::class.simpleName.orEmpty()
            // A voice message and a wishlist item need listening on, which a test does not do (and the item would reach a real repo)
            if (resolved is VoiceCommand.SendSignalVoice || resolved is VoiceCommand.AddWishlistItem) return RunReport.NotRun(name)
            val outcome = executor.execute(resolved)
            return RunReport.Ran(name, parameters.of(resolved), capture.lines, outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("The command could not be carried out", e, tag = "Voice")
            return RunReport.Failed("${e::class.simpleName}: ${e.message}")
        } finally {
            focus.abandon()
        }
    }

    override suspend fun speak(lines: List<String>) {
        focus.requestTransient()
        try {
            lines.forEach { speaker.speakText(it) }
        } finally {
            focus.abandon()
        }
    }

    override fun stop() = speaker.stop()
}
