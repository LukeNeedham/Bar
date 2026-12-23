package com.lukeneedham.bar.voice.whisper

import com.lukeneedham.common.logger.Logger
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json

/** One call: a WAV recording to the transcription endpoint. Never throws. */
class WhisperClient(
    private val client: HttpClient,
    private val json: Json,
) : Transcriber {
    override suspend fun transcribe(wav: ByteArray, endpoint: WhisperEndpoint, hints: List<String>, timeoutMs: Long): TranscribeResult = try {
        withTimeout(timeoutMs) { send(wav, endpoint, hints) }
    } catch (e: TimeoutCancellationException) {
        Logger.w("Transcription timed out", e, tag = "Whisper")
        TranscribeResult.Failed("Timed out after ${timeoutMs / 1000} s")
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Logger.e("Transcription failed", e, tag = "Whisper")
        TranscribeResult.Failed("${e::class.simpleName}: ${e.message}")
    }

    private suspend fun send(wav: ByteArray, endpoint: WhisperEndpoint, hints: List<String>): TranscribeResult {
        val response = client.submitFormWithBinaryData(
            url = endpoint.baseUrl + "/audio/transcriptions",
            formData = formData {
                append("model", endpoint.model)
                append("response_format", "json")
                endpoint.language?.let { append("language", it) }
                if (hints.isNotEmpty()) append("prompt", hints.joinToString(", "))
                append(
                    "file",
                    wav,
                    Headers.build {
                        append(HttpHeaders.ContentType, "audio/wav")
                        append(HttpHeaders.ContentDisposition, "filename=\"audio.wav\"")
                    },
                )
            },
        ) {
            header(HttpHeaders.Authorization, "Bearer ${endpoint.apiKey}")
        }
        val body = response.bodyAsText()
        val dto = parse(body)
        if (!response.status.isSuccess()) {
            Logger.w("Transcription answered ${response.status.value}: ${dto?.error?.message}", tag = "Whisper")
            return TranscribeResult.Failed("HTTP ${response.status.value}: ${dto?.error?.message ?: response.status.description}")
        }
        if (dto == null) return TranscribeResult.Failed("The answer could not be read")
        val transcription = dto.toDomain() ?: return TranscribeResult.Empty
        return TranscribeResult.Text(transcription.text)
    }

    private fun parse(body: String): TranscriptionDto? = try {
        json.decodeFromString(TranscriptionDto.serializer(), body)
    } catch (e: Exception) {
        Logger.w("Transcription answer could not be read", e, tag = "Whisper")
        null
    }
}
