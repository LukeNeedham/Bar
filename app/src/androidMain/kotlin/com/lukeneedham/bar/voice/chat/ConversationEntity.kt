package com.lukeneedham.bar.voice.chat

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A conversation: it starts at [startedAtMs], and its lines are the [MessageEntity] rows that point to it. */
@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAtMs: Long,
)
