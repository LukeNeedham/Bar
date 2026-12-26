package com.lukeneedham.bar.voice.models.ui

/**
 * One thing that can do a use case: a saved model, or an account that offers the job and has no model for it yet ([exists] is false; choosing it
 * makes the model, with the provider's defaults). The built-in ones are the phone's own.
 */
data class JobOption(
    val id: String,
    val name: String,
    val accountId: String,
    val status: ModelStatus,
    val isBuiltIn: Boolean,
    val exists: Boolean,
)
