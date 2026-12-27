package com.lukeneedham.bar.di

/** The names that tell apart two bindings of one type: `named(KoinQualifier.X)`. */
object KoinQualifier {
    /** The speech recognizer of Dictate: silent, and it never ends by itself. */
    const val dictationSpeech = "dictationSpeech"

    /** The speech recognizer of Command: silent, where the one of Bike Mode sounds a cue. */
    const val commandSpeech = "commandSpeech"

    /** The phone's own recognizers, which the Whisper ones fall back to: one for Bike Mode (with the cue), Command and Dictate. */
    const val phoneSpeech = "phoneSpeech"
    const val phoneCommandSpeech = "phoneCommandSpeech"
    const val phoneDictationSpeech = "phoneDictationSpeech"

    /** The on-device recognizer of the voice test page, which never uses one that sends audio away. */
    const val onDeviceTestSpeech = "onDeviceTestSpeech"

    /** The speaker of Command, which makes no sound (only Bike Mode speaks) and shows its words in the bar instead. */
    const val captionSpeaker = "captionSpeaker"

    /** The command executor and the voice message flow of Command, which use the caption speaker. */
    const val commandExecutor = "commandExecutor"
    const val commandMessages = "commandMessages"

    /** The wishlist flow of Command, which uses the caption speaker. */
    const val commandWishlist = "commandWishlist"

    /** The wishlist flow of the voice test page: it makes no sound and keeps what it would say. */
    const val capturingWishlist = "capturingWishlist"

    /** The phone's own voice, which the cloud voice falls back to. */
    const val phoneSpeaker = "phoneSpeaker"

    /** The cloud voice without the cache of the clips: the sample of the model page always asks the provider. */
    const val uncachedSynthesizer = "uncachedSynthesizer"

    /** The command executor of the voice test page: it makes no sound, keeps what it would say, and never asks a follow-up question. */
    const val capturingExecutor = "capturingExecutor"
}
