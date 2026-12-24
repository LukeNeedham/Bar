package com.lukeneedham.bar.voice.models.ui

import com.lukeneedham.bar.voice.models.BuiltInModels
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ModelsState

/** Turns the saved state into what the models page shows. */
object ModelsMapper {
    fun toUiState(state: ModelsState): ModelsUiState = ModelsUiState(
        accounts = state.accounts.map { account ->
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
        activeSpeech = state.model(state.activeSpeechId)?.name,
        activeLanguage = state.model(state.activeLanguageId)?.name,
        activeVoice = state.model(state.activeVoiceId)?.name,
        speechModels = state.modelsFor(ModelJob.SpeechToText).map { ChoiceItem(it.id, it.name) },
        dictationModelId = state.dictationSpeechId,
    )
}
