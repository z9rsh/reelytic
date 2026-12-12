# Reelytics V2 (new branch: reelytics-v2)

This branch adds an Android Kotlin starter, Firebase/Firestore rules, a separate web dashboard at /v2/, and a GitHub Actions APK build workflow. Existing main-branch website files are untouched.

## Firebase setup
1. Create a Firebase project.
2. Register Android app package `com.z9rsh.reelytics`; download google-services.json.
3. Enable Authentication > Email/Password and create Firestore.
4. Publish `firebase/firestore.rules`.
5. Register a Firebase Web app; copy its config into `v2/firebase-config.js`.
6. Add GitHub repository secret `GOOGLE_SERVICES_JSON` containing the complete JSON file contents.
7. Add `z9rsh.github.io` to Firebase Authentication authorized domains.

## Build APK
Open Actions > Build Reelytics Android APK > Run workflow. Download artifact `reelytics-debug-apk`.

## Website
After merging this branch into main (or enabling Pages for this branch), visit `https://z9rsh.github.io/reelytic/v2/`.

## Limitations
The Android AccessibilityService records foreground session durations for Instagram and YouTube when the user explicitly enables it. It does not inspect screen text. Exact Reel/Short view counts are not reliably exposed by Android accessibility events; dashboard counts sessions and time, not individual videos. This is a starter implementation requiring device testing and Firebase setup before use.
