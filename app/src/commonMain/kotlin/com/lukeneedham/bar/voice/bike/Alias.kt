package com.lukeneedham.bar.voice.bike

/** A person or place by the names it is spoken as: [spokenNames] are lower case, [contactName] is the Signal contact, [address] is for navigation. */
data class Alias(
    val spokenNames: List<String>,
    val contactName: String,
    val address: String?,
)
