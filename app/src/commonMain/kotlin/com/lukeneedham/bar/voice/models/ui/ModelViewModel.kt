package com.lukeneedham.bar.voice.models.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.model_sample_default_text
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ModelRepository
import com.lukeneedham.bar.voice.models.ModelResolver
import com.lukeneedham.bar.voice.models.ModelsState
import com.lukeneedham.bar.voice.tts.AudioClipPlayer
import com.lukeneedham.bar.voice.tts.SpeechSynthesizer
import com.lukeneedham.bar.voice.tts.SynthesisResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/** The settings of the model [modelId]: its model name and, for a voice, the voice and a sample. Nothing is saved until Save. */
class ModelViewModel(
    private val modelId: String,
    private val repository: ModelRepository,
    private val synthesizer: SpeechSynthesizer,
    private val player: AudioClipPlayer,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ModelUiState())
    val uiState: StateFlow<ModelUiState> = _uiState.asStateFlow()

    private val _events = Channel<ModelEvent>(Channel.BUFFERED)
    val events: Flow<ModelEvent> = _events.receiveAsFlow()

    private var saved = ModelsState()
    private var sampleJob: Job? = null

    init {
        viewModelScope.launch {
            saved = repository.load()
            val model = saved.model(modelId)
            if (model == null) {
                _events.send(ModelEvent.Done)
                return@launch
            }
            val provider = saved.account(model.accountId)?.provider
            _uiState.value = ModelUiState(
                isLoaded = true,
                title = model.name,
                job = model.job,
                modelName = model.modelName,
                defaultModelName = provider?.defaultModel(model.job).orEmpty(),
                voiceName = model.voiceName,
                defaultVoiceName = provider?.defaultVoice.orEmpty(),
            )
        }
    }

    fun onModelNameChange(modelName: String) {
        _uiState.value = _uiState.value.copy(modelName = modelName)
    }

    fun onVoiceNameChange(voiceName: String) {
        _uiState.value = _uiState.value.copy(voiceName = voiceName)
    }

    fun onSampleTextChange(text: String) {
        _uiState.value = _uiState.value.copy(sampleText = text)
    }

    /** Speaks the sample with the voice as it is in the form, not saved yet; while it plays, cuts it off. */
    fun onSample() {
        if (sampleJob?.isActive == true) {
            stopSample()
            return
        }
        val form = _uiState.value
        val model = saved.model(modelId)
        val account = model?.let { saved.account(it.accountId) }
        val selection = if (model == null || account == null) {
            null
        } else {
            ModelResolver.voiceOf(account, model.copy(modelName = form.modelName, voiceName = form.voiceName))
        }
        if (form.job != ModelJob.Voice || selection == null) {
            _uiState.value = form.copy(samplePhase = SamplePhase.NotAvailable, sampleError = "")
            return
        }
        _uiState.value = form.copy(samplePhase = SamplePhase.Playing, sampleError = "")
        sampleJob = viewModelScope.launch {
            var failure: String? = null
            try {
                val text = form.sampleText.trim().ifEmpty { getString(Res.string.model_sample_default_text) }
                when (val result = synthesizer.synthesize(text, selection)) {
                    is SynthesisResult.Audio -> if (!player.play(result)) failure = "The clip could not be played"
                    is SynthesisResult.Failed -> failure = result.reason
                }
            } finally {
                val reason = failure
                _uiState.value = if (reason == null) {
                    _uiState.value.copy(samplePhase = SamplePhase.Idle)
                } else {
                    _uiState.value.copy(samplePhase = SamplePhase.Failed, sampleError = reason)
                }
            }
        }
    }

    override fun onCleared() {
        stopSample()
    }

    private fun stopSample() {
        sampleJob?.cancel()
        sampleJob = null
        player.stop()
    }

    fun onSave() {
        val form = _uiState.value
        viewModelScope.launch {
            val latest = repository.load()
            val model = latest.model(modelId)
            if (model != null) {
                repository.save(
                    latest.withModel(
                        model.copy(
                            modelName = form.modelName.trim(),
                            voiceName = if (model.job == ModelJob.Voice) form.voiceName.trim() else "",
                        ),
                    ),
                )
            }
            _events.send(ModelEvent.Done)
        }
    }
}
