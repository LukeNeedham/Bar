package com.lukeneedham.bar.voice.models.ui

import com.lukeneedham.bar.voice.models.ModelJob

/** A use case with every model that can do it, and the one in use ([activeId], null when none is). */
data class JobChoice(
    val job: ModelJob,
    val options: List<ChoiceItem>,
    val activeId: String?,
)
