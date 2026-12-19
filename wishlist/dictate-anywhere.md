# Dictate anywhere

## Summary

Voice typing in any app, started from Bar: speak, and the text is inserted into the field that has focus, while the touch keyboard stays the active IME. The existing **Speak** item of the circle's menu is renamed **Command**, so the two kinds of voice input have clear names. Built first, with the phone's own recognizer (`AndroidSpeechToText`); it gets the better engine when [Whisper speech engine](whisper-speech-engine.md) lands.

## Build order

Four items, built in this order, one PR each (the PR deletes its own file): 1. [Dictate anywhere](dictate-anywhere.md), 2. [Whisper speech engine](whisper-speech-engine.md), 3. [Play the right song](command-song-matching.md), 4. [Voice hints, your music and languages](voice-hints-and-languages.md). Each is tested on the phone through AppHub before the next starts; if a test shows that an assumption was wrong, fix the files of the later items in the same PR.

**Step 1, and why it is first:** the riskiest unknown of all four items is whether tapping Bar's overlay keeps the field focused and whether paste works in the apps the user uses. This item can be built and tested on the phone with the recognizer Bar already has, so that is settled before anything is spent on Whisper. If it does not work, change the plan (the other items would change with it).

## Desired behaviour

- The long press menu of the circle: **Speak** is renamed **Command** (the menu label, the strings and `readme.yml`, which describes the menu: the code keeps `VoiceSession`), and a new **Dictate** item is next to it. Choosing Dictate listens (the circle is red, as for Command); tapping the circle again stops, and the transcript is inserted into the focused text field of the app on screen.
- The touch keyboard stays as it is, and the field keeps focus: tapping Bar must not dismiss the keyboard or take the input focus.
- Insertion goes through the accessibility service (Bar is not an IME): find the focused field with `findFocus(FOCUS_INPUT)`, and insert the text at the cursor, replacing the selection if there is one. The first choice is the clipboard with `ACTION_PASTE` (it inserts at the cursor and keeps undo history and spans); if that fails, read the field's text and selection, splice the transcript in, and write it back with `ACTION_SET_TEXT` and `ACTION_SET_SELECTION`.
- When there is no focused field, or the field refuses both (some Compose, WebView and custom-drawn fields, terminals, password fields), leave the transcript on the clipboard and say so (see the UI).
- First version: one recording, one insert, with a cap on the length (a named constant).

## Dictate versus Command

Two kinds of voice input, with opposite jobs: **Command** is a command for Bar to act on ("open Spotify", "set a timer"), and its answer is spoken. **Dictate** is text for the app on screen, and Bar does nothing with it except insert it. They must never be guessed apart from what was said, because a wrong guess either runs a command the user meant to type ("open Spotify" in a message) or types out a command the user meant to run.

- **The entry point decides, never the content.** Each kind has its own entry, and the mode is fixed before listening starts: the two items of the circle's menu, and the dictation mic (below), which only dictates. No command detection inside Dictate, no "Bar, ..." wake phrase and no language model deciding which it was.
- **Dictate only types.** The transcript goes through no `IntentParser` and no `CommandExecutor`, so nothing said can launch an app, set a timer or send a message. The only words handled are formatting ones, if the engine does not already do them: "new line", "new paragraph", the names of punctuation.
- **Dictate is silent.** No spoken answer (`Speaker`) and no pause of the music (no audio focus request): a haptic tick marks the start and the end, not the listening cue of Command.
- **A mode is never changed while it listens.** Tapping the circle or the mic while dictating stops it (and inserts), exactly as it stops Command; the other kind starts only from its own entry.
- Until [Whisper speech engine](whisper-speech-engine.md) exists both kinds use the phone's recognizer; then each kind has its own engine setting.

## The UI

Everything is drawn by Bar, over the app, in windows that cannot take focus (as the bar, the menu and the search panel already are: `FLAG_NOT_FOCUSABLE` in `TYPE_ACCESSIBILITY_OVERLAY`), so the field keeps the input focus and the keyboard stays open throughout.

**Starting it**

- **The long press menu of the circle:** always available, and the only entry when no keyboard is up.
- **The dictation mic**, a one-tap entry that is there only when useful: while a keyboard is showing, a mic button appears on the bar (a slot beside the circle, so the recent apps keep their place) and goes away with the keyboard. Bar sees the keyboard through the accessibility windows (`flagRetrieveInteractiveWindows` is already set; the keyboard is the window of type `TYPE_INPUT_METHOD`), and which field is focused through the focus events (`typeViewFocused`, to be added to the service config). It is not offered for password fields or fields that are not editable. One tap starts, one tap stops, as Command does.

**While it runs.** All of this is state of the bar, so it is Compose in `NavBarContent` with a `@Preview` per state, a new `VoiceMode` (Command, Dictation) next to `VoiceSessionState` in `VoiceSession`, and the chip a Compose view in its own non-focusable overlay window above the keyboard.

1. **Idle, keyboard up:** the mic, in the bar's grey scale.
2. **Listening:** the mic and the circle are red as for Command, and the chip shows the length of the recording (the elapsed time comes down from the controller as state: no clock read in a composable), a level meter that follows the voice, and a close button that drops the recording without inserting. No partial text: Whisper is not streamed.
3. **Working:** the mic is dimmed and spins while the audio goes and the text comes back. Tapping it cancels.
4. **Done:** a haptic tick, and the chip shows the start of the inserted text with **Undo** for a few seconds. **Undo** removes what was inserted if the field still holds it; if the field has changed since, the button is gone.
5. **Could not insert:** the chip says "Copied, paste it", and the text is on the clipboard (`ClipboardGateway`). **Could not hear, or no network:** the chip says so with **Try again**; with the phone's recognizer that listens again, and with Whisper the recording is kept until dismissed, so a failed upload is not a lost sentence.

One-off messages to the chip go through a `Channel` exposed as a `Flow`, never in the UI state.

**Which field it goes into**

- The focused field is found when dictation **starts** and again when the text comes back. If it is the same field (same node, still focused, still editable), the text goes in at the cursor or over the selection. If focus has moved to another field or left the app, nothing is typed into the wrong place: the text goes to the clipboard and the chip says so.

## Conventions to follow

- Strings in `strings.xml`, 48dp touch targets, a preview per composable and per state, small classes with one job (a `DictationInserter` that only inserts, a `FocusedFieldFinder` that only finds, a controller that steps them), no all-caps names, Koin only wires.
- Do not try to switch the accessibility services back on after an update (`CLAUDE.md`): the new focus event type is only picked up when the service is enabled from an install through AppHub, which the user already does.
- Unit tests: the splice of the transcript into a text and selection (a pure function: at the cursor, over a selection, at the ends), and the choice between paste and set-text.

## Open questions, for the phone (CI builds only, through AppHub)

- That tapping the overlay keeps the input focus and the keyboard open in common apps (the Claude app, a browser, Signal, Notes), and which apps accept `ACTION_PASTE` and `ACTION_SET_TEXT`.
- Whether the mic takes a slot of the bar or sits above the keyboard, and whether to hold it to talk and release to insert (push to talk) for short inserts.
- Recording while another app is on screen needs the foreground service of type microphone: `AndroidBikeModeForeground` already is one, to reuse.

## Not in this item

Bar as an IME, segments inserted while still speaking (later), pressing the app's own Send after inserting, a cleanup pass of the text by a language model (later, with its own setting), anything about the commands or music.
