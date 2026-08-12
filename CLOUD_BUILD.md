# Retro-Chris Game Library – Cloud Build

This project is prepared for a GitHub Actions cloud build, so the local PC does not need Android Studio.

## Build
1. Create a GitHub repository.
2. Upload the complete project contents.
3. Open the repository's **Actions** tab.
4. Select **Build Retro-Chris APK**.
5. Press **Run workflow**.
6. When it finishes, open the workflow run and download the artifact named:
   `RetroChrisGameLibrary-debug-apk`
7. Extract the artifact ZIP and install `app-debug.apk` on the Samsung.

## Why this works
GitHub's Ubuntu runner supplies the Linux build environment. The workflow installs:
- Java 17
- Android SDK platform 37
- Android Build Tools 36.0.0
- Gradle 9.5

These versions match the Android Gradle Plugin configuration in this prototype.
