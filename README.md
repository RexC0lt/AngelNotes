# AngelNotes

AngelNotes is a local-first Android notekeeping app with a Neon Genesis Evangelion-inspired tactical control-room interface.

## Features

- Create, edit, and permanently delete notes stored on-device with Room
- Search note titles and content
- Pin important records to the top of the archive
- Assign Routine, Elevated, or Critical priority levels
- Write and preview native Markdown with headers, checklists, lists, quotes, fenced code blocks, bold, italic, strikethrough, and inline code
- Embed photos through the system image picker; images are copied into private app storage and referenced with Markdown
- Lock the archive with biometric authentication or the device credential after backgrounding
- Block screenshots and recents thumbnails with Android `FLAG_SECURE`
- Export and restore the complete note library and embedded images as one offline ZIP file
- Dense status panels, technical labels, warning indicators, and Japanese annotations
- Offline-only operation with no account or network dependency

## Privacy and backups

App lock and screenshot blocking are configured from the archive's settings icon. App lock requires a secure device credential or enrolled biometric. Screenshot blocking applies immediately while enabled.

ZIP backups contain `notes.json` and the `images/` directory. Import validation rejects unsafe paths, duplicate records, oversized files, and unsupported format versions. Notes are replaced in a Room transaction, and the previous images are restored if import fails.

**Import replaces the current note library. ZIP backups are not encrypted; protect exported files accordingly. Privacy settings are not included in backups.**

## Build

Requirements: JDK 17 and Android SDK 35. The app supports Android 8.0 (API 26) and newer.

```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions

The **Android APK** workflow runs unit tests, Lint, and the debug build. Dispatch it with a release tag to attach the debug-signed APK to a GitHub prerelease. Tag pushes also trigger the workflow.

Debug signatures are intended for testing and sideloading, not production distribution or Play Store uploads.

## Design

The native Compose interface adapts the control-room aesthetic of [EVA-UI](https://www.ff.bio/ui/evangelion); it does not embed or depend on the reference React components. Markdown rendering, image handling, authentication, and ZIP backups use native Android/Compose APIs without additional libraries.
