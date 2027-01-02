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
            .replace(commaBeforeConjunction, " ")
            .replace(repeatedSpaces, " ")
            .replace(spaceAtLineEnd, "")
            .replace(spaceAfterLineBreak, "")
            .trim()
            .replace(abbreviationAtSentenceStart) { match -> match.groupValues[1] + match.groupValues[2].replaceFirstChar { it.uppercase() } }
        return tidy.replace(trailingFullStop, "").trimEnd()
    }
}
