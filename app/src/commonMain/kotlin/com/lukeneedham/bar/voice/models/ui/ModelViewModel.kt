package com.lukeneedham.bar.voice.models.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.voice.models.ModelEntry
import com.lukeneedham.bar.voice.models.ModelIds
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ModelRepository
import com.lukeneedham.bar.voice.models.ModelsState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** Adds, edits or deletes one model. [modelId] is null for a new one. Nothing is saved until Save. */
class ModelViewModel(
    private val modelId: String?,
    private val repository: ModelRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ModelUiState())
    val uiState: StateFlow<ModelUiState> = _uiState.asStateFlow()

    private val _events = Channel<ModelEvent>(Channel.BUFFERED)
    val events: Flow<ModelEvent> = _events.receiveAsFlow()

    private var saved = ModelsState()

    init {
        viewModelScope.launch {
            var isFirst = true
            // Followed after the first read, so an account added from this page (see ModelPage) shows in the list when it returns
            repository.state.collect { latest ->
                saved = latest
                val current = _uiState.value
                _uiState.value = when {
                    !isFirst -> form(current.job, current.accountId, current.name, current.modelName, current.voiceName, current.isNew)
                    latest.model(modelId) != null -> latest.model(modelId)!!.let { form(it.job, it.accountId, it.name, it.modelName, it.voiceName, isNew = false) }
                    else -> form(ModelJob.SpeechToText, accountId = null, name = "", modelName = "", voiceName = "", isNew = true)
                }
                isFirst = false
            }
        }
    }

    fun onNameChange(name: String) = update(_uiState.value.copy(name = name))

    /** A new job lists its own accounts; the account and the model name are picked again. */
    fun onJobChange(job: ModelJob) {
        val current = _uiState.value
        _uiState.value = form(job, accountId = null, name = current.name, modelName = "", voiceName = "", isNew = current.isNew)
    }

    fun onAccountChange(accountId: String) = update(_uiState.value.copy(accountId = accountId))

    fun onModelNameChange(modelName: String) = update(_uiState.value.copy(modelName = modelName))

    fun onVoiceNameChange(voiceName: String) = update(_uiState.value.copy(voiceName = voiceName))

    fun onSave() {
        val form = _uiState.value
        val account = form.accountId ?: return
        if (!form.canSave) return
        viewModelScope.launch {
            val latest = repository.load()
            val id = modelId ?: ModelIds.newId("model")
            repository.save(
                latest.withModel(
                    ModelEntry(
                        id = id,
                        name = form.name.trim(),
                        job = form.job,
                        accountId = account,
                        modelName = form.modelName.trim(),
                        voiceName = if (form.job == ModelJob.Voice) form.voiceName.trim() else "",
                    ),
                ),
            )
            _events.send(ModelEvent.Done)
        }
    }

    fun onDelete() {
        val id = modelId ?: return
        viewModelScope.launch {
            repository.save(repository.load().withoutModel(id))
            _events.send(ModelEvent.Done)
        }
    }

    private fun update(changed: ModelUiState) {
        val account = saved.account(changed.accountId)
        _uiState.value = changed.copy(
            defaultModelName = account?.provider?.defaultModel(changed.job).orEmpty(),
            defaultVoiceName = account?.provider?.defaultVoice.orEmpty(),
            canSave = changed.name.isNotBlank() && account != null,
        )
    }

    private fun form(job: ModelJob, accountId: String?, name: String, modelName: String, voiceName: String, isNew: Boolean): ModelUiState {
        // The built-in accounts have one model each, already there: a model of the user's is on an account with credentials
        val accounts = saved.accountsFor(job).filterNot { it.provider.isBuiltIn }
        val picked = accounts.firstOrNull { it.id == accountId } ?: accounts.firstOrNull()
        val base = ModelUiState(
            isLoaded = true,
            isNew = isNew,
            name = name,
            job = job,
            jobs = if (isNew) listOf(ModelJob.SpeechToText, ModelJob.LanguageModel, ModelJob.Voice) else listOf(job),
            accounts = accounts.map { ChoiceItem(it.id, it.name) },
            accountId = picked?.id,
            modelName = modelName,
            voiceName = voiceName,
        )
        val account = saved.account(base.accountId)
        return base.copy(
            defaultModelName = account?.provider?.defaultModel(job).orEmpty(),
            defaultVoiceName = account?.provider?.defaultVoice.orEmpty(),
            canSave = name.isNotBlank() && account != null,
        )
    }
}
