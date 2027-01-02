package com.lukeneedham.bar.voice.taste

/** The questions about the user's own music that Bar asks the music service. */
interface TasteApi {
    suspend fun topArtists(): TasteCall<List<String>>

    suspend fun topTracks(): TasteCall<List<TasteTrack>>

    suspend fun recentTracks(): TasteCall<List<TasteTrack>>

    /** Which of the track [uris] are in the user's library. */
    suspend fun savedAmong(uris: List<String>): TasteCall<Set<String>>
}
