package com.lukeneedham.bar.voice.models

import com.lukeneedham.bar.voice.whisper.SpeechEngine
import com.lukeneedham.bar.voice.whisper.WhisperProfile
import com.lukeneedham.bar.voice.whisper.WhisperProvider
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** What the import of the old model settings produces, case by case. */
class ModelImportTest {

    private val builtInAccounts = listOf(BuiltInModels.recognizerAccountId, BuiltInModels.voiceAccountId)
    private val builtInModels = listOf(BuiltInModels.recognizerModelId, BuiltInModels.voiceModelId)

    @Test
    fun emptySettingsGiveOnlyTheBuiltInEntries() {
        val state = ModelImport.from(LegacyModelSettings())
        assertEquals(builtInAccounts, state.accounts.map { it.id })
        assertEquals(builtInModels, state.models.map { it.id })
        assertEquals(BuiltInModels.recognizerModelId, state.activeSpeechId)
        assertNull(state.activeLanguageId)
        assertEquals(BuiltInModels.voiceModelId, state.activeVoiceId)
        assertNull(state.dictationSpeechId)
    }

    @Test
    fun blanksAndWhitespaceAreTheSameAsNothing() {
        val legacy = LegacyModelSettings(
            llmEndpoint = "   ",
            llmApiKey = " ",
            llmModel = "  ",
            groqProfile = WhisperProfile(baseUrl = " ", model = " ", apiKey = "  "),
            openAiProfile = WhisperProfile(apiKey = "\t"),
        )
        assertEquals(ModelImport.from(LegacyModelSettings()), ModelImport.from(legacy))
    }

    @Test
    fun onlyGroqGivesAGroqAccountAndASpeechModelThatIsActive() {
        val state = ModelImport.from(
            LegacyModelSettings(
                whisperProvider = WhisperProvider.Groq,
                groqProfile = WhisperProfile(baseUrl = " http://groq.example/v1 ", model = " my-whisper ", apiKey = " gk "),
            ),
        )
        assertEquals(builtInAccounts + ModelImport.groqAccountId, state.accounts.map { it.id })
        assertEquals(ModelAccount(ModelImport.groqAccountId, "Groq", ProviderKind.Groq, "http://groq.example/v1", "gk"), state.account(ModelImport.groqAccountId))
        val model = state.model(ModelImport.groqSpeechId)
        assertEquals(ModelJob.SpeechToText, model?.job)
        assertEquals(ModelImport.groqAccountId, model?.accountId)
        assertEquals("my-whisper", model?.modelName)
        assertEquals(ModelImport.groqSpeechId, state.activeSpeechId)
        assertNull(state.dictationSpeechId)
        assertNull(state.activeLanguageId)
    }

    @Test
    fun onlyOpenAiGivesAnOpenAiAccountWithTheDefaultAddressAndModel() {
        val state = ModelImport.from(
            LegacyModelSettings(whisperProvider = WhisperProvider.OpenAi, openAiProfile = WhisperProfile(apiKey = "ok")),
        )
        assertEquals(builtInAccounts + ModelImport.openAiAccountId, state.accounts.map { it.id })
        assertEquals("", state.account(ModelImport.openAiAccountId)?.baseUrl)
        assertEquals("", state.model(ModelImport.openAiSpeechId)?.modelName)
        assertEquals(ModelImport.openAiSpeechId, state.activeSpeechId)
    }

    @Test
    fun bothServicesGiveTwoAccountsAndTheSelectedOneIsActive() {
        val legacy = LegacyModelSettings(
            whisperProvider = WhisperProvider.OpenAi,
            groqProfile = WhisperProfile(apiKey = "gk"),
            openAiProfile = WhisperProfile(apiKey = "ok", model = "whisper-1"),
        )
        val state = ModelImport.from(legacy)
        assertEquals(builtInAccounts + listOf(ModelImport.groqAccountId, ModelImport.openAiAccountId), state.accounts.map { it.id })
        assertEquals(listOf(ModelImport.groqSpeechId, ModelImport.openAiSpeechId), state.modelsFor(ModelJob.SpeechToText).map { it.id }.filter { it in listOf(ModelImport.groqSpeechId, ModelImport.openAiSpeechId) })
        assertEquals(ModelImport.openAiSpeechId, state.activeSpeechId)
        assertEquals("whisper-1", state.model(ModelImport.openAiSpeechId)?.modelName)
        // The other one keeps its settings, only not in use
        assertEquals("gk", state.account(ModelImport.groqAccountId)?.apiKey)
        assertEquals(ModelImport.groqSpeechId, ModelImport.groqSpeechId.takeIf { state.model(it) != null })
    }

    @Test
    fun theOldSingleProfileInstallIsAnOpenAiProfileWhenItsAddressNamedOpenAi() {
        // DataStoreLegacySettingsSource turns the first builds' whisper_* keys into this
        val legacy = LegacyModelSettings(
            whisperProvider = WhisperProvider.OpenAi,
            openAiProfile = WhisperProfile(baseUrl = "https://api.openai.com/v1", model = "whisper-1", apiKey = "old"),
        )
        val state = ModelImport.from(legacy)
        val account = state.account(ModelImport.openAiAccountId)
        assertEquals("https://api.openai.com/v1", account?.baseUrl)
        assertEquals("old", account?.apiKey)
        assertEquals("whisper-1", state.model(ModelImport.openAiSpeechId)?.modelName)
        assertEquals(ModelImport.openAiSpeechId, state.activeSpeechId)
    }

    @Test
    fun aCustomLanguageEndpointGivesACustomAccountWithTheEndpointAsItsAddress() {
        val state = ModelImport.from(
            LegacyModelSettings(llmEndpoint = " http://localhost:11434/v1/chat/completions ", llmApiKey = "", llmModel = " llama3 "),
        )
        val account = state.account(ModelImport.languageAccountId)
        assertEquals(ProviderKind.Custom, account?.provider)
        assertEquals("http://localhost:11434/v1/chat/completions", account?.baseUrl)
        assertEquals("", account?.apiKey)
        val model = state.model(ModelImport.languageModelId)
        assertEquals(ModelJob.LanguageModel, model?.job)
        assertEquals("llama3", model?.modelName)
        assertEquals("llama3", model?.name)
        assertEquals(ModelImport.languageModelId, state.activeLanguageId)
        assertEquals(BuiltInModels.recognizerModelId, state.activeSpeechId)
        // And it resolves to the endpoint that was saved
        assertEquals("http://localhost:11434/v1/chat/completions", ModelResolver.language(state)?.url)
    }

    @Test
    fun aGroqKeyWithAnOpenAiLanguageModelGivesTwoAccounts() {
        val state = ModelImport.from(
            LegacyModelSettings(
                groqProfile = WhisperProfile(apiKey = "gk"),
                llmEndpoint = "https://api.openai.com/v1/chat/completions",
                llmApiKey = "ok",
                llmModel = "gpt-4o-mini",
            ),
        )
        assertEquals(builtInAccounts + listOf(ModelImport.groqAccountId, ModelImport.languageAccountId), state.accounts.map { it.id })
        val account = state.account(ModelImport.languageAccountId)
        assertEquals(ProviderKind.OpenAi, account?.provider)
        assertEquals("", account?.baseUrl)
        assertEquals("ok", account?.apiKey)
        assertEquals(ModelImport.groqSpeechId, state.activeSpeechId)
        assertEquals(ModelImport.languageModelId, state.activeLanguageId)
        assertEquals("https://api.openai.com/v1/chat/completions", ModelResolver.language(state)?.url)
    }

    @Test
    fun theSameServiceAndKeyIsOneAccountForSpeechAndLanguage() {
        val state = ModelImport.from(
            LegacyModelSettings(
                whisperProvider = WhisperProvider.OpenAi,
                openAiProfile = WhisperProfile(apiKey = "ok"),
                llmEndpoint = "https://api.openai.com/v1/chat/completions",
                llmApiKey = "ok",
                llmModel = "gpt-4o-mini",
            ),
        )
        assertEquals(builtInAccounts + ModelImport.openAiAccountId, state.accounts.map { it.id })
        assertEquals(ModelImport.openAiAccountId, state.model(ModelImport.languageModelId)?.accountId)
    }

    @Test
    fun aGroqLanguageEndpointIsAGroqAccount() {
        val state = ModelImport.from(
            LegacyModelSettings(llmEndpoint = "https://api.groq.com/openai/v1/chat/completions", llmApiKey = "gk", llmModel = "llama-3.3-70b-versatile"),
        )
        assertEquals(ProviderKind.Groq, state.account(ModelImport.languageAccountId)?.provider)
    }

    @Test
    fun theEnginesOfCommandAndDictateAreKept() {
        val keys = LegacyModelSettings(whisperProvider = WhisperProvider.Groq, groqProfile = WhisperProfile(apiKey = "gk"))
        // Command on the phone, Dictate on the service: the phone is active, Dictate has its own
        val commandOnPhone = ModelImport.from(keys.copy(commandEngine = SpeechEngine.Phone, dictateEngine = SpeechEngine.Whisper))
        assertEquals(BuiltInModels.recognizerModelId, commandOnPhone.activeSpeechId)
        assertEquals(ModelImport.groqSpeechId, commandOnPhone.dictationSpeechId)
        // The other way round
        val dictateOnPhone = ModelImport.from(keys.copy(commandEngine = SpeechEngine.Whisper, dictateEngine = SpeechEngine.Phone))
        assertEquals(ModelImport.groqSpeechId, dictateOnPhone.activeSpeechId)
        assertEquals(BuiltInModels.recognizerModelId, dictateOnPhone.dictationSpeechId)
        // Both on the phone: the service model is kept, not in use
        val bothOnPhone = ModelImport.from(keys.copy(commandEngine = SpeechEngine.Phone, dictateEngine = SpeechEngine.Phone))
        assertEquals(BuiltInModels.recognizerModelId, bothOnPhone.activeSpeechId)
        assertNull(bothOnPhone.dictationSpeechId)
        assertEquals(ModelImport.groqAccountId, bothOnPhone.model(ModelImport.groqSpeechId)?.accountId)
    }

    @Test
    fun aSelectedServiceWithNoKeyMeansThePhoneAsItDidBefore() {
        // Groq is selected but only OpenAI has a key: the old app used the phone's recognizer
        val state = ModelImport.from(
            LegacyModelSettings(whisperProvider = WhisperProvider.Groq, openAiProfile = WhisperProfile(apiKey = "ok")),
        )
        assertEquals(BuiltInModels.recognizerModelId, state.activeSpeechId)
        assertEquals(ModelImport.openAiSpeechId, state.model(ModelImport.openAiSpeechId)?.id)
    }
}
