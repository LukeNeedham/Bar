# Play the right song

## Summary

"Play Dog Days Are Over by Florence and the Machine" finds the right song, including when "by" is part of a title or an artist, when the words are not English, and when the transcript is only close. Bar searches Spotify once, with several results, and ranks them itself by how well title and artist explain what was said; when it is not sure, it asks. Works with the phone's recognizer today and gets better with [Whisper speech engine](whisper-speech-engine.md).

## Build order

Four items, built in this order, one PR each (the PR deletes its own file): 1. [Dictate anywhere](dictate-anywhere.md), 2. [Whisper speech engine](whisper-speech-engine.md), 3. [Play the right song](command-song-matching.md), 4. [Voice hints, your music and languages](voice-hints-and-languages.md). Each is tested on the phone through AppHub before the next starts; if a test shows that an assumption was wrong, fix the files of the later items in the same PR.

**Step 3.** Does not need the Whisper item to work (it ranks whatever transcript it gets), and is worth more with it. Mostly pure logic with many unit tests, so CI is a good check; the thresholds are decided on the phone with real transcripts.

## How a command is understood today (and stays)

1. The speech engine returns a transcript.
2. `IntentParser` matches the fixed part of the phrase with the phrases of the command book ("play {query}", "open {app}", "set a timer for {time}"), offline and free, and the rest is the slot.
3. The slot is resolved against the real thing, not guessed by a model: an app against the installed apps and nicknames (`NameMatch`), a song by Spotify's search.
4. Only a phrase the book does not cover goes to the language model (`LlmClient`).

The book is free, offline, instant and predictable ("set a timer" must never do something else) and Bike Mode has to work with no signal, so a model stays the fallback and not the front door. This item changes step 3 for songs.

## What is wrong today

`SpotifyWebApi.search` sends the whole slot as `q`, with `type=track,artist` and `limit=1`, and plays Spotify's single top result. "by" is not an operator of the search: `q` is free text, and only the field filters (`track:"..." artist:"..."`) are structured, so "dog days are over by florence and the machine" is searched with "by" as one more word. It often finds the song, but there is no second candidate to fall back on, and a title or artist containing "by" ("Stand by Me") cannot be split reliably by guessing.

## Desired behaviour

1. **One plain search, many candidates.** Search the slot as it is with more than one result, and `market=from_token` so what is not available in the user's country is dropped. (Check the current maximum of `limit` of the search endpoint before building: the Web API has been tightening its limits.)
2. **Rerank them in Bar, by how well title and artist explain what was said.** For each track, normalise both sides (lower case, no punctuation, **no accents** by Unicode decomposition so "Señorita" matches "senorita", no "(Remastered 2011)", "feat. ...", "- Single Version"), then score the coverage in both directions: how much of what was said is found in the title plus the artist, and how much of the title plus the artist was said. Words are matched **fuzzily** (edit distance, or a phonetic key such as Double Metaphone), because a foreign title is often transcribed as an approximation. Full coverage wins; a cover or live version with extra words scores lower. This weighs every possible split of a "by" without trying them one by one: "Stand by Me by Ben E. King" is explained fully by the track "Stand by Me" of Ben E. King and by nothing else.
3. **Below a threshold, do not guess.** When no candidate explains the words well, or the top two are close, Bar says "Did you mean A, or B?" and takes the answer (the first, the second, no), through the same kind of pending question as the voice message confirmation (`VoiceMessageFlow`, `ConfirmationParser`), instead of playing the first.
4. **No split searches in the first version** (a second query with the field filters from each " by " in turn): they only help when the song is missing from the candidates altogether, which a larger limit makes rare. Add them if the logs show misses.
5. The artist case stays: when the best candidate artist's name is what was said, play the artist (as `playSearch` does now).

## Conventions to follow

- Spotify responses are `XDto`s with every property nullable, mapped to domain models at the edge (the existing `SpotifyDtos.kt` and `SpotifyWebApi`); the scorer is pure Kotlin in the common code with no Android types, a small class with one job (`SongRanker`), and the normaliser another (`TitleNormalizer`).
- Unit tests, many, since it is pure: "Stand by Me by Ben E. King", an artist with "by" in the name, an accent, a Dutch and a Spanish title with a close misspelling, a cover with extra words, no good match (asks), two close ones (asks), the artist case.
- Strings of the spoken phrases (`Phrase`) as the existing ones are; the log line says what was searched and which candidate won.

## Open questions

- The threshold and the weights of the score: decide them with real transcripts (the Test record page of the wishlist helps).
- How many candidates to ask about (two, or three).

## Not in this item

The bonus for the user's own music and the hints for the speech engine ([Voice hints, your music and languages](voice-hints-and-languages.md)), Dutch or Spanish command words, other commands (apps, contacts, notes).
