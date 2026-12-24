package com.lukeneedham.bar.voice.models.ui

data class ModelsUiState(
    val accounts: List<AccountItem> = emptyList(),
    /** Each use case with what can do it and the one in use. */
    val jobs: List<JobChoice> = emptyList(),
    /** The speech options, to choose the one that Dictate uses. */
    val speechModels: List<ChoiceItem> = emptyList(),
    /** The speech model that only Dictate uses, or null when it uses the active one. */
    val dictationModelId: String? = null,
)
