package com.lukeneedham.bar.voice.bike

import kotlinx.serialization.json.Json

/** Reads the command book ([CommandDefinitions]) and lists what can be said, for the cheat sheet. */
class CommandSheetBuilder {

    fun build(commandBookJson: String = CommandDefinitions.json): CommandSheet {
        val formatter = PhraseFormatter()
        val book = Json.decodeFromString<CommandBookDto>(commandBookJson)
        val items = book.commands.map { command ->
            CommandSheetItem(
                action = command.action,
                phrases = command.say.map { formatter.format(it) },
                steps = command.steps,
                variants = command.variants.map { StepVariant(it.words, it.steps) },
            )
        }
        return CommandSheet(items = items, politeWords = book.politeWords)
    }
}
