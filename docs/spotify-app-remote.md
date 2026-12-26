# Playing music with the Spotify App Remote

Bar plays every song through **Spotify's Android App Remote SDK** and never through the Web API. The Web API is used for one thing only: **searching**
(`SpotifyWebApi.searchSongs`), because the SDK has no text search. This page is what was found out and what has to be set up. The handover plan for
the work is in [handover-spotify-sdk.md](handover-spotify-sdk.md).

## What it is

- A library (`spotify-app-remote-release-0.8.0.aar`, beta) inside Bar that binds to a service of the installed Spotify app. There is no web call and no
  device list: the Spotify app plays, Bar tells it what to play.
- It is **not on Maven Central**. The AAR is committed unchanged in `app/libs/` (from [spotify/android-sdk](https://github.com/spotify/android-sdk),
  `app-remote-lib`, tag `v0.8.0-appremote_v2.1.0-auth`), and `app/build.gradle.kts` depends on the file. This is the one dependency that is not in the
  version catalog, on purpose. Its needed `com.google.code.gson:gson:2.6.1` is in the catalog. Licence: Apache 2.0 (`app/libs/spotify-app-remote-LICENSE.txt`).
- Needs the Spotify app installed and logged in, and **Premium** to play a given track (`UserApi.capabilities.canPlayOnDemand`; the probe card shows it).

## Findings (tested on the owner's phone, with the debug build)

| Situation | Result |
| --- | --- |
| Package not registered on the dashboard | `UserNotAuthorizedException` at connect, and **no consent screen ever appears** |
| Package registered, never allowed, Spotify **closed** | connect fails with `SpotifyAppRemoteException: Result was not delivered on time` (the consent screen cannot show) |
| Package registered, never allowed, Spotify **in front** | the consent screen appears; after **Allow**, playing works |
| Allowed once, Spotify killed, Bar in front | **works**: the SDK starts Spotify and plays |
| Allowed once, Spotify **force stopped**, Bar sent to the background, **screen off** | **works**: it still plays (worst case tested) |

So: **the first time only, the user must allow Bar, and that only works with the Spotify app in front.** After that it works whatever the state of
Spotify, Bar or the screen. Playing through the SDK needs no foreground service of Bar (SDK 0.8.0 does not start one with Spotify 8.8.36 or newer).

Reports on the SDK's GitHub (#377, #361) say that Android 14 and newer can block the SDK from starting Spotify out of the background. It did not on
the phone above, even with the screen off, but it was tested on one phone and one Android version: watch for it.

## One-time setup

1. **Spotify dashboard** ([developer.spotify.com/dashboard](https://developer.spotify.com/dashboard)), the app of the client ID, **Settings**:
   - **Android packages**: add `com.lukeneedham.bar` with the SHA-1 fingerprint of the debug key,
     `02:DB:5E:05:75:1D:28:29:82:47:EB:44:8A:9B:47:AF:A8:81:CB:EC` (the committed `app/debug.keystore`). A release build needs its own fingerprint added.
     **Without this there is no consent screen at all.**
   - **Redirect URIs**: `bikemode://spotify` (shared with the Web API sign in).
   - **User management**: the Spotify account has to be listed while the app is in development mode.
   - The scope `app-remote-control` has to be among the app's scopes.
2. **Bar, Voice commands > Spotify**: paste the **client ID**, press **Connect Spotify** (the Web API sign in, for searching).
3. **Allow Bar in Spotify** (the same section): press **Allow in 10 seconds**, open the Spotify app and leave it in front, and tap **Allow** when Spotify
   asks. The result card says *Connected* when it worked. Needed once per install of Bar (and again if the access is removed in Spotify's settings).

## How it is built

- `SpotifyRemote` (commonMain port): `connect()` (is Bar allowed? asks, the first time) and `play(uri)`. Both return a `RemoteResult` and never throw; a failure
  carries the stage (`setup`, `connect`, `play`), the exception class and its message, and `isNotAllowed` is true for `UserNotAuthorizedException`.
- `AndroidSpotifyRemote` (androidMain): `SpotifyAppRemote.connect` with the client ID of `BikeSettings.spotifyClientId`, the redirect URI `bikemode://spotify` and
  `showAuthView(true)`; reads the capabilities, plays and **disconnects after every call** (a connection per command, about 0.5 to 2 s to connect).
- `AndroidMusicController.play(candidate)` calls `remote.play(candidate.uri)` for a track or an artist uri. There is **no Web API fallback**. A failure becomes
  `PlayResult.Failed(reason)`, which Bike Mode says as "could not play" and the Test voice commands page shows in full.
- **Test voice commands > Spotify App Remote probe**: Play now / Play in 10 seconds plays a fixed track and shows the exact result or error. It is the
  tool for any future question about this.

## Not verified yet

- The **release (minified) build**: R8 with the SDK may need keep rules (the AAR ships its own `proguard.txt`).
- Other phones, other Android versions, a Spotify free account, a second Spotify account, and what a revoked access looks like in Bike Mode.
- Playing while another app holds audio focus, and the audio route (earphones) when Spotify is started by the SDK.

## What the SDK can also do (not used yet)

`PlayerApi` (`subscribeToPlayerState`/`getPlayerState`: the current track, position and paused state at any time; `resume`, `pause`, `skipNext`, `skipPrevious`,
`seekTo`, `queue`, shuffle, repeat), `UserApi` (capabilities, add to or remove from the library), `ContentApi` (recommended items, children of an item, play an
item), `ImagesApi` (cover art), `ConnectApi` (volume). The media controls of Bike Mode now go through the media session; they could move to the SDK, and "what is playing" can be
answered from `PlayerState`. There is no text search.
