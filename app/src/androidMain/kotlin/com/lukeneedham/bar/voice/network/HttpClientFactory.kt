package com.lukeneedham.bar.voice.network

import com.lukeneedham.common.network.NetworkLogInterceptor
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object HttpClientFactory {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }

    fun create(): HttpClient = HttpClient(OkHttp) {
        install(ContentNegotiation) { json(json) }
        engine { addInterceptor(NetworkLogInterceptor()) }
    }
}
