package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.CommandAction
import com.lukeneedham.bar.voice.bike.CommandSheetBuilder
import com.lukeneedham.bar.voice.bike.PhrasePart
import com.lukeneedham.bar.voice.bike.PhrasePartKind
import kotlin.test.Test
import kotlin.test.assertEquals

class CommandSheetBuilderTest {

    private val builder = CommandSheetBuilder()

    @Test
    fun everyActionOfTheCommandBookIsListed() {
        val items = builder.build().items
        assertEquals(CommandAction.entries.toSet(), items.map { it.action }.toSet())
        for (item in items) assertEquals(true, item.phrases.isNotEmpty(), item.action.name)
    }

    @Test
    fun phraseIsSplitIntoRequiredOptionalAndSlotParts() {
        val send = builder.build().items.first { it.action == CommandAction.sendSignalVoice }
        assertEquals(
            listOf(
                PhrasePart("send / record", PhrasePartKind.Required),
                PhrasePart("a / an", PhrasePartKind.Optional),
                PhrasePart("signal", PhrasePartKind.Optional),
                PhrasePart("voice", PhrasePartKind.Required),
                PhrasePart("message / note", PhrasePartKind.Required),
                PhrasePart("to / for", PhrasePartKind.Required),
                PhrasePart("<contact>", PhrasePartKind.Slot),
            ),
            send.phrases.single(),
        )
    }

    @Test
    fun volumeVariantsAreKept() {
        val up = builder.build().items.first { it.action == CommandAction.volumeUp }
        assertEquals(1, up.steps)
        assertEquals(listOf("much", "a lot", "way"), up.variants.single().words)
        assertEquals(5, up.variants.single().steps)
    }

    @Test
    fun customCommandBookIsRead() {
        val sheet = builder.build("""{ "politeWords": ["please"], "commands": [ { "action": "pause", "say": ["hold [on]"] } ] }""")
        assertEquals(
            listOf(PhrasePart("hold", PhrasePartKind.Required), PhrasePart("on", PhrasePartKind.Optional)),
            sheet.items.single().phrases.single(),
        )
        assertEquals(listOf("please"), sheet.politeWords)
    }
}
