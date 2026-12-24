package com.lukeneedham.bar.voice.chat

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * The conversations with the language model. Change an entity and the version together with [ChatDowngrade], which must be able to bring a
 * newer file back to this version (see `docs/app-conventions.md`, "Room databases open a newer version too", in `LukeNeedham/ci-workflows`).
 */
@Database(entities = [ConversationEntity::class, MessageEntity::class], version = ChatDatabase.version, exportSchema = true)
abstract class ChatDatabase : RoomDatabase() {
    abstract fun dao(): ChatDao

    companion object {
        const val version = 1
        const val fileName = "chat.db"
    }
}
