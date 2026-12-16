package com.lukeneedham.bar.voice.bike

import kotlinx.serialization.Serializable

/** When one of [words] is heard anywhere in the phrase, the command's [steps] are replaced. */
@Serializable
data class VariantDto(
    val words: List<String>,
    val steps: Int,
)
