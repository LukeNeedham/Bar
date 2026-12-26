package com.lukeneedham.bar.voice.models

import com.lukeneedham.bar.voice.tts.VoiceSelection
import com.lukeneedham.bar.voice.whisper.SpeechChoice
import com.lukeneedham.bar.voice.whisper.SpeechUse
import com.lukeneedham.bar.voice.whisper.WhisperEndpoint

/** Finds what to call for the active model of each job. Pure. */
object ModelResolver {
    private const val chatPath = "/chat/completions"

    /** The speech models, as the voice test page offers them. */
    fun speechChoices(state: ModelsState): List<SpeechChoice> = state.modelsFor(ModelJob.SpeechToText).map { model ->
        SpeechChoice(model.id, model.name, isOnDevice = state.account(model.accountId)?.provider == ProviderKind.PhoneRecognizer || model.accountId == BuiltInModels.recognizerAccountId)
    }

    /** The speech model of [use]: Dictate may have one of its own. */
    fun speechIdOf(state: ModelsState, use: SpeechUse): String? =
        if (use == SpeechUse.Dictate) state.dictationSpeechId ?: state.activeSpeechId else state.activeSpeechId

    /** Where a recording goes for the speech model [modelId]; the phone's recognizer when it is that, or the model or its account is gone. */
    fun speechTarget(state: ModelsState, modelId: String?, language: String?): SpeechTarget {
        val model = state.model(modelId)
        val account = model?.let { state.account(it.accountId) }
        if (model == null || account == null || model.job != ModelJob.SpeechToText || account.provider == ProviderKind.PhoneRecognizer) {
            return SpeechTarget(endpoint = null, isReady = true)
        }
        val endpoint = WhisperEndpoint(
            provider = account.provider.speechProvider,
            baseUrl = account.effectiveBaseUrl,
            model = model.effectiveModelName(account),
            apiKey = account.apiKey.trim(),
            language = language?.trim()?.ifEmpty { null },
        )
        return SpeechTarget(endpoint, isReady = !account.isIncomplete, accountName = account.name)
    }

    /** The target of the active language model; null when there is none or it cannot work (no address, key or model name). */
    fun language(state: ModelsState): LlmTarget? {
        val model = state.model(state.activeLanguageId) ?: return null
        val account = state.account(model.accountId) ?: return null
        if (model.job != ModelJob.LanguageModel || ModelJob.LanguageModel !in account.provider.jobs || account.isIncomplete) return null
        val name = model.effectiveModelName(account)
        val base = account.effectiveBaseUrl
        if (name.isBlank() || base.isBlank()) return null
        val url = if (base.endsWith(chatPath)) base else base + chatPath
        return LlmTarget(url, account.apiKey.trim(), name)
    }

    /**
     * The cloud voice of the active voice model; null (the phone's own voice speaks) when it is the built-in voice, or the model or its account is
     * gone, or the account has no key. The blanks of the voice name and model name are left to the provider's defaults.
     */
    fun voice(state: ModelsState): VoiceSelection? {
        val model = state.model(state.activeVoiceId) ?: return null
        val account = state.account(model.accountId) ?: return null
        return voiceOf(account, model)
    }

    /** The cloud voice of [model] on [account] (the model page tries one that is not saved yet); null as for [voice]. */
    fun voiceOf(account: ModelAccount, model: ModelEntry): VoiceSelection? {
        val provider = account.provider.voiceProvider ?: return null
        if (model.job != ModelJob.Voice || account.isIncomplete) return null
        return VoiceSelection(
            provider = provider,
            baseUrl = account.effectiveBaseUrl,
            apiKey = account.apiKey.trim(),
            model = model.effectiveModelName(account),
            voice = model.voiceName.trim().ifEmpty { account.provider.defaultVoice },
        )
    }
}
