# Screen Inspector (step 1)

Checks whether Rapido's offer screen exposes its text and Accept button. It never taps anything.
This source has not yet been compiled as an Android app.

## Build
- Android Studio: open this folder, let it sync, then Build > Build APK.
- Or GitHub: push this folder (including .github) to a private repo, open Actions,
  and download the `inspector-apk` artifact.

## Install
`adb install app-debug.apk`
On Android 13+, if Accessibility is blocked: App info > menu > Allow restricted settings.

## Capture
1. Enable Screen Inspector in Accessibility settings.
2. Tap Start capture, then open Rapido Captain and wait for a real offer. Handle it yourself.
3. Return, tap Stop capture, then Save to file.
4. Turn the Accessibility service off when finished.

Capture stops at 100 snapshots. If it fills before an offer arrives, delete and start again.

Package assumed: `com.rapido.rider`. Check with `adb shell pm list packages | grep -i rapido`.
If it differs, change it in `inspector_service.xml` and `InspectorService.kt`.

## Privacy
Most words become `x` and long numbers become `#####`. Redaction is not guaranteed:
short numbers (house numbers, OTPs of 4 digits) and allowed words remain, and view IDs
are not redacted. Read the file before sharing it.
