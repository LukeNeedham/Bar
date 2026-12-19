# Dictate anywhere

## Summary

Voice typing in any app, started from Bar: speak, and the text is inserted into the field that has focus, while the touch keyboard stays the active IME. It uses a better speech engine than the phone's own recognizer.

## Desired behaviour

- The long press menu of the circle has a new **Dictate** item, next to **Speak**. Choosing it listens (the circle is red, as for Speak); tapping the circle again stops, and the transcript is inserted into the focused text field of the app on screen.
- The touch keyboard stays as it is, and the field keeps focus: tapping Bar must not dismiss the keyboard or take the input focus.
- Insertion goes through the accessibility service (Bar is not an IME): find the focused field with `findFocus(FOCUS_INPUT)`, and insert the text at the cursor, replacing the selection if there is one. The first choice is the clipboard with `ACTION_PASTE` (it inserts at the cursor and keeps undo history and spans); if that fails, read the field's text and selection, splice the transcript in, and write it back with `ACTION_SET_TEXT` and `ACTION_SET_SELECTION`.
- When there is no focused field, or the field refuses both (some Compose, WebView and custom-drawn fields, terminals, password fields), leave the transcript on the clipboard and say so with a short toast.
- Speech recognition is better than the phone's: a new implementation of `SpeechToText` records the audio and sends it to a hosted Whisper endpoint (OpenAI-compatible: a base URL, a model name and an API key, set on the Voice commands and Bike Mode page of the settings, so Groq, OpenAI or a self-hosted server all work). It is used for Dictate, and the voice commands can use it too, so they get the better engine as well. Which engine to use for each (this one or the phone's on-device recognizer) is a setting.
- The call goes through the Ktor client with the debug kit network log, as every network call does (`networking.md` in ci-workflows), and the recording is capped in length.
- Later, as a separate step: an optional cleanup pass of the transcript by a language model (punctuation, technical terms, filler words) before it is inserted, with its own on/off setting. Not part of the first version.

## Notes

- Why Bar, not a new IME app: Bar already has the pieces: the `SpeechToText` interface (today only `AndroidSpeechToText`, which prefers on-device recognition), the microphone permission flow, the foreground service pattern for recording, the listening cue, the global accessibility service (`canRetrieveWindowContent`), the overlay with its long press menu, the Ktor stack with the `INTERNET` permission, and `ClipboardGateway`. The voice commands and Dictate both need "record, send the audio to a good engine, get text", so it is built once behind `SpeechToText`.
- Why not an IME: the user wants to keep their normal touch keyboard as the IME, and Bar only inserts text from the side. An IME also gets only `commitText`, which is more robust than accessibility insertion, but it means giving up the touch keyboard or switching keyboards for every dictation.
- Cost: hosted Whisper is pay per use (OpenAI was about $0.006 per minute of audio at the time of writing; Groq has a free tier and lower prices; check current prices). A key is entered by the user and stored like the other keys of the voice settings.
- Unknowns to test on a real phone (CI builds only, through AppHub): that tapping the overlay keeps the input focus and the keyboard open in common apps (the Claude app, a browser, Signal, Notes), and which apps accept `ACTION_PASTE` and `ACTION_SET_TEXT`.
- Recording while another app is on screen needs the foreground service of type microphone; Bike Mode already has one (`AndroidBikeModeForeground`), reuse it.
- Not in this item: Bar as an IME, an on-device Whisper model (the user finds the offline models not good enough), and a language-model cleanup pass (above, later).
