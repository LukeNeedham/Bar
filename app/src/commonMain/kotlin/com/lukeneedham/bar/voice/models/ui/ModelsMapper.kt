package com.lukeneedham.bar.voice.models.ui

import com.lukeneedham.bar.voice.models.BuiltInModels
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ModelsState

/** Turns the saved state into what the models page shows. */
object ModelsMapper {
    fun toUiState(state: ModelsState): ModelsUiState = ModelsUiState(
        // The phone's own recognizer and voice need no credentials: they are models, not accounts the user sets up
        accounts = state.accounts.filterNot { it.provider.isBuiltIn }.map { account ->
            AccountItem(
                id = account.id,
                name = account.name,
                provider = account.provider,
                status = when {
                    account.isKeyMissing -> AccountStatus.KeyMissing
                    account.isAddressMissing -> AccountStatus.AddressMissing
                    else -> AccountStatus.Ready
                },
                modelCount = state.models.count { it.accountId == account.id },
                isBuiltIn = account.provider.isBuiltIn,
            )
        },
        models = state.models.map { model ->
            val account = state.account(model.accountId)
            ModelItem(
                id = model.id,
                name = model.name,
                job = model.job,
                accountName = account?.name,
                modelName = if (account == null) model.modelName else model.effectiveModelName(account),
                isActive = state.activeId(model.job) == model.id,
                status = when {
                    account == null -> ModelStatus.AccountMissing
                    account.isKeyMissing -> ModelStatus.KeyMissing
                    account.isAddressMissing -> ModelStatus.AddressMissing
                    else -> ModelStatus.Ready
                },
                isBuiltIn = BuiltInModels.isBuiltIn(model.id),
            )
        },
        jobs = ModelJob.entries.map { job ->
            JobChoice(job, state.modelsFor(job).map { ChoiceItem(it.id, it.name) }, state.activeId(job))
        },
        speechModels = state.modelsFor(ModelJob.SpeechToText).map { ChoiceItem(it.id, it.name) },
        dictationModelId = state.dictationSpeechId,
    )
}
