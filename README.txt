# PRIME VOICE project scaffold

This ZIP contains the source files transcribed from the supplied master message, plus basic project resources and a GitHub Actions workflow.

Important limitations:
- This is a source scaffold, NOT a verified build. No Android SDK/Gradle build was run here.
- The ShizukuServiceBinder in this archive is explicitly only a placeholder; it does not bind a real Shizuku UserService or execute in shell UID.
- Direct microphone routing into another app is not implemented or guaranteed.
- `logo.png` is a valid 1x1 placeholder so Android resource processing has a real PNG. Replace it with your own logo at `app/src/main/res/drawable/logo.png`.
- Gradle wrapper JAR/scripts are not included. The workflow installs Gradle 8.9 and invokes `gradle assembleDebug` directly, so a wrapper is not required for that workflow.
- Review Android permissions, foreground-service requirements, and device compatibility before testing.

To build on GitHub: upload the extracted project to a repository and run the “Build PRIME VOICE APK” workflow.
