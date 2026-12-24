package com.lukeneedham.bar.voice.models

import kotlinx.serialization.Serializable

/** One stored model. */
@Serializable
data class ModelDto(
    val id: String? = null,
    val name: String? = null,
    val job: String? = null,
    val accountId: String? = null,
    val modelName: String? = null,
    val voiceName: String? = null,
)
