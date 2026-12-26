package com.lukeneedham.bar.voice.models

import com.lukeneedham.bar.voice.whisper.SpeechUse
import com.lukeneedham.bar.voice.whisper.WhisperProvider
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ModelResolverTest {

    private val state = ModelsState(
        accounts = listOf(
            ModelAccount("groq", "Groq", ProviderKind.Groq, apiKey = " gk "),
            ModelAccount("openai", "OpenAI", ProviderKind.OpenAi),
            ModelAccount("custom", "Mine", ProviderKind.Custom, baseUrl = "http://host/v1/"),
            ModelAccount("empty", "Empty", ProviderKind.Custom),
        ),
        models = listOf(
            ModelEntry("groq-speech", "Fast", ModelJob.SpeechToText, "groq"),
            ModelEntry("openai-speech", "OpenAI", ModelJob.SpeechToText, "openai", modelName = " whisper-1 "),
            ModelEntry("custom-chat", "Chat", ModelJob.LanguageModel, "custom", modelName = "llama3"),
            ModelEntry("custom-speech", "Own", ModelJob.SpeechToText, "custom"),
            ModelEntry("openai-chat", "GPT", ModelJob.LanguageModel, "openai"),
            ModelEntry("no-name", "No name", ModelJob.LanguageModel, "custom"),
        ),
        activeSpeechId = "groq-speech",
        activeLanguageId = "custom-chat",
    ).normalized()

    @Test
    fun theActiveSpeechModelFillsInTheDefaultsOfItsProvider() {
        val target = ModelResolver.speechTarget(state, ModelResolver.speechIdOf(state, SpeechUse.Command), " ")
        val endpoint = target.endpoint!!
        assertEquals(WhisperProvider.Groq, endpoint.provider)
        assertEquals(WhisperProvider.Groq.defaultBaseUrl, endpoint.baseUrl)
        assertEquals(WhisperProvider.Groq.defaultModel, endpoint.model)
        assertEquals("gk", endpoint.apiKey)
        assertNull(endpoint.language)
        assertTrue(target.isReady)
    }

    @Test
    fun theLanguageAndAnOwnModelNameAreKept() {
        val endpoint = ModelResolver.speechTarget(state, "openai-speech", "de").endpoint!!
        assertEquals("whisper-1", endpoint.model)
        assertEquals("de", endpoint.language)
    }

    @Test
    fun anAccountWithoutItsKeyIsNotReady() {
        val target = ModelResolver.speechTarget(state, "openai-speech", null)
        assertFalse(target.isReady)
        assertEquals("OpenAI", target.accountName)
    }

    @Test
    fun aCustomAccountNeedsAnAddressButNoKey() {
        val own = ModelResolver.speechTarget(state, "custom-speech", null)
        assertTrue(own.isReady)
        assertEquals("http://host/v1", own.endpoint?.baseUrl)
        assertEquals(WhisperProvider.Custom, own.endpoint?.provider)
        assertEquals("whisper-1", own.endpoint?.model)
        val withoutAddress = state.withModel(ModelEntry("x", "X", ModelJob.SpeechToText, "empty"))
        assertFalse(ModelResolver.speechTarget(withoutAddress, "x", null).isReady)
    }

    @Test
    fun theBuiltInRecognizerAndAMissingModelAreOnDevice() {
        assertTrue(ModelResolver.speechTarget(state, BuiltInModels.recognizerModelId, null).isOnDevice)
        assertTrue(ModelResolver.speechTarget(state, "gone", null).isOnDevice)
        assertTrue(ModelResolver.speechTarget(state, null, null).isOnDevice)
    }

    @Test
    fun dictateHasItsOwnSpeechModelWhenOneIsSet() {
        assertEquals("groq-speech", ModelResolver.speechIdOf(state, SpeechUse.Dictate))
        val own = state.copy(dictationSpeechId = BuiltInModels.recognizerModelId)
        assertEquals(BuiltInModels.recognizerModelId, ModelResolver.speechIdOf(own, SpeechUse.Dictate))
        assertEquals("groq-speech", ModelResolver.speechIdOf(own, SpeechUse.Command))
    }

    @Test
    fun theChoicesOfTheTestPageAreTheSpeechModelsAndOnlyTheBuiltInOneIsOnDevice() {
        val choices = ModelResolver.speechChoices(state)
        assertEquals(setOf("groq-speech", "openai-speech", "custom-speech", BuiltInModels.recognizerModelId), choices.map { it.modelId }.toSet())
        assertEquals(listOf(BuiltInModels.recognizerModelId), choices.filter { it.isOnDevice }.map { it.modelId })
    }

    @Test
    fun theLanguageModelOfACustomAddressGetsTheChatPathAdded() {
        val target = ModelResolver.language(state)!!
        assertEquals("http://host/v1/chat/completions", target.url)
        assertEquals("llama3", target.model)
        assertEquals("", target.apiKey)
    }

    @Test
    fun anOpenAiLanguageModelWithNoKeyIsNotConfigured() {
        assertNull(ModelResolver.language(state.copy(activeLanguageId = "openai-chat")))
        val withKey = state.withAccount(ModelAccount("openai", "OpenAI", ProviderKind.OpenAi, apiKey = "ok")).copy(activeLanguageId = "openai-chat")
        val target = ModelResolver.language(withKey)!!
        assertEquals("https://api.openai.com/v1/chat/completions", target.url)
        assertEquals("gpt-4o-mini", target.model)
    }

    @Test
    fun noActiveLanguageModelOrNoModelNameIsNotConfigured() {
        assertNull(ModelResolver.language(state.copy(activeLanguageId = null)))
        assertNull(ModelResolver.language(state.copy(activeLanguageId = "no-name")))
    }

    @Test
    fun deletingAnAccountDeletesItsModelsAndRepairsTheActiveChoices() {
        val without = state.withoutAccount("groq")
        assertNull(without.model("groq-speech"))
        assertEquals(BuiltInModels.recognizerModelId, without.activeSpeechId)
        assertEquals("custom-chat", without.activeLanguageId)
        assertNull(state.withoutModel("custom-chat").activeLanguageId)
    }

    @Test
    fun theFirstLanguageModelAddedBecomesTheActiveOne() {
        val fresh = ModelsState().withModel(ModelEntry("m", "Chat", ModelJob.LanguageModel, "x"))
        assertEquals("m", fresh.activeLanguageId)
        assertEquals("m", fresh.withModel(ModelEntry("n", "Other", ModelJob.LanguageModel, "x")).activeLanguageId)
    }

    private val voices = ModelsState(
        accounts = listOf(
            ModelAccount("openai", "OpenAI", ProviderKind.OpenAi, apiKey = " sk "),
            ModelAccount("eleven", "Eleven", ProviderKind.ElevenLabs, apiKey = "xi"),
            ModelAccount("nokey", "No key", ProviderKind.ElevenLabs),
            ModelAccount("groq", "Groq", ProviderKind.Groq, apiKey = "gk"),
        ),
        models = listOf(
            ModelEntry("openai-voice", "Coral", ModelJob.Voice, "openai"),
            ModelEntry("eleven-voice", "Rachel", ModelJob.Voice, "eleven", modelName = "eleven_multilingual_v2", voiceName = " abc "),
            ModelEntry("nokey-voice", "Quiet", ModelJob.Voice, "nokey"),
            ModelEntry("groq-voice", "Wrong", ModelJob.Voice, "groq"),
            ModelEntry("openai-chat", "Chat", ModelJob.LanguageModel, "openai"),
        ),
    )

    @Test
    fun thePhonesOwnVoiceIsNoCloudVoice() {
        assertNull(ModelResolver.voice(voices))
    }

    @Test
    fun theActiveVoiceModelFillsInTheDefaultsOfItsProvider() {
        val selection = ModelResolver.voice(voices.withActive(ModelJob.Voice, "openai-voice"))!!
        assertEquals(com.lukeneedham.bar.voice.tts.VoiceProvider.OpenAi, selection.provider)
        assertEquals("https://api.openai.com/v1", selection.baseUrl)
        assertEquals("sk", selection.apiKey)
        assertEquals("gpt-4o-mini-tts", selection.model)
        assertEquals("coral", selection.voice)
    }

    @Test
    fun anElevenLabsVoiceKeepsItsModelAndVoiceId() {
        val selection = ModelResolver.voice(voices.withActive(ModelJob.Voice, "eleven-voice"))!!
        assertEquals(com.lukeneedham.bar.voice.tts.VoiceProvider.ElevenLabs, selection.provider)
        assertEquals("https://api.elevenlabs.io/v1", selection.baseUrl)
        assertEquals("eleven_multilingual_v2", selection.model)
        assertEquals("abc", selection.voice)
    }

    @Test
    fun aVoiceWithNoKeyOrNoVoiceJobFallsBackToThePhone() {
        assertNull(ModelResolver.voice(voices.withActive(ModelJob.Voice, "nokey-voice")))
        assertNull(ModelResolver.voice(voices.withActive(ModelJob.Voice, "groq-voice")))
        assertNull(ModelResolver.voice(voices.withActive(ModelJob.Voice, "openai-chat")))
        assertNull(ModelResolver.voice(voices.withActive(ModelJob.Voice, "gone")))
    }
}
