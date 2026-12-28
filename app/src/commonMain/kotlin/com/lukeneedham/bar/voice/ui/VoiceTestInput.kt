package com.lukeneedham.bar.voice.ui

/** How the command of the voice test page is given: spoken (the speech engine makes the text), typed (the text is the command) or constructed (built word by word from the phrases of the command book). */
enum class VoiceTestInput {
    Voice,
    Written,
    Constructed,
}
