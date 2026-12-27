package com.lukeneedham.bar.voice.wishlist

import com.lukeneedham.bar.voice.bike.Phrase
import com.lukeneedham.bar.voice.bike.Speaker
import com.lukeneedham.common.logger.Logger
import com.lukeneedham.common.wishlist.WishlistRequest
import com.lukeneedham.common.wishlist.WishlistRequestStatus
import com.lukeneedham.common.wishlist.WishlistText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/**
 * "New wishlist item for Lyric Tutor": finds the app, takes the dictation that follows as the item, has the language model write it up,
 * hands it to AppHub (which commits it to the app's repo), says that it is done and asks "Start work on it now?", and on yes opens a
 * Claude Code session on it. The question stays pending, like the one of [com.lukeneedham.bar.voice.bike.VoiceMessageFlow], so the
 * rider can answer it with the next listening, even when the words of the question have gone from the bar.
 *
 * Everything it says goes through the [speaker], which writes it in the bar in Command and speaks it in Bike Mode.
 */
class WishlistFlow(
    private val apps: WishlistApps,
    private val matcher: WishlistAppMatcher,
    private val writer: WishlistItemWriter,
    private val gateway: WishlistGateway,
    private val launcher: WishlistLauncher,
    private val answers: WishlistAnswerParser,
    private val speaker: Speaker,
    private val pollMillis: Long = defaultPollMillis,
    private val maxPolls: Int = defaultMaxPolls,
) {
    private sealed interface Phase {
        /** Waits for the words of the item. */
        data class Dictating(val app: WishlistApp) : Phase

        /** Waits for the yes or no to "Start work on it now?". */
        data class Asking(val app: WishlistApp, val fileName: String, val misses: Int = 0) : Phase
    }

    private var phase: Phase? = null

    /** Whether the next listening is for this flow: the words of the item, or the answer to the question. */
    val hasPending: Boolean get() = phase != null

    /** Whether the next listening is the answer to "Start work on it now?". */
    val isAsking: Boolean get() = phase is Phase.Asking

    /** Whether the next listening is the dictation of the item. */
    val isDictating: Boolean get() = phase is Phase.Dictating

    /**
     * Starts an item for the app that [spoken] names. What follows the name in [spoken], and [text] (which the language model may give
     * apart from the name), is the start of the item: when there is any, the item is added at once, else the next listening is its dictation.
     */
    suspend fun begin(spoken: String, text: String? = null) {
        discard()
        gateway.retryQueued()
        val list = apps.list()
        if (list == null) {
            speaker.say(Phrase.WishlistAppsFailed)
            return
        }
        when (val match = matcher.match(spoken, list)) {
            WishlistMatch.None -> speaker.say(Phrase.WishlistAppUnknown, spoken.trim())
            is WishlistMatch.Unclear -> speaker.say(Phrase.WishlistAppUnclear, match.apps.joinToString(" or ") { it.name })
            is WishlistMatch.Found -> {
                val inline = listOfNotNull(match.rest, text).map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" ")
                if (inline.isEmpty()) {
                    phase = Phase.Dictating(match.app)
                    speaker.say(Phrase.WishlistDictate, match.app.name)
                } else {
                    add(match.app, inline)
                }
            }
        }
    }

    /** Acts on what the rider said: the item, or the answer to the question. */
    suspend fun handle(transcript: String?) {
        when (val current = phase) {
            null -> Unit
            is Phase.Dictating -> {
                if (transcript.isNullOrBlank()) {
                    discard()
                    speaker.say(Phrase.NotUnderstood)
                } else {
                    add(current.app, transcript)
                }
            }
            is Phase.Asking -> answer(current, transcript.orEmpty())
        }
    }

    /** Drops what waits, if anything does. */
    fun discard() {
        phase = null
    }

    private suspend fun add(app: WishlistApp, dictation: String) {
        phase = null
        val item = writer.write(dictation)
        Logger.i("Wishlist item for ${app.repo}: ${item.title}", tag = "Wishlist")
        val request = try {
            gateway.submit(app.repo, item.title, item.text)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Could not hand the wishlist item over", e, tag = "Wishlist")
            speaker.say(Phrase.WishlistFailed, e.message.orEmpty())
            return
        }
        val outcome = waitForOutcome(request)
        when (outcome.status) {
            WishlistRequestStatus.Added -> {
                val fileName = outcome.fileName
                if (fileName == null) {
                    speaker.say(Phrase.WishlistQueued, app.name)
                } else {
                    phase = Phase.Asking(app, fileName)
                    speaker.say(Phrase.WishlistAdded, app.name)
                }
            }
            WishlistRequestStatus.Failed -> {
                Logger.w("AppHub did not add the wishlist item: ${outcome.error}", tag = "Wishlist")
                val reason = outcome.error?.takeIf { it.isNotBlank() }
                if (reason == null) speaker.say(Phrase.WishlistFailedNoReason) else speaker.say(Phrase.WishlistFailed, reason)
            }
            WishlistRequestStatus.Pending -> {
                Logger.i("The wishlist item waits: ${outcome.error}", tag = "Wishlist")
                speaker.say(Phrase.WishlistQueued, app.name)
            }
        }
    }

    /** Asks AppHub for the request until it is added or has failed; gives up after a while and returns it as it last was (pending). */
    private suspend fun waitForOutcome(request: WishlistRequest): WishlistRequest {
        var current = request
        repeat(maxPolls) {
            delay(pollMillis)
            current = try {
                gateway.status(request.id) ?: current
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.w("Could not ask for the wishlist item: ${e.message}", tag = "Wishlist")
                current
            }
            if (current.status != WishlistRequestStatus.Pending) return current
        }
        return current
    }

    private suspend fun answer(asking: Phase.Asking, transcript: String) {
        when (answers.parse(transcript)) {
            WishlistAnswer.Yes -> {
                phase = null
                val prompt = WishlistText.prompt(asking.app.repo, asking.fileName)
                val url = WishlistText.claudeUrl(asking.app.repo, prompt)
                if (launcher.start(url, prompt)) {
                    speaker.say(Phrase.WishlistStarting)
                } else {
                    speaker.say(Phrase.WishlistStartFailed)
                }
            }
            WishlistAnswer.No -> {
                phase = null
                speaker.say(Phrase.WishlistLeft)
            }
            WishlistAnswer.Unknown -> {
                // Said twice and not understood: it is no trap, the next listening is a command again
                if (asking.misses >= 1) {
                    phase = null
                    speaker.say(Phrase.WishlistLeft)
                } else {
                    phase = asking.copy(misses = asking.misses + 1)
                    speaker.say(Phrase.WishlistAnswerHelp)
                }
            }
        }
    }

    private companion object {
        const val defaultPollMillis = 1_000L
        const val defaultMaxPolls = 15
    }
}
