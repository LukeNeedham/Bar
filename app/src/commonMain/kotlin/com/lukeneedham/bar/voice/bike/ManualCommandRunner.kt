package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.voice.wishlist.WishlistFlow
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException

/**
 * Carries out a command like a turn of Bike Mode: the music pauses while it runs (audio focus), the language model is asked for what the book
 * does not know and its tool calls are run. The [executor] speaks into the [capture], so that nothing is heard until [speak] says it with the
 * [speaker] (the voice of the app). A voice message is not sent from here; a wishlist item is added for real, but only when its words are said with the
 * name of the app, since the words of a later listening and the answer to its question cannot be given from here.
 */
class ManualCommandRunner(
    private val executor: CommandExecutor,
    private val capture: CapturingSpeaker,
    private val focus: AudioFocus,
    private val speaker: Speaker,
    private val parameters: VoiceCommandParameters,
    private val wishlist: WishlistFlow,
) : CommandRunner {

    override suspend fun carryOut(command: VoiceCommand?, transcript: String): RunReport {
        capture.clear()
        focus.requestTransient()
        try {
            val resolved = executor.resolve(command ?: VoiceCommand.Unmatched(transcript))
            val name = resolved::class.simpleName.orEmpty()
            // A voice message needs the recording turns of Bike Mode
            if (resolved is VoiceCommand.SendSignalVoice) return RunReport.NotRun(name)
            if (resolved is VoiceCommand.AddWishlistItem) return wishlistReport(resolved, name)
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

    /**
     * A wishlist item is added for real (that is the test) when its words were said with the app's name; its follow-up question, and the words of
     * an item that was not given, need listening on, so the flow is dropped as soon as it has said what it had to say.
     */
    private suspend fun wishlistReport(command: VoiceCommand.AddWishlistItem, name: String): RunReport {
        wishlist.begin(command.app, command.text)
        val outcome = if (wishlist.isDictating) ExecutionOutcome.WishlistNeedsItem else ExecutionOutcome.Done
        wishlist.discard()
        return RunReport.Ran(name, parameters.of(command), capture.lines, outcome)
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
