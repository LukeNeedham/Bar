package com.lukeneedham.bar.voice.models.ui

data class ModelsUiState(
    val accounts: List<AccountItem> = emptyList(),
    val models: List<ModelItem> = emptyList(),
    /** The name of the active model of each job; null when there is none (only the language model can be). */
    val activeSpeech: String? = null,
    val activeLanguage: String? = null,
    val activeVoice: String? = null,
    /** The speech models, to choose the one that Dictate uses. */
    val speechModels: List<ChoiceItem> = emptyList(),
    /** The speech model that only Dictate uses, or null when it uses the active one. */
    val dictationModelId: String? = null,
)
