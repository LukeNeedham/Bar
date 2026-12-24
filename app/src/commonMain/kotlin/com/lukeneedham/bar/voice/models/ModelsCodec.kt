package com.lukeneedham.bar.voice.models

import com.lukeneedham.common.logger.Logger
import kotlinx.serialization.json.Json

/**
 * Turns the models state into the JSON that is stored, and back. Never throws: text that cannot be read is null, a stored provider or job
 * that this build does not know drops that one item (and is logged), and unknown fields are ignored.
 */
object ModelsCodec {
    private const val version = 1
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }

    fun encode(state: ModelsState): String = json.encodeToString(
        ModelsStateDto.serializer(),
        ModelsStateDto(
            version = version,
            accounts = state.accounts.map { AccountDto(it.id, it.name, it.provider.name, it.baseUrl, it.apiKey) },
            models = state.models.map { ModelDto(it.id, it.name, it.job.name, it.accountId, it.modelName, it.voiceName) },
            activeSpeechId = state.activeSpeechId,
            activeLanguageId = state.activeLanguageId,
            activeVoiceId = state.activeVoiceId,
            dictationSpeechId = state.dictationSpeechId,
        ),
    )

    /** The state in [text], normalized; null when there is none or it cannot be read. */
    fun decode(text: String?): ModelsState? {
        if (text.isNullOrBlank()) return null
        val dto = try {
            json.decodeFromString(ModelsStateDto.serializer(), text)
        } catch (e: Exception) {
            Logger.e("Could not read the models", e, tag = "Models")
            return null
        }
        return ModelsState(
            accounts = dto.accounts.orEmpty().mapNotNull { toAccount(it) },
            models = dto.models.orEmpty().mapNotNull { toModel(it) },
            activeSpeechId = dto.activeSpeechId,
            activeLanguageId = dto.activeLanguageId,
            activeVoiceId = dto.activeVoiceId,
            dictationSpeechId = dto.dictationSpeechId,
        ).normalized()
    }

    private fun toAccount(dto: AccountDto): ModelAccount? {
        val id = dto.id?.takeIf { it.isNotBlank() } ?: return null
        val provider = ProviderKind.entries.firstOrNull { it.name == dto.provider }
        if (provider == null) {
            Logger.w("An account with the unknown provider ${dto.provider} was dropped", tag = "Models")
            return null
        }
        return ModelAccount(id, dto.name.orEmpty(), provider, dto.baseUrl.orEmpty(), dto.apiKey.orEmpty())
    }

    private fun toModel(dto: ModelDto): ModelEntry? {
        val id = dto.id?.takeIf { it.isNotBlank() } ?: return null
        val job = ModelJob.entries.firstOrNull { it.name == dto.job }
        if (job == null) {
            Logger.w("A model with the unknown job ${dto.job} was dropped", tag = "Models")
            return null
        }
        return ModelEntry(id, dto.name.orEmpty(), job, dto.accountId.orEmpty(), dto.modelName.orEmpty(), dto.voiceName.orEmpty())
    }
}
