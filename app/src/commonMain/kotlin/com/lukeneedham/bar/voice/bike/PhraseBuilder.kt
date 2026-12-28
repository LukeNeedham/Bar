package com.lukeneedham.bar.voice.bike

import kotlinx.serialization.json.Json

/**
 * Builds a command step by step from the phrases of the command book: what can be said next after the words so far. The optional parts of a phrase
 * (`[the]`, `[please]`) are left out, so each command is built in its bare minimum. Everything it offers is
 * read from the book (through the same [PhraseFormatter] as the cheat sheet), so it cannot go out of date: a phrase added to the book is
 * offered at once, with nothing else to maintain.
 */
class PhraseBuilder(commandBookJson: String = CommandDefinitions.json) {

    private val phrases: List<BuilderPhrase> = run {
        val formatter = PhraseFormatter()
        Json.decodeFromString<CommandBookDto>(commandBookJson).commands.flatMap { command ->
            command.say.map { say ->
                // Optional parts are never offered: the builder makes the bare minimum of each phrase
                BuilderPhrase(command.action, formatter.format(say).filter { it.kind != PhrasePartKind.Optional }.map { it.toElement() })
            }
        }
    }

    /** What can be added after [tokens]: the union of what every phrase that begins with them allows next. */
    fun step(tokens: List<BuilderToken>): BuilderStep {
        val words = LinkedHashSet<String>()
        val slots = LinkedHashSet<String>()
        val actions = LinkedHashSet<CommandAction>()
        var canFinish = false
        for (phrase in phrases) {
            val positions = positionsAfter(phrase, tokens)
            if (positions.isEmpty()) continue
            actions += phrase.action
            for (position in positions) {
                when (val element = phrase.elements.getOrNull(position)) {
                    null -> canFinish = true
                    is BuilderElement.Words -> words += element.options
                    is BuilderElement.Slot -> slots += element.name
                }
            }
        }
        return BuilderStep(words.toList(), slots.toList(), canFinish, actions.toList())
    }

    /** The places in [phrase] that [tokens] can have led to; empty when the phrase does not begin with them. */
    private fun positionsAfter(phrase: BuilderPhrase, tokens: List<BuilderToken>): Set<Int> {
        var positions = setOf(0)
        for (token in tokens) {
            val next = mutableSetOf<Int>()
            for (position in positions) {
                val element = phrase.elements.getOrNull(position) ?: continue
                val fits = when {
                    element is BuilderElement.Words && token is BuilderToken.Word -> token.text in element.options
                    element is BuilderElement.Slot && token is BuilderToken.Slot -> element.name == token.name
                    else -> false
                }
                if (fits) next += position + 1
            }
            if (next.isEmpty()) return emptySet()
            positions = next
        }
        return positions
    }

    private fun PhrasePart.toElement(): BuilderElement = when (kind) {
        PhrasePartKind.Slot -> BuilderElement.Slot(text.removePrefix("<").removeSuffix(">"))
        PhrasePartKind.Optional, PhrasePartKind.Required -> BuilderElement.Words(text.split(" / "))
    }
}
