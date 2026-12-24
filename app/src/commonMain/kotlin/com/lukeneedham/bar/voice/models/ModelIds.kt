package com.lukeneedham.bar.voice.models

import kotlin.random.Random

/** Makes the ids of new accounts and models. */
object ModelIds {
    fun newId(kind: String): String = kind + "-" + Random.nextLong().toULong().toString(36)
}
