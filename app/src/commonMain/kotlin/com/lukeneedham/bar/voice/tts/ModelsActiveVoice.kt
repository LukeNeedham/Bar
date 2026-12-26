package com.lukeneedham.bar.voice.tts

import com.lukeneedham.bar.voice.models.ModelRepository
import com.lukeneedham.bar.voice.models.ModelResolver

/** The active model of the voice job, with the key of its account: the cloud voice, or null for the phone's own. */
class ModelsActiveVoice(private val repository: ModelRepository) : ActiveVoice {
    override suspend fun current(): VoiceSelection? = ModelResolver.voice(repository.load())
}
