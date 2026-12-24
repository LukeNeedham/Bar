package com.lukeneedham.bar.voice.models.ui

import com.lukeneedham.bar.voice.models.BuiltInModels
import com.lukeneedham.bar.voice.models.ModelAccount
import com.lukeneedham.bar.voice.models.ModelEntry
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ModelsState
import com.lukeneedham.bar.voice.models.ProviderKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ModelsMapperTest {
    private val state = ModelsState()
        .withAccount(ModelAccount("openai", "OpenAI", ProviderKind.OpenAi, apiKey = "k"))
        .withAccount(ModelAccount("eleven", "ElevenLabs", ProviderKind.ElevenLabs))
        .withModel(ModelEntry("natural", "Natural voice", ModelJob.Voice, "openai"))
        .withActive(ModelJob.Voice, "natural")
        .normalized()

    private fun choice(state: ModelsState, job: ModelJob) = ModelsMapper.toUiState(state).jobs.first { it.job == job }

    @Test
    fun aUseCaseOffersThePhonesOwnFirstThenSavedModelsThenEveryAccountThatCanDoIt() {
        val voice = choice(state, ModelJob.Voice)
        assertEquals(
            listOf(BuiltInModels.voiceModelId, "natural", JobOptions.autoId("eleven", ModelJob.Voice)),
            voice.options.map { it.id },
        )
        assertEquals("natural", voice.activeId)
    }

    @Test
    fun anAccountWithoutTheJobIsNotOfferedForIt() {
        val language = choice(state, ModelJob.LanguageModel)
        assertEquals(listOf(JobOptions.autoId("openai", ModelJob.LanguageModel)), language.options.map { it.id })
        assertNull(language.activeId)
        val speech = choice(state, ModelJob.SpeechToText)
        assertEquals(listOf(BuiltInModels.recognizerModelId, JobOptions.autoId("openai", ModelJob.SpeechToText)), speech.options.map { it.id })
        assertEquals(BuiltInModels.recognizerModelId, speech.activeId)
    }

    @Test
    fun anOptionSaysWhyItCannotWorkYet() {
        val voice = choice(state, ModelJob.Voice).options
        assertEquals(ModelStatus.Ready, voice.first { it.id == "natural" }.status)
        assertEquals(ModelStatus.KeyMissing, voice.first { it.accountId == "eleven" }.status)
    }

    @Test
    fun choosingAnAccountMakesItsModelOnce() {
        val id = JobOptions.autoId("eleven", ModelJob.Voice)
        val made = JobOptions.withOption(state, ModelJob.Voice, id)!!
        val model = made.model(id)
        assertNotNull(model)
        assertEquals(ModelJob.Voice, model.job)
        assertEquals("eleven", model.accountId)
        assertEquals("ElevenLabs", model.name)
        // Made, it is a saved option and no other is offered for the account
        assertEquals(1, JobOptions.of(made, ModelJob.Voice).count { it.accountId == "eleven" })
        assertTrue(JobOptions.of(made, ModelJob.Voice).first { it.id == id }.exists)
        assertEquals(made, JobOptions.withOption(made, ModelJob.Voice, id))
        assertNull(JobOptions.withOption(state, ModelJob.Voice, "nothing"))
    }

    @Test
    fun theFirstLanguageModelMadeIsInUse() {
        val id = JobOptions.autoId("openai", ModelJob.LanguageModel)
        val made = JobOptions.withOption(ModelsState().withAccount(ModelAccount("openai", "OpenAI", ProviderKind.OpenAi, apiKey = "k")), ModelJob.LanguageModel, id)!!
        assertEquals(id, made.activeLanguageId)
    }

    @Test
    fun theAccountsAreOnlyTheOnesThatNeedCredentials() {
        assertEquals(listOf("openai", "eleven"), ModelsMapper.toUiState(state).accounts.map { it.id })
    }
}
