package com.lukeneedham.bar.voice.dictation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class InsertStrategyTest {

    @Test
    fun pasteIsTheFirstChoiceAndSetTextIsNotTried() {
        var setTextCalled = false
        val method = InsertStrategy.run(paste = { true }, setText = { setTextCalled = true; true })
        assertEquals(InsertMethod.Paste, method)
        assertEquals(false, setTextCalled)
    }

    @Test
    fun setTextIsTriedWhenPasteFails() {
        assertEquals(InsertMethod.SetText, InsertStrategy.run(paste = { false }, setText = { true }))
    }

    @Test
    fun nothingWhenTheFieldRefusesBoth() {
        assertNull(InsertStrategy.run(paste = { false }, setText = { false }))
    }
}
