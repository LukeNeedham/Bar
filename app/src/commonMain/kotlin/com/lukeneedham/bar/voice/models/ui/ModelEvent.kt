package com.lukeneedham.bar.voice.models.ui

sealed interface ModelEvent {
    /** The model was saved or deleted: the page closes. */
    data object Done : ModelEvent
}
