package com.lukeneedham.bar.voice.models

/**
 * Everything the user set up: the accounts, the models and which model is active for each job. Use [normalized] before saving or using it:
 * it brings back a built-in entry that is missing and drops an active choice that points at nothing.
 */
data class ModelsState(
    val accounts: List<ModelAccount> = BuiltInModels.accounts,
    val models: List<ModelEntry> = BuiltInModels.models,
    val activeSpeechId: String? = BuiltInModels.recognizerModelId,
    val activeLanguageId: String? = null,
    val activeVoiceId: String? = BuiltInModels.voiceModelId,
    /**
     * A speech model of its own for Dictate, when it should not use [activeSpeechId]. This keeps what the old settings had: Command and Dictate
     * could each use the phone's recognizer or the service, and the user confirmed one active model per job, so this is the one exception.
     */
    val dictationSpeechId: String? = null,
) {
    fun account(id: String?): ModelAccount? = accounts.firstOrNull { it.id == id }

    fun model(id: String?): ModelEntry? = models.firstOrNull { it.id == id }

    fun modelsFor(job: ModelJob): List<ModelEntry> = models.filter { it.job == job }

    /** The accounts whose provider offers [job]. */
    fun accountsFor(job: ModelJob): List<ModelAccount> = accounts.filter { job in it.provider.jobs }

    fun activeId(job: ModelJob): String? = when (job) {
        ModelJob.SpeechToText -> activeSpeechId
        ModelJob.LanguageModel -> activeLanguageId
        ModelJob.Voice -> activeVoiceId
    }

    fun withActive(job: ModelJob, id: String?): ModelsState = when (job) {
        ModelJob.SpeechToText -> copy(activeSpeechId = id)
        ModelJob.LanguageModel -> copy(activeLanguageId = id)
        ModelJob.Voice -> copy(activeVoiceId = id)
    }

    /** Adds [account], or replaces the one with its id. */
    fun withAccount(account: ModelAccount): ModelsState =
        if (accounts.any { it.id == account.id }) copy(accounts = accounts.map { if (it.id == account.id) account else it }) else copy(accounts = accounts + account)

    /** Adds [model], or replaces the one with its id. The first language model becomes the active one. */
    fun withModel(model: ModelEntry): ModelsState {
        val saved = if (models.any { it.id == model.id }) copy(models = models.map { if (it.id == model.id) model else it }) else copy(models = models + model)
        return if (model.job == ModelJob.LanguageModel && saved.activeLanguageId == null) saved.copy(activeLanguageId = model.id) else saved
    }

    fun withoutModel(id: String): ModelsState = copy(models = models.filterNot { it.id == id }).normalized()

    /** Removes the account and the models that use it. */
    fun withoutAccount(id: String): ModelsState =
        copy(accounts = accounts.filterNot { it.id == id }, models = models.filterNot { it.accountId == id }).normalized()

    fun normalized(): ModelsState {
        val withAccounts = accounts + BuiltInModels.accounts.filter { built -> accounts.none { it.id == built.id } }
        val withModels = models + BuiltInModels.models.filter { built -> models.none { it.id == built.id } }
        val base = copy(accounts = withAccounts, models = withModels)
        fun valid(id: String?, job: ModelJob) = id?.takeIf { wanted -> base.models.any { it.id == wanted && it.job == job } }
        return base.copy(
            activeSpeechId = valid(activeSpeechId, ModelJob.SpeechToText) ?: BuiltInModels.recognizerModelId,
            activeLanguageId = valid(activeLanguageId, ModelJob.LanguageModel),
            activeVoiceId = valid(activeVoiceId, ModelJob.Voice) ?: BuiltInModels.voiceModelId,
            dictationSpeechId = valid(dictationSpeechId, ModelJob.SpeechToText),
        )
    }
}
