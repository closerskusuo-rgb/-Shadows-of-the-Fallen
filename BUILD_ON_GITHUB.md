# Build an APK with GitHub Actions

1. Open the repository's **Actions** tab.
2. Select **Android APK**.
3. If the workflow has not run automatically after the source push, choose **Run workflow** on the main branch.
4. Wait for the build job to finish successfully.
5. Open the completed run and download the `shadows-of-the-fallen-debug-apk` artifact.

The workflow uses JDK 17, Android SDK Platform 35, and Gradle 8.9. A successful artifact is a debug APK for testing, not a Play Store release build.
