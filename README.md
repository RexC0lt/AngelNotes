# AngelNotes

AngelNotes is a local-first Android notekeeping app with a Neon Genesis Evangelion-inspired tactical control-room interface.

## Features

- Create, edit, and permanently delete notes stored on-device with Room
- Search note titles and content
- Pin important records to the top of the archive
- Assign Routine, Elevated, or Critical priority levels
- Dense status panels, technical labels, warning indicators, and Japanese annotations
- Offline-only operation with no account or network dependency

## Build

Requirements: JDK 17 and Android SDK 35. The app supports Android 8.0 (API 26) and newer.

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions

The **Android APK** workflow runs unit tests, Lint, and the debug build. Dispatch it with a release tag to attach the debug-signed APK to a GitHub prerelease. Tag pushes also trigger the workflow.

Debug signatures are intended for testing and sideloading, not production distribution or Play Store uploads.

## Design

The native Compose interface adapts the control-room aesthetic of [EVA-UI](https://www.ff.bio/ui/evangelion); it does not embed or depend on the reference React components.
