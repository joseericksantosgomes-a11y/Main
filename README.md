# Main

This repository keeps separate projects on their own branches.

## Adminstrator Garantor

The Android project is on the [`Adminstrator-Garantor` branch](https://github.com/joseericksantosgomes-a11y/Main/tree/Adminstrator-Garantor/AdminstratorGarantor).

**Download the APK:** [Adminstrator Garantor (debug build)](https://github.com/joseericksantosgomes-a11y/Main/releases/latest/download/Adminstrator-Garantor-debug.apk)

This app can request Android's official device-admin approval for itself. Its only declared device-admin policy is locking the screen, and the app provides a separate confirmation before locking. It cannot grant administrator privileges or permissions to other apps, create permission prompts for other apps, or bypass Android's security controls. The APK is a debug build for testing and is signed with a debug key.

To build from source, open `AdminstratorGarantor/` in Android Studio with Android SDK 35 and JDK 17, or run:

```sh
gradle -p AdminstratorGarantor :app:assembleDebug
```

The build workflow also publishes the APK as an artifact for each successful build on this branch.
