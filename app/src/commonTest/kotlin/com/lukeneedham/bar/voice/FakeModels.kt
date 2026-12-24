package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.models.ModelRepository
import com.lukeneedham.bar.voice.models.ModelsState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** A [ModelRepository] in memory, starting with the built-in entries only. */
internal class FakeModels(initial: ModelsState = ModelsState()) : ModelRepository {
    private val saved = MutableStateFlow(initial.normalized())
    override val state: Flow<ModelsState> = saved

    var value: ModelsState
        get() = saved.value
        set(next) {
            saved.value = next.normalized()
        }

    override suspend fun save(state: ModelsState) {
        saved.value = state.normalized()
    }
}
