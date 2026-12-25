package com.lukeneedham.bar.voice.bike

import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException

/**
 * Carries out a command like a turn of Bike Mode: the music pauses while it runs (audio focus), the language model is asked for what the book
 * does not know, and the answer is spoken by the voice of the app. A voice message is not sent from here.
 */
class SpokenCommandRunner(
    private val executor: CommandExecutor,
    private val focus: AudioFocus,
    private val speaker: Speaker,
    private val parameters: VoiceCommandParameters,
) : CommandRunner {

    override suspend fun run(command: VoiceCommand?, transcript: String): RunReport {
        focus.requestTransient()
        try {
            val resolved = executor.resolve(command ?: VoiceCommand.Unmatched(transcript))
            val name = resolved::class.simpleName.orEmpty()
            if (resolved is VoiceCommand.SendSignalVoice) return RunReport.NotRun(name)
            executor.execute(resolved)
            return RunReport.Ran(name, parameters.of(resolved))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("The command could not be carried out", e, tag = "Voice")
            return RunReport.Failed("${e::class.simpleName}: ${e.message}")
        } finally {
            focus.abandon()
        }
    }

    override fun stop() = speaker.stop()
}
