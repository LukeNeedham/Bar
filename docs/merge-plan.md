# Merging BikeMode into Bar

Decided: one app, **Bar**. BikeMode becomes a mode inside Bar, and the `LukeNeedham/BikeMode` repo is retired once Bar covers it.
BikeMode's stored data (names, places, notes, keys) is not migrated: it is re-entered once.

## Goals
- A mic button in the bar for voice search and voice commands (the BikeMode command set).
- A Bar setting that turns on Bike Mode: the current BikeMode, voice only, pocket-safe (black screen, touch shield, headset button).
- One permission setup, one settings page, one APK, one CI.

## Principles
- **Lazy permissions.** Bar's first run stays at two permissions (accessibility, usage access). Microphone, notification access, battery
  exemption, overlay and the Signal accessibility service are asked only when the feature that needs them is first used.
- **Separate components, shared code.** The Bar accessibility service and the Bike Mode foreground service stay apart, so a Bike Mode
  crash cannot take down the navigation bar. They share the voice code, which lives in the `voice` package.
- **Bar's limits stay Bar's.** The bar only shows in portrait with 3-button navigation. Bike Mode must work regardless.
- Package `com.lukeneedham.bar.voice.*`. Every page keeps the `XPage` / `XPageContent` / `XViewModel` / `XUiState` shape.

## Phases
1. **Voice core into Bar** (done): the platform-independent code of BikeMode (commands, phrase compiler, intent parser, controller,
   LLM client, notes, Spotify web API) and its tests, in `commonMain/.../bar/voice`, plus the speech strings and Ktor dependencies.
   Nothing is wired up yet, so Bar behaves exactly as before.
2. **Android platform layer** (done; no UI; the Spotify sign-in intent filter comes with the pages in phase 4): speech to text, speaker, audio focus, music control, recorder, navigation launcher, headset monitor,
   data stores, Koin modules, and the manifest entries (all lazy).
3. **Mic button in the bar** (done; the microphone is asked for at the first tap, voice messages to Signal stay Bike Mode only): tap to record, run the command through the controller, speak the answer.
4. **Bike Mode in Bar** (this PR; Bike Mode starts from the Voice commands and Bike Mode page, reached from Bar's settings): the pages (Bike Mode, Commands, Notes, voice settings), the foreground service, touch shield, exit gesture, and
   the Bar setting that turns it on.
5. **Retire BikeMode** (done except archiving the repo and uninstalling the app, which are the owner's): the wishlist items (`animate waking`, `test-record`) are moved here, and the README of BikeMode points to Bar.

## Known details
- The Spotify redirect URI is still `bikemode://spotify`, because the user's own Spotify developer app is registered with it. Changing
  it means re-registering; do it with phase 4 if wanted.
- BikeMode's install keeps its own package; the two can run side by side until phase 5.

## Decided later
- Only the separate BikeMode app is to be removed. Bike Mode inside Bar stays.
- Voice messages from the mic button use Bike Mode's flow (`VoiceMessageFlow`): record until the next tap, then hear, send, record again or
  cancel by voice. Signal has no public API for sending, so the send is the accessibility handoff that Bike Mode uses (share the file to
  Signal, the accessibility service picks the contact and taps send). Other routes: `signal-cli` as a linked device, or a manual share.
- The Spotify redirect stays `bikemode://spotify`.
