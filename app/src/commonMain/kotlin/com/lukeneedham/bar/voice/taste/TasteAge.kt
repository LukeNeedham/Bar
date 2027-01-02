package com.lukeneedham.bar.voice.taste

/** Decides when the lists are fetched again: about once a day, and a failed or refused fetch is only tried again after a while. */
class TasteAge {

    fun isStale(taste: MusicTaste, nowMs: Long): Boolean = when (taste.status) {
        TasteStatus.Ready -> nowMs - taste.fetchedAtMs >= maxAgeMs
        TasteStatus.Empty, TasteStatus.NeedsLogin -> nowMs - taste.attemptedAtMs >= retryAfterMs
    }

    companion object {
        /** A little under a day, so that a daily start of the app always finds them stale. */
        const val maxAgeMs = 20L * 60 * 60 * 1000

        /** Not at every listening when the fetch fails or the permission is missing. */
        const val retryAfterMs = 30L * 60 * 1000
    }
}
