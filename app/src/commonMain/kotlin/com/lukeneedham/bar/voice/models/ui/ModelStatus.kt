package com.lukeneedham.bar.voice.models.ui

/** Whether a model can be used: it needs an account that has what the provider wants. */
enum class ModelStatus { Ready, KeyMissing, AddressMissing, AccountMissing }
