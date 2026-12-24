package com.lukeneedham.bar.voice.models

/** The entries that need no credentials and are always there: they cannot be edited or deleted. */
object BuiltInModels {
    const val recognizerAccountId = "builtin-recognizer"
    const val recognizerModelId = "builtin-recognizer-model"
    const val voiceAccountId = "builtin-voice"
    const val voiceModelId = "builtin-voice-model"

    val accounts: List<ModelAccount> = listOf(
        ModelAccount(recognizerAccountId, "Phone", ProviderKind.PhoneRecognizer),
        ModelAccount(voiceAccountId, "Phone", ProviderKind.PhoneVoice),
    )

    val models: List<ModelEntry> = listOf(
        ModelEntry(recognizerModelId, "On-device recognizer", ModelJob.SpeechToText, recognizerAccountId),
        ModelEntry(voiceModelId, "On-device voice", ModelJob.Voice, voiceAccountId),
    )

    fun isBuiltIn(id: String): Boolean = id == recognizerAccountId || id == recognizerModelId || id == voiceAccountId || id == voiceModelId
}
