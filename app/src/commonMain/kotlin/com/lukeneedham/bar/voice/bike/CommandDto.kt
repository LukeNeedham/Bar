package com.lukeneedham.bar.voice.bike

import kotlinx.serialization.Serializable

/**
 * One spoken command: the [say] phrases that trigger [action].
 * [dropSuffix] is removed from the end of a captured `{slot}`, [steps] and [variants] are for the volume commands.
 */
@Serializable
data class CommandDto(
    val action: CommandAction,
    val say: List<String>,
    val dropSuffix: List<String> = emptyList(),
    val steps: Int = 1,
    val variants: List<VariantDto> = emptyList(),
    /** Real words of this command that a speech engine should expect (see [SpeechHints]), not the odd spellings that the [say] phrases also accept. */
    val hints: List<String> = emptyList(),
)
