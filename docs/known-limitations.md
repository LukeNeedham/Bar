# Known limitations

## Accessibility switches off after an update, if the update was installed from a file. Install through AppHub (or any store) and it stays on.

On Android 13+ an app installed from a file is "restricted", and the system keeps its accessibility service off after every install. An app
installed through a `PackageInstaller` session (AppHub, an app store, `adb install`) is not, and accessibility stays on. Re-enabling it from the
app does not work, even with the adb permission and a receiver. If it is off after an update, install through AppHub instead. Full explanation,
what was tried and the checklist: [accessibility.md in ci-workflows](https://github.com/LukeNeedham/ci-workflows/blob/main/docs/accessibility.md).

The restricted state is also why the accessibility switch is greyed out on a first install from a file, until "Allow restricted settings" is chosen on the app info page.
