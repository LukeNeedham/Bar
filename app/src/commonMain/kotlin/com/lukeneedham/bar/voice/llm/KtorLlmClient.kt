package com.lukeneedham.bar.voice.llm

import com.lukeneedham.bar.voice.models.ModelRepository
import com.lukeneedham.bar.voice.models.ModelResolver
import com.lukeneedham.bar.voice.chat.ChatRole
import com.lukeneedham.bar.voice.chat.ConversationRecorder
import com.lukeneedham.common.logger.Logger
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

/** Asks an OpenAI style chat completion endpoint: the active language model of the models page. Short timeout: the rider is waiting. */
class KtorLlmClient(
    private val client: HttpClient,
    private val models: ModelRepository,
    private val conversation: Conversation,
    private val recorder: ConversationRecorder,
) : LlmClient {

    override suspend fun route(transcript: String): LlmRoute = when (val reply = send(conversation.messages(routingPrompt, transcript), maxTokens, VoiceTools.definitions, timeoutMs)) {
        is Sent.Response -> reply.body.toRoute()?.also { route -> remember(transcript, route) } ?: LlmRoute.Failed
        Sent.NotConfigured -> LlmRoute.NotConfigured
        Sent.Failed -> LlmRoute.Failed
    }

    override suspend fun complete(system: String, text: String): String? {
        val messages = listOf(ChatMessageDto(role = "system", content = system), ChatMessageDto(role = "user", content = text))
        return when (val reply = send(messages, tidyMaxTokens(text), null, tidyTimeoutMs)) {
            is Sent.Response -> reply.body.toReply()
            Sent.NotConfigured, Sent.Failed -> null
        }
    }

    /** Keeps the exchange for the next requests (words only) and writes it to the log (words, or the tool that was called). */
    private suspend fun remember(transcript: String, route: LlmRoute) {
        when (route) {
            is LlmRoute.Reply -> {
                conversation.add(transcript, route.text)
                recorder.record(transcript, ChatRole.Assistant, route.text)
            }
            is LlmRoute.ToolCall -> recorder.record(transcript, ChatRole.Action, "${route.name} ${route.argumentsJson}")
            LlmRoute.NotConfigured, LlmRoute.Failed -> Unit
        }
    }

    override fun newConversation() {
        conversation.reset()
        recorder.reset()
    }

    private sealed interface Sent {
        data class Response(val body: ChatResponseDto) : Sent
        data object NotConfigured : Sent
        data object Failed : Sent
    }

    private suspend fun send(messages: List<ChatMessageDto>, maxTokens: Int, tools: List<ToolDto>?, timeoutMs: Long): Sent {
        val target = ModelResolver.language(models.load()) ?: return Sent.NotConfigured
        return try {
            withTimeoutOrNull(timeoutMs) { request(target.url, target.apiKey, target.model, messages, maxTokens, tools) }
                ?: run {
                    Logger.w("Language model timed out", tag = "BikeMode")
                    Sent.Failed
                }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Language model call failed", e, tag = "BikeMode")
            Sent.Failed
        }
    }

    private suspend fun request(endpoint: String, apiKey: String, model: String, messages: List<ChatMessageDto>, maxTokens: Int, tools: List<ToolDto>?): Sent {
        val body = ChatRequestDto(
            model = model,
            messages = messages,
            maxTokens = maxTokens,
            tools = tools,
        )
        val response: HttpResponse = client.post(endpoint) {
            contentType(ContentType.Application.Json)
            if (apiKey.isNotBlank()) header(HttpHeaders.Authorization, "Bearer $apiKey")
            setBody(body)
        }
        if (!response.status.isSuccess()) {
            Logger.w("Language model answered ${response.status}", tag = "BikeMode")
            return Sent.Failed
        }
        return Sent.Response(response.body<ChatResponseDto>())
    }

    private companion object {
        const val timeoutMs = 8000L
        const val maxTokens = 200

        /** Dictate waits for the text before it types, so a slow model is given up on sooner than in Bike Mode. */
        const val tidyTimeoutMs = 4000L

        /** The tidied text is about as long as the transcript (a token is at least a character or two): room for it and a margin. */
        fun tidyMaxTokens(text: String): Int = text.length + 100
        const val routingPrompt = "You are the voice assistant of a cyclist who speaks to a phone through earphones. The text is what a speech " +
            "recognizer heard, so a word may be wrong. If the request asks for something that one of your tools does, call that tool, once, " +
            "with the arguments filled in from the request. Otherwise answer in one to three short plain sentences that sound natural when " +
            "spoken aloud, with no lists, markdown or symbols."
    }
}
