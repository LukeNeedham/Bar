package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.bike.BuilderStep
import com.lukeneedham.bar.voice.bike.BuilderToken

/** The command being built on the test page: what was added so far, what the book allows next, and the text typed for a free part. */
data class CommandBuilderUiState(
    val tokens: List<BuilderToken> = emptyList(),
    val step: BuilderStep = BuilderStep(),
    val slotText: String = "",
)
