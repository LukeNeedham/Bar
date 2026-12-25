package com.lukeneedham.bar.voice.bike

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The text that Bike Mode would speak, when it is the bar's Command that says it: the bar is always silent, so the words are
 * written in the middle of the bar instead. One caption at a time, and a newer one replaces the older. It goes by itself after
 * a time that depends on its length, or at once with [clear]. [scope] must be a main scope.
 */
class CaptionBoard(private val scope: CoroutineScope) {
    private val _text = MutableStateFlow<String?>(null)

    /** What the bar shows now, or null when nothing is to be shown. */
    val text: StateFlow<String?> = _text.asStateFlow()

    private var clearing: Job? = null

    fun show(text: String) {
        clearing?.cancel()
        _text.value = text
        clearing = scope.launch {
            delay(holdMillis(text))
            _text.value = null
        }
    }

    fun clear() {
        clearing?.cancel()
        clearing = null
        _text.value = null
    }

    companion object {
        private const val minHoldMillis = 3_000L
        private const val perCharacterMillis = 50L
        private const val maxHoldMillis = 8_000L

        /** How long a caption stays: long enough to read, which grows with its length, but never past [maxHoldMillis]. */
        fun holdMillis(text: String): Long = (minHoldMillis + text.length * perCharacterMillis).coerceAtMost(maxHoldMillis)
    }
}
