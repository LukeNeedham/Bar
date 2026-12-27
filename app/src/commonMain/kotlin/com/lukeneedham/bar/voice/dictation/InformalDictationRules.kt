package com.lukeneedham.bar.voice.dictation

/**
 * The rules of how the user types when texting (the [DictationMode.Informal] mode) that hold whatever the recognizer or the language model did: they run before the model (so it gets a tidy
 * text) and again after it (so what must always be true is true, even when the model slips). Plain text in, plain text out, line breaks kept.
 * The rules that need judgement (commas or dashes in place of full stops) are the model's job, see [DictationStyler].
 */
object InformalDictationRules : DictationRules {

    private val repeatedSpaces = Regex("[ \\t]{2,}")
    private val spaceAtLineEnd = Regex("[ \\t]+(?=\\n)")
    private val spaceAfterLineBreak = Regex("(?<=\\n)[ \\t]+")

    /** One full stop at the very end, but not the end of an ellipsis ("wait..."). */
    private val trailingFullStop = Regex("(?<!\\.)\\.$")

    /** A comma before a conjunction ("busy atm, but omw"): the user never types one, however long the sentence. "and" and "or" are left to the language model, because a list ("milk, eggs, and bread", with its Oxford comma) keeps its commas. */
    private val commaBeforeConjunction = Regex("\\s*,\\s*(?=(?:but|so|because)\\b)", RegexOption.IGNORE_CASE)

    /** The same for the short forms ("on my way atm, btw"): no comma before one. The comma after one ("btw, I am late") stays, and "ok" is not one of them. */
    private val commaBeforeShortForm = Regex("\\s*,\\s*(?=(?:btw|tbh|lmk|atm|irl|omw)\\b)", RegexOption.IGNORE_CASE)

    /** British spelling: the recognizer writes "Mom", the user types "Mum" (and "mums", "mummy"). */
    private val mom = Regex("\\bmom(?=s?\\b|my\\b)", RegexOption.IGNORE_CASE)

    /** A sentence that starts "It looks", "It sounds" or "It seems": the user leaves the "It" out ("Looks like an interesting book"). */
    private val openingIt = Regex("(^|[.!?]\\s+|\\n)it\\s+(looks|sounds|seems)\\b", RegexOption.IGNORE_CASE)

    /** A greeting at the start of the text is followed by a comma after the name ("Hi Margaret, ..."). */
    private val greetingComma = Regex("^((?i:hi|hello|hey)\\s+[A-Z][\\p{L}'-]*)(?=\\s+\\S)")

    /** The phrases the user types as abbreviations, and "ok" and "okay", in lower case, with a capital first letter only at the start of a sentence. A hyphen may stand for a space. */
    private val abbreviations: List<Pair<Regex, String>> = listOf(
        "by the way" to "btw",
        "to be honest" to "tbh",
        "let me know" to "lmk",
        "at the moment" to "atm",
        "in real life" to "irl",
        "on my way" to "omw",
        "okay" to "ok",
        "ok" to "ok",
    ).map { (phrase, short) -> Regex("\\b${phrase.replace(" ", "[\\s-]+")}\\b", RegexOption.IGNORE_CASE) to short }

    /** An abbreviation at the start of a sentence (the start of the text, after a full stop, question or exclamation mark, or a line break) has a capital first letter ("Omw now"). */
    private val abbreviationAtSentenceStart = Regex("(^|[.!?]\\s+|\\n)(btw|tbh|lmk|atm|irl|omw|ok)\\b")

    override fun apply(text: String): String {
        val tidy = abbreviations
            .fold(text) { current, (phrase, short) -> current.replace(phrase, short) }
            .replace(mom) { match -> if (match.value.all { it.isUpperCase() }) "MUM" else if (match.value[0].isUpperCase()) "Mum" else "mum" }
            .replace(openingIt) { match -> match.groupValues[1] + match.groupValues[2].replaceFirstChar { it.uppercase() } }
            .replace(greetingComma) { match -> match.value + "," }
            .replace(commaBeforeConjunction, " ")
            .replace(commaBeforeShortForm, " ")
            .replace(repeatedSpaces, " ")
            .replace(spaceAtLineEnd, "")
            .replace(spaceAfterLineBreak, "")
            .trim()
            .replace(abbreviationAtSentenceStart) { match -> match.groupValues[1] + match.groupValues[2].replaceFirstChar { it.uppercase() } }
        return tidy.replace(trailingFullStop, "").trimEnd()
    }
}
