package com.lukeneedham.bar.voice.models

import com.lukeneedham.bar.voice.whisper.SpeechEngine
import com.lukeneedham.bar.voice.whisper.WhisperProfile
import com.lukeneedham.bar.voice.whisper.WhisperProvider

/**
 * Turns the old model settings into accounts and models, so that a user who updates keeps working with nothing to type again. Pure: the old
 * values are never changed, and the result is saved separately, once.
 *
 * - A speech service with a key (Groq, OpenAI) becomes an account with that key and address (empty: the default), and a speech model on it with
 *   the saved model name (empty: the default). A service with no key is not imported: it was not usable.
 * - A language model endpoint becomes a language model. An endpoint of api.openai.com or api.groq.com goes on an OpenAI or Groq account (the
 *   standard address); any other endpoint is a custom account with the endpoint as its address. The account is the one of the speech model when
 *   it is the same service with the same key (the same address, the default), so one key is entered once.
 * - Active speech model: the selected speech service, or the phone's recognizer when it has no model. Command and Dictate each had a choice of
 *   service or phone: Command's choice is the active speech model and, when Dictate's differs, it is [ModelsState.dictationSpeechId].
 * - The active language model is the imported one, if any. The voice is the phone's.
 */
object ModelImport {
    const val groqAccountId = "imported-groq"
    const val groqSpeechId = "imported-groq-speech"
    const val openAiAccountId = "imported-openai"
    const val openAiSpeechId = "imported-openai-speech"
    const val languageAccountId = "imported-language-account"
    const val languageModelId = "imported-language"

    fun from(legacy: LegacyModelSettings): ModelsState {
        var state = ModelsState()
        state = importSpeech(state, ProviderKind.Groq, legacy.groqProfile, groqAccountId, groqSpeechId, "Groq speech")
        state = importSpeech(state, ProviderKind.OpenAi, legacy.openAiProfile, openAiAccountId, openAiSpeechId, "OpenAI speech")
        state = importLanguage(state, legacy)

        val selected = when (legacy.whisperProvider) {
            WhisperProvider.Groq -> groqSpeechId
            WhisperProvider.OpenAi -> openAiSpeechId
            WhisperProvider.Custom -> null
        }?.takeIf { state.model(it) != null }
        fun choice(engine: SpeechEngine): String = if (engine == SpeechEngine.Phone) BuiltInModels.recognizerModelId else selected ?: BuiltInModels.recognizerModelId
        val command = choice(legacy.commandEngine)
        val dictate = choice(legacy.dictateEngine)
        return state.copy(
            activeSpeechId = command,
            dictationSpeechId = dictate.takeIf { it != command },
            activeLanguageId = languageModelId.takeIf { state.model(it) != null },
        ).normalized()
    }

    private fun importSpeech(state: ModelsState, provider: ProviderKind, profile: WhisperProfile, accountId: String, modelId: String, name: String): ModelsState {
        val key = profile.apiKey.trim()
        if (key.isEmpty()) return state
        return state
            .withAccount(ModelAccount(accountId, provider.displayName, provider, baseUrl = profile.baseUrl.trim(), apiKey = key))
            .withModel(ModelEntry(modelId, name, ModelJob.SpeechToText, accountId, modelName = profile.model.trim()))
    }

    private fun importLanguage(state: ModelsState, legacy: LegacyModelSettings): ModelsState {
        val endpoint = legacy.llmEndpoint.trim()
        if (endpoint.isEmpty()) return state
        val key = legacy.llmApiKey.trim()
        val provider = when {
            endpoint.contains("api.openai.com") -> ProviderKind.OpenAi
            endpoint.contains("api.groq.com") -> ProviderKind.Groq
            else -> ProviderKind.Custom
        }
        val shared = state.accounts.firstOrNull { it.provider == provider && provider != ProviderKind.Custom && it.baseUrl.isBlank() && it.apiKey == key }
        val account = shared ?: ModelAccount(
            id = languageAccountId,
            name = if (provider == ProviderKind.Custom) "Custom endpoint" else provider.displayName,
            provider = provider,
            baseUrl = if (provider == ProviderKind.Custom) endpoint else "",
            apiKey = key,
        )
        val model = legacy.llmModel.trim()
        return state
            .withAccount(account)
            .withModel(ModelEntry(languageModelId, model.ifEmpty { "Language model" }, ModelJob.LanguageModel, account.id, modelName = model))
    }
}
