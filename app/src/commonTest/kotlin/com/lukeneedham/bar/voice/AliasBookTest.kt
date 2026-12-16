package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.AliasBook
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AliasBookTest {

    private val book = AliasBook.parse(
        """
        # comment
        judith, judy = Judith Smith | 1 Example Road, Town
        work = Work Group
        """.trimIndent(),
    )

    @Test
    fun anAliasIsFoundByAnyOfItsNames() {
        assertEquals("Judith Smith", book.find("Judy")?.contactName)
        assertEquals("1 Example Road, Town", book.find("judith")?.address)
    }

    @Test
    fun aNameInsideAPhraseIsFound() {
        assertEquals("Judith Smith", book.find("judith's house")?.contactName)
    }

    @Test
    fun anAliasWithoutAnAddressHasNone() {
        assertNull(book.find("work")?.address)
    }

    @Test
    fun anUnknownNameIsNotFound() {
        assertNull(book.find("someone else"))
    }
}
