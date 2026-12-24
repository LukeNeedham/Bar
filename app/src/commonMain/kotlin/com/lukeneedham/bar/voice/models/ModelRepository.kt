package com.lukeneedham.bar.voice.models

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/** Where the accounts, models and active choices are kept. */
interface ModelRepository {
    /** The saved state, normalized, again after every [save]. */
    val state: Flow<ModelsState>

    suspend fun save(state: ModelsState)

    suspend fun load(): ModelsState = state.first()
}
