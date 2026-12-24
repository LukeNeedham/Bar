package com.lukeneedham.bar.voice.models.ui

import com.lukeneedham.bar.voice.models.ModelJob

/** A model as the list shows it. [accountName] is null when the account is gone. */
data class ModelItem(
    val id: String,
    val name: String,
    val job: ModelJob,
    val accountName: String?,
    /** The name sent to the provider; empty for a built-in model. */
    val modelName: String,
    val isActive: Boolean,
    val status: ModelStatus,
    val isBuiltIn: Boolean,
)
