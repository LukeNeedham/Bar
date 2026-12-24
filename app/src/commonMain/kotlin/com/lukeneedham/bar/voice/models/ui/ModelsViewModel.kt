package com.lukeneedham.bar.voice.models.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ModelRepository
import com.lukeneedham.bar.voice.models.ModelsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** The list of accounts and models, and the choice of the active model of each job. Follows the saved state, so an edit shows when its page closes. */
class ModelsViewModel(private val repository: ModelRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ModelsUiState())
    val uiState: StateFlow<ModelsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.state.collect { _uiState.value = ModelsMapper.toUiState(it) }
        }
    }

    /** Makes [modelId] the active model of its job. */
    fun onSetActive(modelId: String) {
        viewModelScope.launch {
            val saved = repository.load()
            val model = saved.model(modelId) ?: return@launch
            repository.save(saved.withActive(model.job, model.id))
        }
    }

    /** Dictate uses its own speech model, or, with an empty id, the active one. */
    fun onSetDictation(modelId: String) {
        viewModelScope.launch {
            val saved: ModelsState = repository.load()
            val chosen = saved.model(modelId)?.takeIf { it.job == ModelJob.SpeechToText && it.id != saved.activeSpeechId }
            repository.save(saved.copy(dictationSpeechId = chosen?.id))
        }
    }
}
