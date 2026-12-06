# Build, CI, and release

## Local setup and verification

1. Open the repository in Android Studio and use JDK 17 for Gradle. The app targets Java 17 bytecode. Install Android SDK Platform 34, platform-tools, and the Build Tools version requested by AGP. The Gradle 8.13/AGP 8.13.2 verification used Build Tools 35.0.0.
2. Sync using the repository’s pinned [Gradle wrapper](../gradle/wrapper/gradle-wrapper.properties). See the [root build file](../build.gradle.kts) for AGP and Kotlin versions and the [app build file](../app/build.gradle.kts) for SDK levels and dependencies.
3. Start an Android 14/API 34 emulator for instrumentation. Verify the device with `adb devices -l` and disconnect other targets before running the device suite. API 37 has a documented Espresso initialization issue.

From the repository root on Windows:

```powershell
.\gradlew.bat assembleDebug assembleDebugAndroidTest testDebugUnitTest lintDebug
adb devices -l
.\gradlew.bat connectedDebugAndroidTest
```

| Output | Local path from repository root |
|---|---|
| Debug APK | `app/build/outputs/apk/debug/app-debug.apk` |
| Instrumentation APK | `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk` |
| JVM HTML results | `app/build/reports/tests/testDebugUnitTest/index.html` |
| Connected test report | `app/build/reports/androidTests/connected/debug/index.html` |
| Lint report | `app/build/reports/lint-results-debug.html` |

Record the commit or working-copy changes and the toolchain used with the results. Older reports describe the toolchain and APK used at the time, including whether analytics was keyed. See [regression history](../qa/regression-report.md).

## CI and publication

The [GitHub Actions workflow](../.github/workflows/android.yml) runs on push, pull request, or manual dispatch. It sets up Java 17, Android, and Gradle, then runs JVM tests, debug lint, and debug assembly. It uploads the resulting reports, test results and APK as workflow artifacts. Run device tests separately for the documented API 34 acceptance check.

Before publication, review the staged files, protect local configuration, and keep generated build folders out of Git. Keep the Amplitude key in user-level Gradle properties. To create a shareable debug APK with analytics disabled, override the property for that build:

```powershell
.\gradlew.bat assembleDebug '-PAMPLITUDE_API_KEY='
```

Only distribute the approved APK as a GitHub Release asset. A locally keyed build stays on the QA device. See the [screenshot index](../screenshots/README.md) for captured visual evidence.

## Release decision

Release approval is pending in the current record. The remaining gates include minimum API 26 compatibility, the open manual acceptance cases, a recorded Postman run, Amplitude project visibility and raw-payload checks, and review of the distribution APK. Use the [release checklist](../qa/release-checklist.md) to sign off against recorded evidence.
