package com.lukeneedham.bar.voice.chat

import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChatDowngradeTest {

    private fun columnsOf(entity: Class<*>): List<String> =
        entity.declaredFields.filter { !it.isSynthetic && !Modifier.isStatic(it.modifiers) }.map { it.name }

    @Test
    fun theConversationTableHasTheColumnsOfTheEntity() {
        assertEquals(columnsOf(ConversationEntity::class.java), ChatDowngrade.columnNames("conversations"))
    }

    @Test
    fun theMessageTableHasTheColumnsOfTheEntity() {
        assertEquals(columnsOf(MessageEntity::class.java), ChatDowngrade.columnNames("messages"))
    }

    @Test
    fun theTablesAreMadeAgainAfterTheyAreDropped() {
        val statements = ChatDowngrade.statements()
        assertTrue(statements.indexOfFirst { it.startsWith("DROP TABLE IF EXISTS messages") } < statements.indexOfFirst { it.startsWith("CREATE TABLE IF NOT EXISTS conversations") })
        assertTrue(statements.any { it.startsWith("CREATE TABLE IF NOT EXISTS messages") && "ON DELETE CASCADE" in it })
        assertTrue(statements.any { it.startsWith("CREATE INDEX IF NOT EXISTS index_messages_conversationId") })
    }
}
