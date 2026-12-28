package com.lukeneedham.bar.contacts

import com.lukeneedham.bar.voice.bike.ChatApp
import kotlinx.coroutines.flow.Flow

/** Where the contacts that "message ..." opens a chat with are kept. */
interface ContactRepository {
    /** Every saved contact, in the order they were added. Emits again on every change. */
    val contacts: Flow<List<SavedContact>>

    /** Adds [contact], or replaces, in its place, the one with the same [SavedContact.key] (number and app). */
    suspend fun save(contact: SavedContact)

    /** Moves the contact of [key] to [app]. */
    suspend fun setApp(key: ContactKey, app: ChatApp)

    suspend fun remove(key: ContactKey)
}
