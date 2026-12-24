package com.lukeneedham.bar.voice.models.ui

data class ModelsUiState(
    val accounts: List<AccountItem> = emptyList(),
    val models: List<ModelItem> = emptyList(),
    /** Each use case with the models that can do it and the one in use. */
    val jobs: List<JobChoice> = emptyList(),
    /** The speech models, to choose the one that Dictate uses. */
    val speechModels: List<ChoiceItem> = emptyList(),
    /** The speech model that only Dictate uses, or null when it uses the active one. */
    val dictationModelId: String? = null,
)
