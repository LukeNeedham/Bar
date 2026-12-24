package com.lukeneedham.bar.voice.models.ui

sealed interface AccountEvent {
    /** The account was saved or deleted: the page closes. */
    data object Done : AccountEvent
}
