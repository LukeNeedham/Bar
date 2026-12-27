<!-- Generated from readme.yml by LukeNeedham/ci-workflows (docs/readme.md). Edit readme.yml, not this file. -->
<p align="center">
  <img src="app-icon.png" width="128" alt="Bar icon">
</p>

# Bar

A navigation bar made of your recent apps, with app search.

## Description

Bar replaces the system's 3-button navigation bar with one of its own: your four most recent apps (not the one on
screen; Bar counts too, but only its settings page, so they are one tap away), so switching apps is one tap at the bottom of the screen, listed from the left edge, with a search circle on the
right. Long press an app icon for its options (open, app info, nicknames, force stop, uninstall); Nicknames opens Bar's settings on that app's nicknames with the keyboard up. Double tap the circle to jump back to the app you were in before, or long press it for a menu with Command (a voice command), Dictate (voice typing into the app on screen) and Tasks (the system's task switcher). Tap the circle and type part of an app's name with the on-screen keyboard (the app's own, so no system keyboard shows): the apps that match (letters in order, found much as the KISS launcher finds them), the most recently used first, scroll along the bar in place of the usual icons (your recent apps, in order, while nothing is typed). Tap one, or tap the icon of the best match beside the text to open it. Each app can be given nicknames on the App nicknames page of the settings, and searching for a nickname finds the app too. Swipe in from either side edge to go Back, as gesture
navigation does.

Command, in the long press menu of the circle, runs one voice command at a time: choose it, speak, and tap the mic that appears beside the circle to stop (it is red while it listens, and it spins as soon as you tap it to stop, while the words are worked out; a second tap right after the first is ignored, a later one cuts the command short; the circle itself always stays white). Command makes no sound: what Bike Mode would say aloud ("Note saved.", an answer, the reason something failed) is written in the middle of the bar instead, over the apps, for a few seconds (longer for a longer text), and a tap on it, a new command or the search takes it away; only Bike Mode speaks and plays the listening sounds. It understands the music, volume, time and date commands of BikeMode, and sets or cancels timers and alarms in the clock app ("set a timer for ten minutes", "set an alarm for half past seven", "cancel the timer", "what alarms do I have", "show my alarms"), and "open Spotify" to open an app by name, and "message Abdul" to open your chat with Abdul in the messaging app you always use for them (Signal or WhatsApp; Bar opens the chat itself by its deep link, with no accessibility needed, and does not send anything). Neither app can open a chat by name, only by phone number, so people are added once on the Contacts page of the settings: Add a contact opens the phone's contact picker (Bar asks for the contacts permission the first time) and keeps the name, the phone number and a copy of the photo, which the page shows, and a button on each row switches the app that person is messaged in (Signal or WhatsApp). A person can also be written by hand on a line of Names and places of the Voice commands page, which wins over the Contacts page: `abdul = Abdul Karim | | signal +447700900123` (spoken names, Signal contact, address, app and number). "Message Abdul" finds a contact by their full name, first name or any word of it. The phrases of the command book are the fast, offline way: what fits none of them is sent to the language model, which calls the matching tool (the same commands: music, volume, time, timers, alarms, navigation, notes, apps, songs, voice messages) or answers in words, so you do not have to remember the exact phrase; with no model set up, or no signal, it is not understood. To ask the model a question directly, start with "Genie" (or "hey Genie"), and the rest goes to the model whatever it sounds like, which is the way to ask something that would otherwise fit a phrase of the book ("Genie, go to sleep"); "Genie" in the middle of a sentence or on its own does nothing. "Play Dog Days Are Over by Florence and the Machine" searches Spotify once and picks the song whose title and artist best explain the words (accents, a "by" in a title and a close misspelling are fine); in Bike Mode, when no song stands out it asks "Did you mean A, or B?" and plays the one you answer with (the first, the second, or no), and Command, which cannot ask, plays the best. Songs are played through Spotify's App Remote library, which starts the Spotify app by itself when it is not running (the first time, Spotify asks you to allow Bar, with the Spotify app in front: Settings, Spotify, Allow Bar in Spotify); the search still uses the Spotify Web API. "New wishlist item for Lyric Tutor" adds an item to the wishlist of that app (the apps are those of ci-workflows' apps.json; spaces, case and a close misspelling do not matter, and when two apps could be meant it says which instead of guessing): the next listening is the item, which you can also say in the same breath ("new wishlist item for Lyric Tutor, I want the back button pink"), the language model writes it up as a short title and a clean text without adding anything, and AppHub, which holds the GitHub token (Bar never has one, and Bar must be installed through AppHub), commits it to the app's `wishlist/`. Bar then says it is on the repo and asks "Start work on it now?"; answer with the next listening ("yes" copies the prompt and opens Claude Code on the item, "no" leaves it); an item AppHub could not take yet is kept on the phone, and Bar says so and hands it over when it can (it tries again when Bar starts). In Command the words are written in the bar, in Bike Mode they are spoken. "Send a voice message to Judith" records until the next tap; tap again and say "send it", "hear it", "record again" or "cancel", and the message goes to Signal through the accessibility service (it needs the overlay and accessibility permissions of the Voice commands page); "Test voice commands" on the same page has a choice of exactly one of the speech models set up on the Models page (a hosted one or the phone's own recognizer, with no fallback: a failure shows its error) and one button that listens (or, with Written input, a text box and a button that sends a typed command, which is then handled exactly like the text of a listening) and then shows what was heard (or typed), how it was cleaned, which phrases of the command book fitted, how the slot was filled, the command and parameters that came out and, for a song, how Spotify's results are scored and whether it would play or ask, without carrying anything out; a button under the result, Carry out command, then runs it for real when you tap it (without a sound) and shows what actually happened (a song that plays, a clock app that did not answer) and the words it says, each with a Narrate button that says them out loud with the voice of the app, as in Bike Mode (a voice message is not sent from there); the same page keeps a running total of what each speech model was used for (requests, minutes of audio, tokens where reported) with an estimated cost; the conversations with the language model are kept on the phone (a Room database) and can be read like a messaging app on the Conversations page of the Voice commands settings, one item for each Bike Mode session or topic; the names for maps, Spotify, notes and the phrase list are set up on the Voice commands and Bike Mode page of the settings. Speech is recognized by the active speech model of the Models page: Whisper, a hosted speech service (Groq, OpenAI or a server of your own), when its key is set: the audio is sent to it, and only then, and quiet speech such as a whisper is made louder first, and Command and Bike Mode send the words they expect (the trigger words, your names from the aliases, the names of your saved contacts (in full and the first name alone, so that "message Abdul" is heard as Abdul) and the app nicknames, the names of your apps from ci-workflows' apps.json so that "new wishlist item for Lyric Tutor" is heard with the right name, a few command words) as hints, which make a spelling such as "Genie" more likely but do not force it; the test page can turn the hints off to compare. With no key or no network, the phone's own recognizer does it.

Bike Mode speaks with the phone's own voice, or with a cloud voice (OpenAI or ElevenLabs) that sounds natural: the answers of the language model are cut into sentences, the first is fetched and played while the next is fetched, and only the spoken text is sent. Whatever goes wrong (no key, no network, a failed or slow request) the phone's own voice speaks instead, so there is never a silence. The language model is told, by default, to answer briefly and in the metric system (kilometres, degrees Celsius); those rules ship with the app, show in a text box on the Voice commands page and can be edited there, with a button to bring the shipped ones back. The fixed phrases of the app use the same voice, and every sentence the cloud voice has made is kept on the phone (up to 50 MB, the least recently used go first), so a text that is spoken again is not sent to the provider again. A voice model has a button that plays a sample of its voice, with a text of your own or a preset.

Dictate types what you say into the field that has the focus, in any app, while your own keyboard stays up: choose it from the menu of the circle (or tap the mic that appears on the bar while a keyboard is showing over a text field), speak, and tap the mic again to stop. It never ends by itself, however long you talk or pause, only your tap ends it. The mic is red while it records, and the text goes in at the cursor, or over the selection. If the field cannot take it, or the focus has moved to another one, the text is left on the clipboard and a toast says so. It only types: nothing said in Dictate is run as a command, and it makes no sound. What it types follows how its owner types: fixed rules first (no full stop at the end, "by the way", "to be honest", "let me know", "at the moment", "in real life" and "on my way" as btw, tbh, lmk, atm, irl and omw, "ok" and "okay" as ok, all in lower case, and no comma before but, so, because or one of the short forms; the Oxford comma of a list stays), then the language model of the Models page tidies the punctuation (commas or dashes in place of full stops; it may not change a word, or its text is dropped), then the fixed rules again. With no language model, no signal or a slow answer, the fixed rules alone are used. The way of typing is a mode, chosen in the Dictate style section of the Voice commands settings: Informal (texting), for now the only one that tidies the text, and Unchanged, which types exactly what was heard; a formal mode can be added. Each mode that uses the language model has its own instructions for it, which you can rewrite there.

Bike Mode is Bar with only your voice: it keeps the screen awake, black and touch-proof in your pocket while you ride with wired earphones. Hold the earphone button to record and hold it again to stop; a short press still plays and pauses, two presses skip, three go back. Unplugging the earphones, or holding two fingers on the screen for three seconds, ends it. The microphone is asked for at the first tap.

The Models page of the settings is the one place for model credentials and choices. An account is a provider (OpenAI, Groq or a custom OpenAI compatible address, with a key) set up once and shared by every model on it, and you can add as many as you like. A model has a name of your own, a job (speech to text, language model, voice), an account and the provider's name for it (with a default for each provider). One model is in use for each job, everywhere in the app; the phone's own recognizer and voice are built in and need nothing. Dictate can use a speech model of its own, for example the phone's recognizer. A model whose account lacks its key says so, and keys are hidden by default. A build that updates an older one imports the old keys, endpoints and choices into accounts and models by itself, once, and leaves the old values where they were.

While a call is going on, in the phone app, WhatsApp or Signal, a green phone appears at the right of the bar (it needs notification access, the one the voice commands use for Spotify); tap it to return to the call in the app handling it.

Bar only appears in portrait with 3-button navigation, and hides on the lock screen.

## Screenshots

<img src="docs/screenshots/01-SettingsPage.png" width="240" alt="Settings Page">
<img src="docs/screenshots/02-ModelsPage.png" width="240" alt="Models Page">
<img src="docs/screenshots/03-SpotifySettingsPage.png" width="240" alt="Spotify Settings Page">
<img src="docs/screenshots/04-AccountPage.png" width="240" alt="Account Page">
<img src="docs/screenshots/05-ModelPage.png" width="240" alt="Model Page">
<img src="docs/screenshots/06-VoiceSettingsPage.png" width="240" alt="Voice Settings Page">
<img src="docs/screenshots/07-CommandsPage.png" width="240" alt="Commands Page">
<img src="docs/screenshots/08-NotesPage.png" width="240" alt="Notes Page">
<img src="docs/screenshots/09-ConversationsPage.png" width="240" alt="Conversations Page">
<img src="docs/screenshots/10-ConversationPage.png" width="240" alt="Conversation Page">
<img src="docs/screenshots/11-NicknamesPage.png" width="240" alt="Nicknames Page">
<img src="docs/screenshots/12-ContactsPage.png" width="240" alt="Contacts Page">
<img src="docs/screenshots/13-VoiceTestPage.png" width="240" alt="Voice Test Page">

## Getting started as a user

1. Install the latest build from the [AppHub](https://www.lukeneedham.com/apphub) app, or download the APK from the [Releases](https://github.com/LukeNeedham/Bar/releases) page.
2. Open Bar once. It shows two permissions to grant: the **accessibility service** (to draw the bar over the navigation bar) and **usage access** (to know which apps you used recently).
3. If the accessibility switch is greyed out, tap **Open app info**, then ⋮ and **Allow restricted settings**, and go back.
4. Switch both on, and the bar appears.
5. Update Bar through AppHub: it installs the way an app store does, and accessibility then stays on. An update installed from a downloaded file switches accessibility off, and an app cannot switch it back on itself (docs/known-limitations.md): switch it back on in Settings > Accessibility > Bar.

Requires Android 6.0 (API 23) or newer.

## Getting started as a developer

Requirements: JDK 17 and the Android SDK (platform 36), for example through Android Studio.

```
git clone https://github.com/LukeNeedham/Bar.git
cd Bar
./gradlew assembleDebug    # the APK is in app/build/outputs/apk/debug/
./gradlew test             # unit tests
```

Every pull request is built by CI, which comments on it with a link to install the APK.

Like all my apps, it follows the shared architecture and conventions (single activity, Jetpack Compose, Navigation 3, MVVM with every page split into a `Page` and a `PageContent`, Koin): see [ci-workflows](https://github.com/LukeNeedham/ci-workflows/blob/main/docs/new-app.md).

## Wishlist

What is wanted next is in the [wishlist](https://github.com/LukeNeedham/Bar/tree/main/wishlist), one Markdown file per idea.

## License

All rights reserved. See [LICENSE](LICENSE).
