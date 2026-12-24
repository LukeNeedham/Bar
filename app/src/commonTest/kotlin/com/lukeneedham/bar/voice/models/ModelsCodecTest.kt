package com.lukeneedham.bar.voice.models

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ModelsCodecTest {

    private val state = ModelsState(
        accounts = BuiltInModels.accounts + ModelAccount("a", "Mine", ProviderKind.Custom, "http://h/v1", "k"),
        models = BuiltInModels.models + ModelEntry("m", "Chat", ModelJob.LanguageModel, "a", "llama", "v"),
        activeLanguageId = "m",
        dictationSpeechId = BuiltInModels.recognizerModelId,
    )

    @Test
    fun aStateSurvivesEncodingAndDecoding() {
        assertEquals(state.normalized(), ModelsCodec.decode(ModelsCodec.encode(state)))
    }

    @Test
    fun textThatCannotBeReadIsNull() {
        assertNull(ModelsCodec.decode(null))
        assertNull(ModelsCodec.decode(""))
        assertNull(ModelsCodec.decode("not json"))
    }

    @Test
    fun unknownFieldsAreIgnored() {
        val text = """{"version":9,"future":{"a":1},"accounts":[{"id":"a","name":"x","provider":"Groq","apiKey":"k","colour":"red"}]}"""
        val decoded = ModelsCodec.decode(text)
        assertEquals("k", decoded?.account("a")?.apiKey)
    }

    @Test
    fun anUnknownProviderOrJobDropsOnlyThatItem() {
        val text = """{"accounts":[{"id":"a","name":"x","provider":"FutureAi"},{"id":"b","name":"y","provider":"OpenAi"}],""" +
            """"models":[{"id":"m1","name":"n","job":"Teleport","accountId":"b"},{"id":"m2","name":"n","job":"LanguageModel","accountId":"b"}]}"""
        val decoded = ModelsCodec.decode(text)!!
        assertNull(decoded.account("a"))
        assertEquals("y", decoded.account("b")?.name)
        assertNull(decoded.model("m1"))
        assertEquals("m2", decoded.model("m2")?.id)
    }

    @Test
    fun theBuiltInEntriesComeBackAndABrokenActiveChoiceIsRepaired() {
        val decoded = ModelsCodec.decode("""{"activeSpeechId":"gone","activeLanguageId":"gone","dictationSpeechId":"gone"}""")!!
        assertTrue(BuiltInModels.recognizerModelId in decoded.models.map { it.id })
        assertTrue(BuiltInModels.voiceAccountId in decoded.accounts.map { it.id })
        assertEquals(BuiltInModels.recognizerModelId, decoded.activeSpeechId)
        assertNull(decoded.activeLanguageId)
        assertNull(decoded.dictationSpeechId)
    }
}
