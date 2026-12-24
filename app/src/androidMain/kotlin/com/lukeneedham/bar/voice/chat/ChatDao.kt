package com.lukeneedham.bar.voice.chat

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    @Insert
    suspend fun insertConversation(conversation: ConversationEntity): Long

    @Insert
    suspend fun insertMessage(message: MessageEntity): Long

    @Query(
        "SELECT c.id AS id, " +
            "COALESCE((SELECT m.text FROM messages m WHERE m.conversationId = c.id AND m.role = 'User' ORDER BY m.id LIMIT 1), '') AS title, " +
            "c.startedAtMs AS startedAtMs, " +
            "COALESCE((SELECT MAX(m.atMs) FROM messages m WHERE m.conversationId = c.id), c.startedAtMs) AS lastAtMs, " +
            "(SELECT COUNT(*) FROM messages m WHERE m.conversationId = c.id) AS messageCount " +
            "FROM conversations c ORDER BY lastAtMs DESC, c.id DESC",
    )
    fun conversations(): Flow<List<ConversationSummaryRow>>

    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY id")
    fun messages(conversationId: Long): Flow<List<MessageEntity>>

    /** The lines go with it (the foreign key cascades). */
    @Query("DELETE FROM conversations WHERE id = :conversationId")
    suspend fun deleteConversation(conversationId: Long)
}
