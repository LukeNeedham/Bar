package com.lukeneedham.bar.voice.songs

import com.lukeneedham.bar.voice.bike.SongChoiceAnswer
import com.lukeneedham.bar.voice.bike.SongChoiceParser
import kotlin.test.Test
import kotlin.test.assertEquals

class SongChoiceParserTest {

    private val parser = SongChoiceParser()

    @Test
    fun itUnderstandsTheAnswers() {
        assertEquals(SongChoiceAnswer.First, parser.parse("the first one"))
        assertEquals(SongChoiceAnswer.First, parser.parse("Yes"))
        assertEquals(SongChoiceAnswer.Second, parser.parse("the second"))
        assertEquals(SongChoiceAnswer.Second, parser.parse("two"))
        assertEquals(SongChoiceAnswer.No, parser.parse("no, neither"))
        assertEquals(SongChoiceAnswer.No, parser.parse("never mind"))
        assertEquals(SongChoiceAnswer.Unknown, parser.parse("banana"))
        assertEquals(SongChoiceAnswer.Unknown, parser.parse("I know"))
    }
}
