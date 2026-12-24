package com.lukeneedham.bar.voice.chat

import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException

/**
 * Writes what the rider asked the language model and what came of it to the [ConversationLog]. The first exchange starts a conversation,
 * and the ones after it go into the same one until [reset] (the same moment that the model forgets the conversation). A log that cannot
 * be written never gets in the way of the answer: the failure is logged and the exchange is lost.
 */
class ConversationRecorder(
    private val log: ConversationLog,
    private val clock: LogClock,
) {
    private var currentId: Long? = null

    /** Writes the rider's [question] and then the [reply], as [replyRole] (the model's words, or the tool that it called). */
    suspend fun record(question: String, replyRole: ChatRole, reply: String) {
        try {
            val id = currentId ?: log.start(clock.nowMs()).also { currentId = it }
            log.append(id, ChatRole.User, question, clock.nowMs())
            log.append(id, replyRole, reply, clock.nowMs())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Could not write the conversation", e, tag = "BikeMode")
        }
    }

    /** The next exchange starts a new conversation. */
    fun reset() {
        currentId = null
    }
}
