# Dictate anywhere

## Summary

Voice typing in any app, started from Bar: speak, and the text is inserted into the field that has focus, while the touch keyboard stays the active IME. It uses a better speech engine than the phone's own recognizer.

## Desired behaviour

- The long press menu of the circle has a new **Dictate** item, next to **Command**. Choosing it listens (the circle is red, as for Command); tapping the circle again stops, and the transcript is inserted into the focused text field of the app on screen.
- The touch keyboard stays as it is, and the field keeps focus: tapping Bar must not dismiss the keyboard or take the input focus.
- Insertion goes through the accessibility service (Bar is not an IME): find the focused field with `findFocus(FOCUS_INPUT)`, and insert the text at the cursor, replacing the selection if there is one. The first choice is the clipboard with `ACTION_PASTE` (it inserts at the cursor and keeps undo history and spans); if that fails, read the field's text and selection, splice the transcript in, and write it back with `ACTION_SET_TEXT` and `ACTION_SET_SELECTION`.
- When there is no focused field, or the field refuses both (some Compose, WebView and custom-drawn fields, terminals, password fields), leave the transcript on the clipboard and say so with a short toast.
- Speech recognition is better than the phone's: a new implementation of `SpeechToText` records the audio and sends it to a hosted Whisper endpoint (OpenAI-compatible: a base URL, a model name and an API key, set on the Voice commands and Bike Mode page of the settings, so Groq, OpenAI or a self-hosted server all work). It is used for Dictate, and the voice commands can use it too, so they get the better engine as well. Which engine to use for each (this one or the phone's on-device recognizer) is a setting.
- The call goes through the Ktor client with the debug kit network log, as every network call does (`networking.md` in ci-workflows), and the recording is capped in length.
- Later, as a separate step: an optional cleanup pass of the transcript by a language model (punctuation, technical terms, filler words) before it is inserted, with its own on/off setting. Not part of the first version.

## Dictate versus Command

Two kinds of voice input, with opposite jobs: **Command** is a command for Bar to act on ("open Spotify", "set a timer"), and its answer is spoken. **Dictate** is text for the app on screen, and Bar does nothing with it except insert it. They must never be guessed apart from what was said, because a wrong guess either runs a command the user meant to type ("open Spotify" in a message) or types out a command the user meant to run.

- **The entry point decides, never the content.** Each kind has its own entry, and the mode is fixed before listening starts: **Command** and **Dictate** are separate items of the circle's long press menu, and the dictation mic (below) only dictates. There is no command detection inside Dictate, no "Bar, ..." wake phrase and no language model deciding which it was.
- **Dictate only types.** The transcript goes through no `IntentParser` and no `CommandExecutor`, so nothing said can launch an app, set a timer or send a message. The only words handled are formatting ones, if the engine does not already do them: "new line" and "new paragraph", and the punctuation names.
- **Dictate is silent.** No spoken answer (`Commander`) and no pause of the music (no audio focus request): a haptic tick marks the start and the end, not the listening cue of Command. The sound of the user's own music reaching the microphone is the only cost.
- **Command keeps working as it does**, and when it does not understand what was said ("Sorry, I did not understand"), a later step could offer to type it instead. Not part of this item.
- **A mode is never changed while it listens.** Tapping the circle or the dictation mic while dictating stops it (and inserts), exactly as it stops Command; the other kind is started only from its own entry.
- The engine is chosen per kind (see the setting above), and both default to Whisper: a command holds free text (a song title and artist, a contact, a note) that the phone's own recognizer mangles, so Command needs the good engine as much as Dictate does. The phone's on-device recognizer stays as the fallback when there is no network (Bike Mode, riding with no signal), and as a choice. The settings page says that the audio of both goes to the speech service.

## How Command understands what was said

Three steps, each doing one job, and a language model only in the last resort:

1. **The engine hears it.** Whisper transcribes the audio freely. Its `prompt` field (OpenAI-compatible endpoints have one) takes a short text of words to expect, and Bar fills it with the names it knows: the contacts, the app names and nicknames, the artists and songs it has played, the names of the command book's own slots. This only biases the spelling and the recognition towards those words; it does not restrict the transcript, and it gives no guarantee, so the next steps cope with a wrong word.
2. **The command book parses it** (`IntentParser`, as it is today): the fixed part of a phrase ("play ...", "open ...", "set a timer for ...") is matched with the phrases of the command book, offline and free, and the rest is the slot ("Dog Days Are Over by Florence and the Machine").
3. **The slot is resolved against the real thing, not guessed by a model.** An app name is ranked against the installed apps and nicknames (`NameMatch`), a contact against the contacts, a song by the fuzzy search of Spotify. A close match is taken; two near matches, or none, are asked about ("Did you mean ...?") instead of acting.
4. **Only a phrase the book does not cover goes to the language model** (`LlmClient`, as today). Later, it can be asked for a structured answer instead of free text: given the transcript, the list of commands and the candidates found in step 3, it returns one command and its slot as JSON (a tool call), so it can pick only from what exists; anything outside the list, or a low confidence, is a "did not understand", never an action.

Why not let a model decide everything: the book is free, offline, instant and predictable ("set a timer" must never do something else), and Bike Mode has to work with no signal. A model adds a round trip, a cost and a way to be confidently wrong, so it is the fallback and the tie-breaker, not the front door.

## Playing the right song ("play ... by ...")

Today `SpotifyWebApi.search` sends the whole slot as the query, with `type=track,artist` and `limit=1`, and plays Spotify's single top result. "by" is not an operator of the Spotify search: the `q` parameter is free text, and only the field filters (`track:"..." artist:"..."`) are structured, so "dog days are over by florence and the machine" is searched with "by" as one more word. It often finds the right song, but with one result there is nothing to fall back on, and a title or artist that contains "by" ("Stand by Me") cannot be split reliably by guessing. So:

1. **One plain search, many candidates.** Search the whole slot as it is, with more than one result (check the current maximum of `limit` of the search endpoint before building: the Web API has been tightening its limits), and `market=from_token` so what is not available in the user's country is dropped.
2. **Rerank them here, by how well title and artist explain what was said.** For each track: normalise both sides (lower case, no punctuation, no "(Remastered 2011)", "feat. ...", "- Single Version"), then score the coverage in both directions: how much of what was said is found in the title plus the artist, and how much of the title plus the artist was said. Full coverage wins, and a cover or live version with extra words scores lower. This considers every possible split of a "by" without trying them one by one: "Stand by Me by Ben E. King" is explained fully by the track "Stand by Me" of Ben E. King, and by nothing else.
3. **No split searches in the first version.** The only case they would help is a song missing from the candidates altogether, which a larger limit already makes rare. If the logs show misses, a second query with the field filters (`track:"..." artist:"..."`, from each " by " in turn) is a small addition later.
4. **Below a threshold, do not guess.** When no candidate explains the words well, or the top two are close, say "Did you mean ..., or ...?" and take the answer, instead of playing the first.
5. **Personalisation is done here, not by Spotify.** As far as is known, the search of the Web API is not personalised (the same query gives the same ranking for every user, by text match and popularity; unverified, check it); Spotify's own app is a different system. So a small bonus is added to the score of step 2 for the user's own music: artists in their top artists, and a larger one for a song in their library or recently played. It is a tie-break only: a clear text match always beats a favourite. It needs more Spotify permissions (`user-top-read`, `user-read-recently-played`, `user-library-read`), so the user logs in to Bar's Spotify connection once more, and the lists are fetched now and then and kept (`GET /me/top/artists`, `/me/top/tracks`, `/me/player/recently-played`, `/me/tracks/contains` for the library), never on the path of a command.
6. **The same cached list feeds the speech engine.** The names of the top artists and songs are also what goes into the `prompt` field of Whisper (step 1 of the section above), so "Florence and the Machine" is more likely to be heard right, and then ranked right.

## Dutch, Spanish and other languages

The user listens to a lot of music in Dutch and Spanish, so titles and artists are often not English, while the command words ("play") are. (Unverified details are marked: check them before building.)

- **Whisper is multilingual** (Dutch and Spanish among about a hundred languages), but it detects **one language per recording**. "Play Odio by Romeo Santos" is the hard case: English command words around a Spanish title. If it decides on English, the title may come out as an English approximation ("oh dee oh"); if on Spanish, "play" may be mangled.
- **Do not force the `language` parameter** for Command: forcing English would anglicise every Dutch and Spanish title. Leave it on automatic.
- **The prompt hint does most of the work.** The cached names of the user's top artists and songs (see "Playing the right song"), spelled correctly with their accents, go into Whisper's `prompt`, so "Odio" or a Dutch title is far more likely to be written right.
- **Strip accents on both sides when matching.** Normalise with Unicode decomposition (NFD, drop the combining marks) in the scoring of the candidates, so "Señorita" matches "senorita" and "Beyoncé" matches "Beyonce".
- **Match words fuzzily, not exactly.** A foreign title is often transcribed as an approximation, so each word is scored by edit distance (or a phonetic key such as Double Metaphone) instead of equality, and the threshold of "Did you mean ...?" is set with that in mind.
- **The personalisation bonus matters more here:** a mis-heard title that is close to a song of one of the user's top Dutch or Spanish artists should beat an unrelated song with a better text match.
- **Spotify's side needs nothing:** the catalogue holds the titles in their own language, and `market=from_token` already limits it to the user's country.
- **Command words stay English** (the command book is English). Dutch or Spanish command words ("speel ...", "pon ...") would need phrases of their own in the book: a separate wish, not part of this item.
- **The on-device fallback is weaker with mixed languages**, because the phone's recognizer works with one locale at a time. One more reason Whisper is the default.
- **Dictate:** Whisper handles a whole message in Dutch or Spanish. Switching language in the middle of a sentence is weaker, so Dictate gets a **language** setting, automatic by default, for when it gets it wrong.

## The UI

Everything is drawn by Bar, over the app, in windows that cannot take focus (as the bar, the menu and the search panel already are, `FLAG_NOT_FOCUSABLE` in `TYPE_ACCESSIBILITY_OVERLAY`), so the field keeps the input focus and the keyboard stays open throughout.

**Starting it**

- **Long press menu of the circle:** **Dictate** next to **Command**. Always available, and the only entry when no keyboard is up.
- **The dictation mic, a one-tap entry that is there only when it is useful:** while a keyboard is showing, a mic button appears on the bar (a slot beside the circle, so the recent apps keep their place) and goes away when the keyboard does. Bar sees the keyboard through the accessibility windows (`flagRetrieveInteractiveWindows` is already set; the keyboard is the window of type `TYPE_INPUT_METHOD`), and may also see which field is focused through the focus events (`typeViewFocused`, to be added to the service config). One tap on the mic starts dictation, and one tap stops it.
- Tap to start, tap to stop, as Command does, so there is one habit. Holding the mic to talk and releasing to insert (push to talk) is an option to try for short inserts; open question, decided on the phone.

**While it runs** (all of this is state of the bar, so it is Compose in `NavBarContent`, with a `@Preview` per state, and a new `VoiceMode` of the `VoiceSession` next to `VoiceSessionState`)

1. **Idle, keyboard up:** the mic, in the bar's grey scale.
2. **Listening:** the mic and the circle are red as for Command, and a small chip floats just above the keyboard, with the length of the recording and a level meter that follows the voice (the recording is Bar's own, so the level is known), and a close button that drops the recording without inserting. Whisper is not streamed, so the chip shows no partial text, only that it is hearing.
3. **Working:** the mic is dimmed and spins while the audio is sent and the text comes back (about a second for a short recording). Tapping it cancels.
4. **Done:** a haptic tick, and the chip shows the start of the inserted text with **Undo** for a few seconds, then goes away. **Undo** removes what was inserted, if the field still holds it; if the field has changed since, the button is gone.
5. **Could not insert:** the chip says "Copied, paste it", and the text is on the clipboard (the fallback above). **Could not hear / no network:** the chip says so with **Try again**, and the recording is kept until it is dismissed, so a failed upload is not a lost sentence.

**Which field it goes into**

- The field with the input focus is found when dictation **starts** (`findFocus(FOCUS_INPUT)`) and found again when the text comes back. If it is the same field (same node, still focused, still editable), the text goes in at the cursor, or over the selection. If focus has moved to another field, or left the app, nothing is typed into the wrong place: the text goes to the clipboard and the chip says so.
- A long recording is cut into segments at pauses, and each piece is inserted when it comes back, so a long dictation shows up while the user is still talking, and an error loses only one piece. First version: one piece, with a cap on the length.
- Password fields and fields that are not editable are never dictated into (Bar does not even offer the mic for them).

## Notes

- Why Bar, not a new IME app: Bar already has the pieces: the `SpeechToText` interface (today only `AndroidSpeechToText`, which prefers on-device recognition), the microphone permission flow, the foreground service pattern for recording, the listening cue, the global accessibility service (`canRetrieveWindowContent`), the overlay with its long press menu, the Ktor stack with the `INTERNET` permission, and `ClipboardGateway`. The voice commands and Dictate both need "record, send the audio to a good engine, get text", so it is built once behind `SpeechToText`.
- Why not an IME: the user wants to keep their normal touch keyboard as the IME, and Bar only inserts text from the side. An IME also gets only `commitText`, which is more robust than accessibility insertion, but it means giving up the touch keyboard or switching keyboards for every dictation.
- Cost: hosted Whisper is pay per use (OpenAI was about $0.006 per minute of audio at the time of writing; Groq has a free tier and lower prices; check current prices). A key is entered by the user and stored like the other keys of the voice settings.
- Unknowns to test on a real phone (CI builds only, through AppHub): that tapping the overlay keeps the input focus and the keyboard open in common apps (the Claude app, a browser, Signal, Notes), and which apps accept `ACTION_PASTE` and `ACTION_SET_TEXT`.
- Recording while another app is on screen needs the foreground service of type microphone; Bike Mode already has one (`AndroidBikeModeForeground`), reuse it.
- Also open, for the phone: whether the mic should take a slot of the bar or sit above the keyboard, and whether a double tap of it should insert and then press the app's own Send (not in the first version).
- Not in this item: Bar as an IME, an on-device Whisper model (the user finds the offline models not good enough), and a language-model cleanup pass (above, later).
