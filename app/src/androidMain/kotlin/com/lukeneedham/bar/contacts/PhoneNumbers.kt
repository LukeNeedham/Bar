package com.lukeneedham.bar.contacts

/** The phone numbers of the contacts, in the international form that the Signal and WhatsApp links take. */
object PhoneNumbers {

    /** [normalized] when the phone has it (`+447700900123`), else [raw] if it already starts with + or 00; null when the country is not known. */
    fun international(normalized: String?, raw: String?): String? {
        val candidates = listOfNotNull(normalized, raw).map { clean(it) }
        return candidates.firstOrNull { it.startsWith("+") && it.count { c -> c.isDigit() } >= minDigits }
            ?: candidates.firstOrNull { it.startsWith("00") && it.length - 2 >= minDigits }?.let { "+" + it.drop(2) }
    }

    private fun clean(text: String): String = text.filter { it.isDigit() || it == '+' }

    private const val minDigits = 5
}
