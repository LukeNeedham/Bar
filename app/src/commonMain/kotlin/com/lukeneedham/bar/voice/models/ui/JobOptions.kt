package com.lukeneedham.bar.voice.models.ui

import com.lukeneedham.bar.voice.models.ModelAccount
import com.lukeneedham.bar.voice.models.ModelEntry
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ModelsState

/** What can be chosen for a use case: the phone's own, the models that are saved, and every account that offers the job and has no model for it yet. */
object JobOptions {
    fun of(state: ModelsState, job: ModelJob): List<JobOption> {
        val models = state.modelsFor(job)
        val saved = models.map { model ->
            val account = state.account(model.accountId)
            JobOption(
                id = model.id,
                name = model.name,
                accountId = model.accountId,
                status = if (account == null) ModelStatus.AccountMissing else statusOf(account),
                isBuiltIn = account?.provider?.isBuiltIn == true,
                exists = true,
            )
        }
        val offered = state.accountsFor(job)
            .filterNot { it.provider.isBuiltIn }
            .filter { account -> models.none { it.accountId == account.id } }
            .map { account ->
                JobOption(autoId(account.id, job), account.name, account.id, statusOf(account), isBuiltIn = false, exists = false)
            }
        // The phone's own first: it needs nothing
        return saved.sortedByDescending { it.isBuiltIn } + offered
    }

    /** [state] with the model of the option [optionId] of [job], made (with the provider's defaults) when it does not exist yet; null when there is no such option. */
    fun withOption(state: ModelsState, job: ModelJob, optionId: String): ModelsState? {
        val option = of(state, job).firstOrNull { it.id == optionId } ?: return null
        return if (option.exists) state else state.withModel(ModelEntry(option.id, option.name, job, option.accountId))
    }

    /** The id of the model that choosing an account for [job] makes: the same every time. */
    fun autoId(accountId: String, job: ModelJob): String = "auto-$accountId-${job.name}"

    private fun statusOf(account: ModelAccount): ModelStatus = when {
        account.isKeyMissing -> ModelStatus.KeyMissing
        account.isAddressMissing -> ModelStatus.AddressMissing
        else -> ModelStatus.Ready
    }
}
