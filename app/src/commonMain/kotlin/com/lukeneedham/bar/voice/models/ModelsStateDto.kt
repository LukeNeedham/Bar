package com.lukeneedham.bar.voice.models

import kotlinx.serialization.Serializable

/** The stored form of [ModelsState]. */
@Serializable
data class ModelsStateDto(
    val version: Int? = null,
    val accounts: List<AccountDto>? = null,
    val models: List<ModelDto>? = null,
    val activeSpeechId: String? = null,
    val activeLanguageId: String? = null,
    val activeVoiceId: String? = null,
    val dictationSpeechId: String? = null,
)
