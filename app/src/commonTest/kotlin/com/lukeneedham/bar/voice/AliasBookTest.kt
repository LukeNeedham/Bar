package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.AliasBook
import com.lukeneedham.bar.voice.bike.ChatApp
import com.lukeneedham.bar.voice.bike.ChatLink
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
    fun aChatIsTheAppAndNumberAfterTheAddress() {
        val chats = AliasBook.parse(
            """
            abdul = Abdul Karim | | signal +44 7700-900123
            sam = Sam | | WhatsApp +15551234567
            bad = Bad | | telegram +447700900123
            short = Short | | signal 12
            """.trimIndent(),
        )
        assertEquals(ChatLink(ChatApp.Signal, "+447700900123"), chats.find("abdul")?.chat)
        assertNull(chats.find("abdul")?.address)
        assertEquals(ChatLink(ChatApp.WhatsApp, "+15551234567"), chats.find("sam")?.chat)
        assertNull(chats.find("bad")?.chat)
        assertNull(chats.find("short")?.chat)
        assertNull(book.find("judith")?.chat)
    }

    @Test
    fun anUnknownNameIsNotFound() {
        assertNull(book.find("someone else"))
    }
}
