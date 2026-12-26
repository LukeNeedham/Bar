# Local libraries

`spotify-app-remote-release-0.8.0.aar` is Spotify's Android App Remote SDK, taken unchanged from the `app-remote-lib` folder of
[spotify/android-sdk](https://github.com/spotify/android-sdk) (tag `v0.8.0-appremote_v2.1.0-auth` and its branch `main`). It is not published to Maven Central,
so it is the one dependency that is not in the version catalog: `app/build.gradle.kts` depends on the file. Its licence is in `spotify-app-remote-LICENSE.txt`.
The SDK needs `com.google.code.gson:gson`, which is in the catalog.
