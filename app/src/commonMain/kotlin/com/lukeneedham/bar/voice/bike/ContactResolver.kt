package com.lukeneedham.bar.voice.bike

/** Finds what a spoken name means, using the user's aliases. A name that is no alias is used as it was said. */
class ContactResolver(private val settings: SettingsRepository) {

    suspend fun contactName(spoken: String): String = book().find(spoken)?.contactName ?: spoken

    suspend fun destination(spoken: String): String {
        val alias = book().find(spoken)
        return alias?.address ?: spoken
    }

    private suspend fun book() = AliasBook.parse(settings.load().aliasesText)
}
