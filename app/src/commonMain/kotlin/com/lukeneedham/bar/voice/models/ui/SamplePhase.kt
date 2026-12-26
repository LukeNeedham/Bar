package com.lukeneedham.bar.voice.models.ui

/** Where the voice sample of the model page is. */
enum class SamplePhase {
    Idle,

    /** The sample is being fetched or played. */
    Playing,

    /** The provider or the player failed: the reason is in the state. */
    Failed,

    /** The account has no key, or is not a cloud voice: nothing was sent. */
    NotAvailable,
}
