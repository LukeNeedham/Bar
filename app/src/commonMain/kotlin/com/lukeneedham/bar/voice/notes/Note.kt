package com.lukeneedham.bar.voice.notes

import kotlinx.serialization.Serializable

/** A note the rider dictated: [createdAtMs] is when it was made, in milliseconds since the epoch. */
@Serializable
data class Note(val id: Long, val text: String, val createdAtMs: Long)
