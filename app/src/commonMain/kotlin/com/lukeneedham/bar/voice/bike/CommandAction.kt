package com.lukeneedham.bar.voice.bike

import kotlinx.serialization.Serializable

/** What a command in the phrase book does. The phrases live in data, the actions in code. */
@Serializable
enum class CommandAction {
    pause,
    resume,
    next,
    previous,
    restart,
    volumeUp,
    volumeDown,
    playSong,
    playOnlySong,
    playArtist,
    playAlbum,
    playAnything,
    navigate,
    openApp,
    sendSignalVoice,
    messageContact,
    callContact,
    currentTime,
    currentDate,
    currentWeekday,
    makeNote,
    addWishlistItem,
    setTimer,
    setAlarm,
    cancelTimer,
    cancelAlarm,
    listAlarms,
    showAlarms,
    askLlm,
    newConversation,
}
