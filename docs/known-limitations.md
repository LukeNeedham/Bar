# Known limitations

## ⛔ Accessibility switches off on every update, and it CANNOT be switched back on from the app. Do not try again.

**Every time Bar is updated, Android turns its accessibility services off, and the user has to switch them back on by hand
(Settings > Accessibility > Bar). There is no way around this. It was tried here, with the adb permission, with a
receiver and with retries, and it does not work. Do not spend time on it again.**

What was tried (Bar PR #18, commits "Switch the accessibility services back on after an update, when allowed over adb" and "Log when the update broadcast arrives"):

- The permission `WRITE_SECURE_SETTINGS`, granted once over adb (`adb shell pm grant com.lukeneedham.bar android.permission.WRITE_SECURE_SETTINGS`), and
  confirmed granted (`dumpsys package ... granted=true`).
- A receiver for `MY_PACKAGE_REPLACED` that added both accessibility services to `enabled_accessibility_services`
  and set `accessibility_enabled` to 1, straight away and again 3 and 8 seconds later, and the same again in
  `Application.onCreate` at every app start.

What happened, on a Pixel 5 running Android 14:

- **Every write succeeded.** `Settings.Secure.putString` returned normally, with no `SecurityException`, and the app logged "switched back on".
- **The system took it off again each time.** The next retry, 3 seconds later and 8 seconds after that, found the services missing and had to
  switch them on again, and so did the next app start. The services never stayed on and never bound. Toggling them in the Settings app worked every time.
- The cause was not found. This is the same result as in Android-Dock (`docs/known-limitations.md` there, its PR #4): two apps, the same behaviour.

So, even with the adb permission, even with the receiver, even with retries: **it does not work.**

Do not add any of these again, in this app or in any other app of this family:

- the `WRITE_SECURE_SETTINGS` permission or an adb grant;
- a `MY_PACKAGE_REPLACED` (or boot) receiver that switches accessibility services on;
- retries, delays or rechecks of the enabled-services setting;
- a warning in the app about a missing permission to do the above.

What does work, and is all there is: tell the user to switch accessibility back on after an update
(the step in `readme.yml`). If the user reports that accessibility is off after an update, that is expected.

A separate annoyance: on Android 13 and newer, an app installed by an `ACTION_VIEW` intent (as AppHub does) is "restricted", and its
accessibility switch is greyed out until "Allow restricted settings" is chosen on the app info page. That one is real but is about the first
install, not about updates.
