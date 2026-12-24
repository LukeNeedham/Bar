package com.lukeneedham.bar.voice.models

/**
 * One model the user can switch to: a name of their own, a [job], the account it is called through and the provider's own name for it.
 * An empty [modelName] is the provider's default. [voiceName] is for the voice job.
 */
data class ModelEntry(
    val id: String,
    val name: String,
    val job: ModelJob,
    val accountId: String,
    val modelName: String = "",
    val voiceName: String = "",
) {
    /** The name sent to the provider: the one typed, or the provider's default. */
    fun effectiveModelName(account: ModelAccount): String = modelName.trim().ifEmpty { account.provider.defaultModel(job) }
}
