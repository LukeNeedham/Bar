package com.lukeneedham.bar.contacts

import com.lukeneedham.bar.voice.bike.ChatApp
import kotlinx.coroutines.flow.Flow

/** Where the contacts that "message ..." opens a chat with are kept. */
interface ContactRepository {
    /** Every saved contact, in the order they were added. Emits again on every change. */
    val contacts: Flow<List<SavedContact>>

    /** Adds [contact], or replaces the one with the same number. */
    suspend fun save(contact: SavedContact)

    suspend fun setApp(number: String, app: ChatApp)

    suspend fun remove(number: String)
}
