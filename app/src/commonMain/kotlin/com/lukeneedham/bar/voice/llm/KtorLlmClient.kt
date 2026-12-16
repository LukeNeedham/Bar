package com.lukeneedham.bar.voice.llm

import com.lukeneedham.bar.voice.bike.SettingsRepository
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

/** Asks an OpenAI style chat completion endpoint, configured in the settings. Short timeout: the rider is waiting. */
class KtorLlmClient(
    private val client: HttpClient,
    private val settings: SettingsRepository,
) : LlmClient {

    override suspend fun ask(transcript: String): LlmAnswer {
        val config = settings.load()
        if (config.llmEndpoint.isBlank() || config.llmModel.isBlank()) return LlmAnswer.NotConfigured
        return try {
            withTimeoutOrNull(timeoutMs) { request(config.llmEndpoint, config.llmApiKey, config.llmModel, transcript) }
                ?: run {
                    Logger.w("Language model timed out", tag = "BikeMode")
                    LlmAnswer.Failed
                }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Language model call failed", e, tag = "BikeMode")
            LlmAnswer.Failed
        }
    }

    private suspend fun request(endpoint: String, apiKey: String, model: String, transcript: String): LlmAnswer {
        val body = ChatRequestDto(
            model = model,
            messages = listOf(
                ChatMessageDto(role = "system", content = systemPrompt),
                ChatMessageDto(role = "user", content = transcript),
            ),
            maxTokens = maxTokens,
        )
        val response: HttpResponse = client.post(endpoint) {
            contentType(ContentType.Application.Json)
            if (apiKey.isNotBlank()) header(HttpHeaders.Authorization, "Bearer $apiKey")
            setBody(body)
        }
        if (!response.status.isSuccess()) {
            Logger.w("Language model answered ${response.status}", tag = "BikeMode")
            return LlmAnswer.Failed
        }
        val reply = response.body<ChatResponseDto>().toReply()
        return if (reply == null) LlmAnswer.Failed else LlmAnswer.Reply(reply)
    }

    private companion object {
        const val timeoutMs = 8000L
        const val maxTokens = 200
        const val systemPrompt = "You answer a cyclist through earphones. Reply in one to three short plain sentences that sound " +
            "natural when spoken aloud, with no lists, markdown or symbols."
    }
}
