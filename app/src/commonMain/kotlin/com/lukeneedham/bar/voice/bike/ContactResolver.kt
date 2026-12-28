package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.contacts.ContactRepository
import kotlinx.coroutines.flow.first

/** Finds what a spoken name means, using the user's aliases. A name that is no alias is used as it was said. */
class ContactResolver(private val settings: SettingsRepository, private val saved: ContactRepository) {

    suspend fun contactName(spoken: String): String = book().find(spoken)?.contactName ?: spoken

    suspend fun destination(spoken: String): String {
        val alias = book().find(spoken)
        return alias?.address ?: spoken
    }

    /** The chat that "message [spoken]" opens: the alias of that name when it has an app and number, else the saved contact of that name. Null when there is none. */
    suspend fun chat(spoken: String): ChatLink? {
        book().find(spoken)?.chat?.let { return it }
        val wanted = spoken.lowercase().trim()
        val contacts = saved.contacts.first()
        val contact = contacts.firstOrNull { it.name.lowercase() == wanted }
            ?: contacts.firstOrNull { contact -> contact.name.lowercase().split(' ').first() == wanted }
            ?: contacts.firstOrNull { contact -> contact.name.lowercase().split(' ').any { it == wanted } }
        return contact?.let { ChatLink(it.app, it.number) }
    }

    private suspend fun book() = AliasBook.parse(settings.load().aliasesText)
}
