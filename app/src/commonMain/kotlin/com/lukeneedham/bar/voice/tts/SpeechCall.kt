package com.lukeneedham.bar.voice.tts

import com.lukeneedham.common.logger.Logger
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.readRawBytes
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

/** The part of a cloud voice call that every provider shares: send the request, read the audio. Never throws. */
object SpeechCall {
    /** A rider waiting for a word gives up on the cloud voice after this: the phone's voice takes over. */
    const val timeoutMs = 10_000L

    suspend fun send(client: HttpClient, request: SpeechRequest, format: SpeechAudioFormat, tag: String): SynthesisResult = try {
        withTimeout(timeoutMs) { post(client, request, format, tag) }
    } catch (e: TimeoutCancellationException) {
        Logger.w("Speech synthesis timed out", e, tag = tag)
        SynthesisResult.Failed("Timed out after ${timeoutMs / 1000} s")
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Logger.e("Speech synthesis failed", e, tag = tag)
        SynthesisResult.Failed("${e::class.simpleName}: ${e.message}")
    }

    private suspend fun post(client: HttpClient, request: SpeechRequest, format: SpeechAudioFormat, tag: String): SynthesisResult {
        val response = client.post(request.url) {
            request.headers.forEach { (name, value) -> header(name, value) }
            header(HttpHeaders.Accept, "audio/mpeg")
            contentType(ContentType.Application.Json)
            setBody(request.body)
        }
        if (!response.status.isSuccess()) {
            val detail = response.bodyAsText().take(200)
            Logger.w("Speech synthesis answered ${response.status.value}: $detail", tag = tag)
            return SynthesisResult.Failed("HTTP ${response.status.value}")
        }
        val bytes = response.readRawBytes()
        if (bytes.isEmpty()) return SynthesisResult.Failed("The answer had no audio")
        return SynthesisResult.Audio(bytes, format)
    }
}
