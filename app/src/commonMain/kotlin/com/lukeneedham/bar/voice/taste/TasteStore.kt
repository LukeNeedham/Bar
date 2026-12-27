package com.lukeneedham.bar.voice.taste

interface TasteStore {
    /** What was saved, or an empty [MusicTaste] when there is nothing (or it cannot be read). */
    suspend fun load(): MusicTaste

    suspend fun save(taste: MusicTaste)
}
