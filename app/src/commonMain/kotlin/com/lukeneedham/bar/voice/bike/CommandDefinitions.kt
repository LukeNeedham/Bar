package com.lukeneedham.bar.voice.bike

/**
 * The phrase book: every command there is; a transcript that fits none of them goes to the language model, which calls a tool (see `VoiceTools`) or answers. Add a phrase here to make a request instant, offline and free.
 * Syntax: `word`, `[optional]`, `(a|b choice)`, `{slot}` for the rest of the words. Lower case, no punctuation.
 * `politeWords` may be said before or after any command, so no phrase needs them.
 * The first command with a matching phrase wins, so put the specific ones before the general ones.
 * The language model command (`askLlm`) is first: its trigger words must start the transcript, and the rest is the question. A greeting may come before the trigger word and is not part of the question.
 * The trigger word is Genie. When a test shows that a speech recognizer writes it another way, add that spelling to the phrase (not to `hints`, which holds the real words).
 */
object CommandDefinitions {
    const val json = """
{
  "politeWords": ["please"],
  "greetings": ["Hey"],
  "commands": [
    { "action": "askLlm",
      "hints": ["Genie"],
      "say": [
        "[hey] genie {question}"
      ] },
    { "action": "newConversation",
      "say": [
        "[let's|lets|please] (start|begin) [a] new (session|topic|conversation|chat)",
        "[a] new (session|topic|conversation|chat)",
        "(let's|lets) (switch|change|move) to something (different|else|new)",
        "(let's|lets) talk about something (different|else|new)",
        "(change|switch) [the] (topic|subject)",
        "(forget|clear) (everything|this conversation|the conversation|what we said)"
      ] },
    { "action": "currentTime",
      "say": [
        "(what is|whats|what's|tell me|say|give me) the [current] time [now|right now]",
        "what time is it [now|right now]",
        "what time do you have",
        "(the time|time)"
      ] },
    { "action": "currentDate",
      "say": [
        "(what is|whats|what's|tell me|say|give me) [the] [current|todays|today's] date [today]",
        "what date is it [today]",
        "what is the date [of] today",
        "[the|todays|today's] [current] date"
      ] },
    { "action": "currentWeekday",
      "say": [
        "(what is|whats|what's|tell me|say|give me) the [current] (day|weekday|day of the week) [today]",
        "(what|which) day [of the week] is it [today]",
        "(what|which) day [of the week] is today",
        "(what is|whats|what's) today",
        "[the|todays|today's] weekday"
      ] },
    { "action": "setTimer",
      "hints": ["timer"],
      "say": [
        "(set|start|create|make) [me] [a|an|the] timer [for|of] {duration}",
        "(set|start|create|make) [me] [a|an] {duration} timer",
        "timer [for|of] {duration}",
        "{duration} timer"
      ] },
    { "action": "setAlarm",
      "hints": ["alarm"],
      "say": [
        "(set|create|make) [me] [a|an|the] alarm (for|at) {time}",
        "(set|create|make) [me] [a|an] {time} alarm",
        "wake me [up] (at|for) {time}",
        "alarm (for|at) {time}"
      ] },
    { "action": "cancelTimer",
      "say": ["(cancel|stop|delete|dismiss|clear|remove) [the|my|that|this] [current|running] timer"] },
    { "action": "cancelAlarm",
      "say": ["(cancel|stop|delete|dismiss|clear|remove|turn off) [the|my|that|this] [next] alarm"] },
    { "action": "listAlarms",
      "say": [
        "(list|read|tell me|say|what are|whats|what's) [me] [the|my] [active] alarms",
        "(what|which) alarms (do i have|are set|are on|are active)",
        "do i have [any] alarms [set|on]",
        "(what is|whats|what's|when is) [the|my] next alarm",
        "what time is [the|my] [next] alarm"
      ] },
    { "action": "showAlarms",
      "say": ["(show|open|go to|take me to) [me] [the|my] alarms [page|list|screen]"] },
    { "action": "pause",
      "say": ["(pause|stop) [the] [music|song|playback]"] },
    { "action": "restart",
      "say": [
        "restart [the|this|that] [current] [song|track|one]",
        "(start|play) [the|this|that] (song|track|one) (again|over)",
        "(start|play) [it] (again|over)",
        "start over",
        "(from|back to) the (start|beginning)"
      ] },
    { "action": "resume",
      "say": ["(resume|unpause|continue|play) [the] [music|song|playback]"] },
    { "action": "next",
      "say": [
        "[play|go to] [the] next (song|track|one)",
        "skip [this|the|that] [song|track|one]",
        "next"
      ] },
    { "action": "previous",
      "say": [
        "[play|go to] [the] (previous|last) (song|track|one)",
        "(previous|go back|back)"
      ] },
    { "action": "volumeUp",
      "say": [
        "[turn] [the] volume [way] up [a lot]",
        "turn [it] up [a lot]",
        "[much|a lot|way|a bit|a little] louder"
      ],
      "steps": 1,
      "variants": [ { "words": ["much", "a lot", "way"], "steps": 5 } ] },
    { "action": "volumeDown",
      "say": [
        "[turn] [the] volume [way] down [a lot]",
        "turn [it] down [a lot]",
        "[much|a lot|way|a bit|a little] (quieter|softer)"
      ],
      "steps": 1,
      "variants": [ { "words": ["much", "a lot", "way"], "steps": 5 } ] },
    { "action": "sendSignalVoice",
      "say": ["(send|record) [a|an] [signal] voice (message|note) (to|for) {contact}"] },
    { "action": "callContact",
      "say": ["(call|phone|ring) {contact}"] },
    { "action": "messageContact",
      "say": [
        "(message|text|chat with) {contact}",
        "open [the] chat with {contact}"
      ] },
    { "action": "addWishlistItem",
      "hints": ["wishlist"],
      "say": [
        "(new|add|create|make) [a|another] [new] wishlist item (for|to|in|on) [the] {app}",
        "(add|put) [it|this|something] (to|on|in) [the] {app} wishlist"
      ] },
    { "action": "makeNote",
      "say": ["(make|take|write|add|create) [me] [a|another|new] note [that|saying|says|to] {text}"] },
    { "action": "navigate",
      "hints": ["navigate"],
      "say": ["(navigate|take me|directions|route|cycle|go) to {destination}"] },
    { "action": "openApp",
      "say": ["(open|launch) [the] [app] {app}"] },
    { "action": "playArtist",
      "say": [
        "play [the] artist {query}",
        "play [some] (music|songs) by {query}",
        "play (anything|something|whatever|any music|any song|any songs|some music|some songs) by {query}"
      ] },
    { "action": "playAlbum",
      "say": ["play [the] album {query}"] },
    { "action": "playAnything",
      "say": ["play (anything|something|whatever|any music|some music|something random|anything at all)"] },
    { "action": "playOnlySong",
      "say": ["play [the] (song|track) {query}"] },
    { "action": "playSong",
      "hints": ["Spotify"],
      "say": ["play {query}"],
      "dropSuffix": ["on spotify"] }
  ]
}
"""
}
