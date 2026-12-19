# Whisper speech engine

## Summary

A better speech engine for Bar: a new `SpeechToText` implementation that records the audio and sends it to a hosted Whisper endpoint, used by Dictate and by the voice commands (Command), with the phone's own recognizer kept as the fallback. Second of four items: [Dictate anywhere](dictate-anywhere.md) comes first and works with the phone's recognizer; [Play the right song](command-song-matching.md) and [Voice hints, your music and languages](voice-hints-and-languages.md) build on this one.

## Build order

Four items, built in this order, one PR each (the PR deletes its own file): 1. [Dictate anywhere](dictate-anywhere.md), 2. [Whisper speech engine](whisper-speech-engine.md), 3. [Play the right song](command-song-matching.md), 4. [Voice hints, your music and languages](voice-hints-and-languages.md). Each is tested on the phone through AppHub before the next starts; if a test shows that an assumption was wrong, fix the files of the later items in the same PR.

**Step 2.** Dictate already exists by now, so this item swaps the engine behind `SpeechToText` and improves Dictate and Command at once. Before building, the user picks a provider and gets a key (entered on the settings page of the app: never in a chat or a file).

## Why

The phone's recognizer (`AndroidSpeechToText`, which prefers on-device) is as good as a typical keyboard's mic, and mangles free text: song titles, artist names, contacts, non-English words. The user finds the offline models not good enough, and wants the engine of the Claude app's dictation, which cannot be used from another app. Hosted Whisper is the best one with an API.

## Desired behaviour

- A new `WhisperSpeechToText` implements `SpeechToText` (`start`, `awaitResult`, `stopListening`, `cancel`): it records the microphone, and on `stopListening` sends the audio to an OpenAI-compatible transcription endpoint and returns the text. No streaming: the text comes back at the end (about a second for a short recording).
- **Settings**, on the Voice commands and Bike Mode page, kept in DataStore like the other voice settings: the base URL, the model name and the API key of the endpoint (so OpenAI, Groq or a self-hosted server all work), and a **language** setting, automatic by default (see the multilingual notes of [Voice hints, your music and languages](voice-hints-and-languages.md): forcing a language anglicises or mangles the rest).
- **Which engine is used**, a setting for Command and one for Dictate, each Whisper (the default once a key is set) or the phone's recognizer. With Whisper chosen but no network, no key or a failed call, Command falls back to the phone's recognizer so Bike Mode still works riding with no signal; Dictate keeps the recording and offers **Try again** instead (its UI is in [Dictate anywhere](dictate-anywhere.md)).
- `SpeechToText.start()` takes an optional list of **hints** (words to expect), passed to the endpoint's `prompt` field. This item only adds the parameter and passes it through; what fills it is in [Voice hints, your music and languages](voice-hints-and-languages.md).
- The recording is capped in length (the limit is a named constant, with the size limit of the endpoint in mind), and the audio is kept until the call has succeeded, so a failed upload is not a lost sentence.
- The settings page says that the audio goes to the speech service chosen (and only then).

## Conventions to follow

- Network code as in `docs/networking.md`: Ktor with the OkHttp engine, the response is an `XDto` with every property nullable (`TranscriptionDto`), a lenient `Json`, mapped to a domain model at the edge; failures are caught and logged, never crash; **`NetworkLogInterceptor()` on the client** (Bar's `HttpClientFactory` already does it).
- Koin only wires: the Whisper client, its config (timeouts, the cap, the audio format) and the recorder are classes and objects of their own that the module calls; qualifier names in `KoinQualifier`.
- Small classes with one job: the recorder (audio to a file or buffer), the client (one call) and `WhisperSpeechToText` (the steps in order) are separate. Names in camel case with no all-caps (`WhisperClient`, not `WhisperAPIClient`).
- Strings in `strings.xml`; the settings fields are touch targets of at least 48dp, with a preview each.
- Unit tests: the DTO mapping (missing fields, an error body), the choice of engine with and without network and key (a pure function), the length cap.

## Open questions

- The default provider and model (the cheapest that is good enough: Groq's hosted `whisper-large-v3` models, or OpenAI's; check the current ones and their prices before building).
- The cap on the length of a recording, and the timeout of the call (shorter for Command, where the user is waiting).
- Audio format and sample rate that keep the upload small without hurting the recognition.

## Not in this item

Streaming or partial results, an on-device Whisper model, a cleanup pass by a language model, anything about inserting the text or about music.
