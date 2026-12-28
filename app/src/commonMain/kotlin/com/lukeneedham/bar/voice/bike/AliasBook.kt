package com.lukeneedham.bar.voice.bike

/**
 * The aliases written by the user, one per line: `judith, judy = Judith Smith | 1 Example Road, Town | signal +447700900123` (spoken names, Signal
 * contact name, optional address, optional app and phone number that "message judith" opens the chat in). Blank lines and lines starting with # are ignored.
 */
class AliasBook(private val aliases: List<Alias>) {

    /** Every name that an alias is spoken as, in the order written. */
    val spokenNames: List<String>
        get() = aliases.flatMap { it.spokenNames }

    /** The alias whose spoken name is [spoken], or is said inside it ("judith's house" finds judith). */
    fun find(spoken: String): Alias? {
        val text = spoken.lowercase().trim()
        return aliases.firstOrNull { alias -> alias.spokenNames.any { it == text } }
            ?: aliases.firstOrNull { alias -> alias.spokenNames.any { it in text } }
    }

    companion object {
        fun parse(text: String): AliasBook {
            val aliases = text.lines().mapNotNull { parseLine(it) }
            return AliasBook(aliases)
        }

        private fun parseLine(line: String): Alias? {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) return null
            val equals = trimmed.indexOf('=')
            if (equals <= 0) return null
            val names = trimmed.substring(0, equals).split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }
            val target = trimmed.substring(equals + 1).split('|').map { it.trim() }
            val contact = target.firstOrNull().orEmpty()
            if (names.isEmpty() || contact.isEmpty()) return null
            val chat = target.getOrNull(2)?.let { parseChat(it) }
            return Alias(spokenNames = names, contactName = contact, address = target.getOrNull(1)?.ifEmpty { null }, chat = chat)
        }

        /** `signal +447700900123` or `whatsapp +447700900123`; spaces and dashes inside the number do not count. */
        private fun parseChat(text: String): ChatLink? {
            val words = text.trim().split(Regex("\\s+"), limit = 2)
            val app = ChatApp.fromAliasWord(words.first()) ?: return null
            val number = words.getOrNull(1)?.filter { it.isDigit() || it == '+' }.orEmpty()
            if (number.count { it.isDigit() } < minDigits || number.drop(1).contains('+')) return null
            return ChatLink(app, number)
        }

        private const val minDigits = 5
    }
}
