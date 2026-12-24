package com.lukeneedham.bar.voice.models.ui

import com.lukeneedham.bar.voice.models.BuiltInModels
import com.lukeneedham.bar.voice.models.ModelAccount
import com.lukeneedham.bar.voice.models.ModelEntry
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ModelsState
import com.lukeneedham.bar.voice.models.ProviderKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ModelsMapperTest {
    private val state = ModelsState()
        .withAccount(ModelAccount("openai", "OpenAI", ProviderKind.OpenAi, apiKey = "k"))
        .withModel(ModelEntry("natural", "Natural voice", ModelJob.Voice, "openai"))
        .withModel(ModelEntry("chat", "Chat", ModelJob.LanguageModel, "openai"))
        .withActive(ModelJob.Voice, "natural")
        .normalized()

    private fun choice(state: ModelsState, job: ModelJob) = ModelsMapper.toUiState(state).jobs.first { it.job == job }

    @Test
    fun everyUseCaseListsItsModelsAndTheOneInUse() {
        val voice = choice(state, ModelJob.Voice)
        assertEquals(listOf(BuiltInModels.voiceModelId, "natural"), voice.options.map { it.id })
        assertEquals("natural", voice.activeId)
        val speech = choice(state, ModelJob.SpeechToText)
        assertEquals(listOf(BuiltInModels.recognizerModelId), speech.options.map { it.id })
        assertEquals(BuiltInModels.recognizerModelId, speech.activeId)
    }

    @Test
    fun theFirstLanguageModelIsInUseAndAUseCaseWithNoneShowsNone() {
        assertEquals("chat", choice(state, ModelJob.LanguageModel).activeId)
        assertNull(choice(ModelsState().normalized(), ModelJob.LanguageModel).activeId)
        assertEquals(emptyList<String>(), choice(ModelsState().normalized(), ModelJob.LanguageModel).options.map { it.id })
    }

    @Test
    fun theModelListKeepsEveryModelWithItsActiveMark() {
        val models = ModelsMapper.toUiState(state).models
        assertEquals(true, models.first { it.id == "natural" }.isActive)
        assertEquals(false, models.first { it.id == BuiltInModels.voiceModelId }.isActive)
    }

    @Test
    fun theAccountsAreOnlyTheOnesThatNeedCredentials() {
        assertEquals(listOf("openai"), ModelsMapper.toUiState(state).accounts.map { it.id })
    }
}
