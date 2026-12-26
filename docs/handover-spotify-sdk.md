# Handover: Spotify through the App Remote SDK

For whoever picks this up next. Background and findings: [spotify-app-remote.md](spotify-app-remote.md).

## Decision

Bar plays music **only** through the Spotify App Remote SDK. The Web API is kept for **search and its sign in** and nothing else. The Web API playback route
(device list, picking the phone, starting the Spotify app, retries, the `:play` uri fallback) was **removed**, because it was not reliable. Do not add a fallback back.

## Where things are

| What | Where |
| --- | --- |
| Port and result | `commonMain/.../voice/spotify/SpotifyRemote.kt`, `RemoteResult.kt` |
| SDK implementation | `androidMain/.../voice/platform/AndroidSpotifyRemote.kt` (Koin: `AndroidVoiceModule`) |
| Playing a song | `AndroidMusicController.play` -> `remote.play(uri)`; search stays `SpotifyWebApi.searchSongs` |
| The AAR | `app/libs/` (+ README, licence); `app/build.gradle.kts` (`files(...)`, `libs.gson`) |
| Spotify settings page (client ID, sign in, allow Bar) | `SpotifySettingsPage`, `SpotifySettingsViewModel`, `SpotifyAllowSection`; opened from the home Settings page |
| Probe | `SpotifyProbeSection`, `VoiceTestViewModel.onProbePlayNow/Later`, Test voice commands page |
| Tests | `VoiceTestViewModelTest` (probe), `VoiceSettingsViewModelTest` (fake remote) |

## State of the work

- Done: the SDK plays songs and artists; the Web API playback code, `SpotifyApp`/`AndroidSpotifyApp`, `SpotifyDevicePicker` (and its test) and the device/play DTOs are gone;
  the settings page has the one-time **Allow Bar in Spotify** step; the probe stays as a diagnostic; the findings and setup are documented.
- Proven on the owner's phone (probe, before this change): connect after allowing, Spotify killed or force stopped, Bar in the background, screen off.
- **Not run by the author**: nothing in this change was built or run on a phone; CI is the compile and unit-test run. The **first thing to do** is
  the manual check below.

## Manual check (do this first)

1. Install the build. In Spotify's dashboard make sure the package, SHA-1 and redirect URI of the one-time setup are set.
2. Settings > Spotify: client ID set, **Connect Spotify**, then **Allow in 10 seconds**, open Spotify, **Allow**. The card says *Connected*.
3. Force stop Spotify. In Command or Bike Mode say "play Dog Days Are Over by Florence and the Machine": it plays, with Spotify started by the SDK.
4. Repeat with the screen off and Bar in the background.
5. Before allowing (fresh install): saying a song must fail with a clear reason on the Test voice commands page ("Spotify has not allowed Bar yet...").

## Open items, in order

1. **Release build / R8**: build a release, play a song. Add keep rules for `com.spotify.**` and gson's reflection if it fails.
2. **First-time failure in Bike Mode**: a not-allowed result is spoken as the generic "could not play". Add a phrase (and a `PlayResult`/`ExecutionOutcome`) that says
   "open Spotify and allow Bar in the settings", using `RemoteResult.Failed.isNotAllowed`.
3. **Startup latency**: every play connects and disconnects (about 0.5 to 2 s). If it matters, keep one connection while Bike Mode is on.
4. **Scopes of the Web API sign in**: `SpotifyWebApi.scopes` still asks for playback scopes that search does not need. Trimming them forces a re-sign-in; harmless to leave.
5. **Use the SDK for more** (the owner wants this later): current track (`PlayerApi.subscribeToPlayerState`), pause/resume/skip, queue, library. Move the media-session
   controls of `AndroidMusicController` only if the SDK proves more reliable.
6. **Release signing**: add the release key's SHA-1 as another Android package entry on the dashboard.

## Rules to keep

- No Web API playback fallback. Search is the Web API's only job.
- The SDK AAR is committed in `app/libs/` and is the one dependency outside the version catalog; keep it unchanged and document any version bump in `app/libs/README.md`.
- First connect needs the Spotify app in front. Say so in any UI that asks for it.
