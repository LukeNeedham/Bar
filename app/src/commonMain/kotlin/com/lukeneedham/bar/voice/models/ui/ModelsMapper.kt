package com.lukeneedham.bar.voice.models.ui

import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ModelsState

/** Turns the saved state into what the models page shows. */
object ModelsMapper {
    fun toUiState(state: ModelsState): ModelsUiState = ModelsUiState(
        // The phone's own recognizer and voice need no credentials: they are choices of a use case, not accounts the user sets up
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
        jobs = ModelJob.entries.map { job -> JobChoice(job, JobOptions.of(state, job), state.activeId(job)) },
        speechModels = JobOptions.of(state, ModelJob.SpeechToText).map { ChoiceItem(it.id, it.name) },
        dictationModelId = state.dictationSpeechId,
    )
}
