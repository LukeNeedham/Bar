package com.lukeneedham.bar.voice.bike

import kotlinx.serialization.Serializable

/**
 * One spoken command: the [say] phrases that trigger [action].
 * With [keepSaid] the whole text is the slot of the command, not only what follows the words, which are part of what is asked (the language model command).
 * [dropSuffix] is removed from the end of a captured `{slot}`, [steps] and [variants] are for the volume commands.
 */
@Serializable
data class CommandDto(
    val action: CommandAction,
    val say: List<String>,
    val dropSuffix: List<String> = emptyList(),
    val keepSaid: Boolean = false,
    val steps: Int = 1,
    val variants: List<VariantDto> = emptyList(),
)
