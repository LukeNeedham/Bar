package com.lukeneedham.bar.voice.models

import kotlinx.serialization.Serializable

/** One stored account. Every property is nullable: a file from another build, or a damaged one, never crashes the app. */
@Serializable
data class AccountDto(
    val id: String? = null,
    val name: String? = null,
    val provider: String? = null,
    val baseUrl: String? = null,
    val apiKey: String? = null,
)
