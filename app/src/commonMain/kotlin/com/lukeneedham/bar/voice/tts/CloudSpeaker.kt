package com.lukeneedham.bar.voice.tts

import com.lukeneedham.bar.voice.bike.Phrase
import com.lukeneedham.bar.voice.bike.Speaker
import com.lukeneedham.bar.voice.whisper.NetworkStatus
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString

/**
 * Speaks with the chosen cloud voice, and with the [phone]'s own voice whenever the cloud one cannot: no voice chosen, no key, no network,
 * a request that fails or takes too long, a clip that cannot be played. The rider never gets a silence.
 *
 * The text is cut into sentences; the next one is fetched while the one before is played. The fixed phrases of the app
 * ([say]) use the same voice, so that the rider hears one voice; they are repetitive, so the synthesizer's cache serves them after the first time.
 */
class CloudSpeaker(
    private val synthesizer: SpeechSynthesizer,
    private val active: ActiveVoice,
    private val network: NetworkStatus,
    private val player: AudioClipPlayer,
    private val phone: Speaker,
) : Speaker {

    private var running: Job? = null

    override suspend fun say(phrase: Phrase, vararg args: Any) {
        speakText(getString(phrase.resource, *args))
    }

    override suspend fun speakText(text: String) {
        val voice = VoiceChooser.choose(activeVoice(), network.isOnline())
        val pieces = SentenceSplitter.split(text)
        if (voice == null || pieces.isEmpty()) {
            phone.speakText(text)
            return
        }
        val scope = Job(currentCoroutineContext()[Job])
        running = scope
        try {
            withContext(scope) { speakPieces(pieces, voice) }
        } catch (e: CancellationException) {
            // Cancelled by stop(): the caller goes on. Cancelled itself: it goes on being cancelled.
            currentCoroutineContext().ensureActive()
        } finally {
            // Ends the job, which is a child of the caller's and would otherwise never complete
            scope.cancel()
            if (running === scope) running = null
        }
    }

    override fun stop() {
        running?.cancel()
        running = null
        player.stop()
        phone.stop()
    }

    private suspend fun activeVoice(): VoiceSelection? = try {
        active.current()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Logger.e("Could not read the chosen voice", e, tag = "BikeMode")
        null
    }

    private suspend fun speakPieces(pieces: List<String>, voice: VoiceSelection) = coroutineScope {
        var next = async { synthesizer.synthesize(pieces.first(), voice) }
        for (index in pieces.indices) {
            val result = next.await()
            if (result !is SynthesisResult.Audio) {
                Logger.w("The cloud voice failed, the phone speaks instead: $result", tag = "BikeMode")
                phone.speakText(pieces.drop(index).joinToString(" "))
                return@coroutineScope
            }
            // The next piece is fetched while this one is played
            if (index < pieces.lastIndex) next = async { synthesizer.synthesize(pieces[index + 1], voice) }
            if (!player.play(result)) {
                Logger.w("The cloud voice could not be played, the phone speaks instead", tag = "BikeMode")
                if (index < pieces.lastIndex) next.cancel()
                phone.speakText(pieces.drop(index).joinToString(" "))
                return@coroutineScope
            }
        }
    }
}
