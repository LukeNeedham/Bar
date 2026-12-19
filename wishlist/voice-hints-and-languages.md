# Voice hints, your music and languages

## Summary

Bar tells the speech engine which names to expect, and prefers the user's own music when two songs match equally. Both come from the same small cached list. The user listens in Dutch and Spanish as well as English, so this is what makes foreign titles and artists come out right. Needs [Whisper speech engine](whisper-speech-engine.md) and [Play the right song](command-song-matching.md).

## Build order

Four items, built in this order, one PR each (the PR deletes its own file): 1. [Dictate anywhere](dictate-anywhere.md), 2. [Whisper speech engine](whisper-speech-engine.md), 3. [Play the right song](command-song-matching.md), 4. [Voice hints, your music and languages](voice-hints-and-languages.md). Each is tested on the phone through AppHub before the next starts; if a test shows that an assumption was wrong, fix the files of the later items in the same PR.

**Step 4, last:** needs the Whisper item (the `prompt` hints and the language) and the ranking of [Play the right song](command-song-matching.md) (the bonus). The user logs in to Spotify once more for the extra permissions.

## Desired behaviour

**The cached list.** Bar fetches, now and then (when it starts and about once a day, never on the path of a command), and keeps in DataStore: the user's top artists and top tracks, recently played tracks and (for the bonus) whether a song is in their library (`GET /me/top/artists`, `/me/top/tracks`, `/me/player/recently-played`, `/me/tracks/contains`). It needs more Spotify permissions (`user-top-read`, `user-read-recently-played`, `user-library-read`), so the user logs in to Bar's Spotify connection once more, and the settings page says why.

**Hints for the speech engine.** The names of the top artists and songs (with their accents), the app names and nicknames, and the contact names the voice message uses, are passed as the hints of `SpeechToText.start` ([Whisper speech engine](whisper-speech-engine.md)), which become Whisper's `prompt`: a short text of words to expect. This only biases the spelling and the recognition towards those words: it does not restrict the transcript and gives no guarantee, so "Play Odio by Romeo Santos" is far more likely to be written right, and the ranking still copes with a wrong word. Keep the hint short (the endpoint reads a limited length: choose by recency and rank), and Command only (Dictate has no use for names).

**Bonus for the user's own music.** As far as is known the search of the Web API is not personalised (the same query gives the same ranking for every user, by text match and popularity; unverified, check it), so Bar does it in the ranking of [Play the right song](command-song-matching.md): a small bonus for a track whose artist is in the top artists, a bigger one for a song in the library or played recently. It is a tie-break only: a clear text match always beats a favourite. It matters most when a title is mis-heard: a Dutch or Spanish title close to a song of one of the user's top artists should beat an unrelated song that matches the text better.

## Languages

- Whisper is multilingual (Dutch and Spanish among about a hundred languages), but it detects **one language per recording**. "Play Odio by Romeo Santos" (English command words around a Spanish title) is the hard case: decided as English, the title may come out as an English approximation; decided as Spanish, "play" may be mangled.
- **The language setting stays automatic** ([Whisper speech engine](whisper-speech-engine.md)): forcing English would anglicise every foreign title. The hints do most of the work.
- The command words stay English (the command book is English). Dutch or Spanish command words ("speel ...", "pon ...") would need phrases of their own in the book: a separate wish.
- The phone's recognizer works with one locale at a time, so the offline fallback is weaker with mixed languages.
- Dictate in Dutch or Spanish works as a whole message; switching language in the middle of a sentence is weaker, which is what the language setting is for.

## Conventions to follow

- The Spotify calls and DTOs as in `docs/networking.md` (every property nullable, mapped at the edge, `NetworkLogInterceptor()`); the cache is a DataStore repository with its own class, the fetching its own, the choice of hints (a pure function: sources in, a short list out) its own; Koin only wires.
- Unit tests: the choice and trimming of hints (order, length, accents kept, duplicates), the bonus (a favourite never beats a clearly better text match), the cache's age check.
- Strings in `strings.xml`; the extra login is on the existing Spotify part of the Voice commands page.

## Open questions

- The size of the hint (characters) and which sources come first.
- The size of the bonus, decided with real transcripts together with the threshold of [Play the right song](command-song-matching.md).
- Whether a Spotify app in development mode may read all of these endpoints for the user's own account (it should: check before building).

## Not in this item

A language-model cleanup of dictated text, forcing a language per command, command words in other languages.
