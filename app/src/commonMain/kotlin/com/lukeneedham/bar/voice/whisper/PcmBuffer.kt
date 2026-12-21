package com.lukeneedham.bar.voice.whisper

/** The audio of a recording so far, which never grows past [maxBytes]. */
class PcmBuffer(private val maxBytes: Int) {
    private val chunks = mutableListOf<ByteArray>()

    var size = 0
        private set

    /** Adds the first [count] bytes of [data], as many as fit. Returns whether the buffer is now full. */
    fun append(data: ByteArray, count: Int): Boolean {
        val take = minOf(count, maxBytes - size)
        if (take > 0) {
            chunks += data.copyOf(take)
            size += take
        }
        return size >= maxBytes
    }

    fun toByteArray(): ByteArray {
        val all = ByteArray(size)
        var offset = 0
        chunks.forEach {
            it.copyInto(all, offset)
            offset += it.size
        }
        return all
    }
}
