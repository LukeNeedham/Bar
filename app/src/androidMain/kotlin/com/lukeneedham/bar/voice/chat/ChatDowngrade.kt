package com.lukeneedham.bar.voice.chat

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Brings a database of a newer version (made by a build of another branch, installed over this one) back to [ChatDatabase.version], by
 * making the tables again as the entities of this build describe them: the rows are dropped. Only a debug build registers it, and the
 * file is copied aside first (see [ChatDatabaseFactory]). The statements must stay the same as what Room makes of the entities: change
 * them in the same commit as an entity.
 */
object ChatDowngrade {

    /** How far above [ChatDatabase.version] a newer file may be and still be brought back. */
    private const val versionsAbove = 20

    private val conversationColumns = listOf(
        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL",
        "startedAtMs INTEGER NOT NULL",
    )

    private val messageColumns = listOf(
        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL",
        "conversationId INTEGER NOT NULL",
        "role TEXT NOT NULL",
        "text TEXT NOT NULL",
        "atMs INTEGER NOT NULL",
    )

    /** The names of the columns that the statements make, by table, for the test that compares them with the entities. */
    fun columnNames(table: String): List<String> {
        val columns = when (table) {
            "conversations" -> conversationColumns
            "messages" -> messageColumns
            else -> emptyList()
        }
        return columns.map { it.substringBefore(' ') }
    }

    /** The statements that rebuild the tables, in order. */
    fun statements(): List<String> = listOf(
        "DROP TABLE IF EXISTS messages",
        "DROP TABLE IF EXISTS conversations",
        "CREATE TABLE IF NOT EXISTS conversations (${conversationColumns.joinToString(", ")})",
        "CREATE TABLE IF NOT EXISTS messages (${messageColumns.joinToString(", ")}, " +
            "FOREIGN KEY(conversationId) REFERENCES conversations(id) ON UPDATE NO ACTION ON DELETE CASCADE)",
        "CREATE INDEX IF NOT EXISTS index_messages_conversationId ON messages (conversationId)",
    )

    /** One migration from each of the next [versionsAbove] versions down to the version of this build. */
    fun migrations(): Array<Migration> = Array(versionsAbove) { index ->
        val from = ChatDatabase.version + 1 + index
        object : Migration(from, ChatDatabase.version) {
            override fun migrate(db: SupportSQLiteDatabase) {
                statements().forEach { db.execSQL(it) }
            }
        }
    }
}
