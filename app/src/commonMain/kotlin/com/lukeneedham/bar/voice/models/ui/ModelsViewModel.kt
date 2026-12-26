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

/** The accounts, and the choice of what is used for each use case. Follows the saved state, so an edit shows when its page closes. */
class ModelsViewModel(private val repository: ModelRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ModelsUiState())
    val uiState: StateFlow<ModelsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.state.collect { _uiState.value = ModelsMapper.toUiState(it) }
        }
    }

    /** Makes the option [optionId] what [job] uses; an account that has no model for the job yet gets one, with the provider's defaults. */
    fun onSetActive(job: ModelJob, optionId: String) {
        viewModelScope.launch {
            val saved = repository.load()
            val withModel = JobOptions.withOption(saved, job, optionId) ?: return@launch
            repository.save(withModel.withActive(job, optionId))
        }
    }

    /** Dictate uses its own speech model, or, with an empty id, the active one. */
    fun onSetDictation(optionId: String) {
        viewModelScope.launch {
            val saved: ModelsState = repository.load()
            if (optionId.isEmpty() || optionId == saved.activeSpeechId) {
                repository.save(saved.copy(dictationSpeechId = null))
                return@launch
            }
            val withModel = JobOptions.withOption(saved, ModelJob.SpeechToText, optionId) ?: return@launch
            repository.save(withModel.copy(dictationSpeechId = optionId))
        }
    }
}
