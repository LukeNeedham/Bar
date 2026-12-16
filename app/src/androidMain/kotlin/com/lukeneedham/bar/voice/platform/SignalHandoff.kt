package com.lukeneedham.bar.voice.platform

import kotlinx.coroutines.CompletableDeferred

/** The request the accessibility service works on: who to send to, and where the answer goes. One request at a time. */
class SignalHandoff {

    @Volatile
    var contact: String? = null
        private set

    /** Changes with every request, so that the service starts its steps again. */
    @Volatile
    var requestId: Int = 0
        private set

    private var result: CompletableDeferred<Boolean>? = null

    fun begin(contactName: String): CompletableDeferred<Boolean> {
        val deferred = CompletableDeferred<Boolean>()
        result = deferred
        contact = contactName
        requestId++
        return deferred
    }

    fun finish(success: Boolean) {
        result?.complete(success)
    }

    fun clear() {
        result = null
        contact = null
    }
}
