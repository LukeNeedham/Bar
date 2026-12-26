package com.lukeneedham.bar.voice.models

/** What a model is for: each job has one active model, chosen on the models page and used everywhere in the app. */
enum class ModelJob {
    /** Turns what the user says into text. */
    SpeechToText,

    /** Chat with tools: answers what the command book does not understand. */
    LanguageModel,

    /** Speaks the answers: the phone's own voice, or a cloud voice (OpenAI, ElevenLabs). */
    Voice,
}
