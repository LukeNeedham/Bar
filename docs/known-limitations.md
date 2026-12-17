# Known limitations

## Accessibility switches off after an update, if the update was installed from a file. Install through AppHub (or any store) and it stays on.

**Cause (found, and confirmed on a Pixel 5, Android 14):** on Android 13 and newer an app installed from a file (an `ACTION_VIEW` intent: AppHub before
its PackageInstaller change, a browser, a file manager) is a "restricted" sideload. The system then keeps its accessibility service
off after every install until the user allows restricted settings in the app info (the ⋮ menu, then the PIN). An app installed through a
`PackageInstaller` **session** (AppHub now, F-Droid, Play, `adb install`) is not restricted, and its accessibility service **stays on across updates**.
The fix was in AppHub's installer (LukeNeedham/AppHub PR #92), not in Bar.

**⛔ What does NOT work, so do not try it again:** switching the services back on from the app after the update. Tried in Bar PR #18, with the
`WRITE_SECURE_SETTINGS` permission granted over adb, an update receiver, retries at 3 and 8 seconds and a restore at every app start: every write
succeeded and the system reverted it each time (the app was restricted, which is why). The same happened in Android-Dock. Do not add the permission, a
receiver, retries or a warning about it.

If accessibility is off after an update, the update was installed from a file. Install the update through AppHub instead (or allow restricted
settings once in the app info).

The restricted state is also why the accessibility switch is greyed out on a first install from a file, until "Allow restricted settings" is chosen on the app info page.
