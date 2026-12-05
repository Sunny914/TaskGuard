# TaskGuard

A native Android task list built as a QA portfolio for the Primetrace Technologies Software QA Intern role. A short workflow connects UI acceptance criteria to local database checks, deterministic HTTP tests and product analytics.

**Latest verification** · 30 automated tests passed on Windows (27 JVM and three instrumented on API 34). Debug APK built and launched. Lint reported zero errors and eight warnings on the repository toolchain. The separate Gradle 8.13 working-copy check reported zero errors and 20 warnings. Release sign-off is pending.

## Application

Create and edit tasks with a title, description and priority. Complete or reopen tasks, search their titles, filter by status and review global completion statistics. Deletion requires confirmation. Room stores local changes across launches. Import reads JSONPlaceholder and uses a unique remote ID to skip previously imported tasks. Long sample titles are trimmed to the local 100-character limit. Retry is available after import errors.

## Design

![TaskGuard architecture. Compose connects to the ViewModel, which uses the repository for Room storage and REST imports, and AnalyticsTracker for optional Amplitude events.](docs/architecture.png)

[Mermaid source](docs/architecture.mmd)

Kotlin, coroutines, manual constructor injection, Gradle Kotlin DSL. Minimum API 26, compile and target API 34. Saved editor fields and a retained ViewModel support rotation.

## Windows 11 setup

1. Open this repository root in Android Studio Koala or a compatible later version. Set Gradle JDK to 17.
2. In SDK Manager install Android SDK Platform 34, Build Tools 34.0.0 and Platform Tools. Sync Gradle. The repository supplies the Gradle 8.7 wrapper.
3. Open Device Manager and start an API 34 emulator using an Android 14 x86_64 system image. Run the app configuration. Verify with `adb devices -l` that only the intended device is connected before running instrumentation.
4. From PowerShell at the repository root run:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
adb devices
.\gradlew.bat connectedDebugAndroidTest
```

Inspect app/build/reports and app/build/outputs/androidTest-results. A successful debug build writes app/build/outputs/apk/debug/app-debug.apk.

## Verification

[Latest execution summary](qa/test-summary.md) · [Regression history](qa/regression-report.md#regression-history)

API 34 is the verified instrumentation target. API 37 has a known Espresso initialization failure tracked as TG-B002. CI runs JVM tests, lint and the debug build. Distribute the APK as a GitHub Release asset after sign-off.

## Postman

Import both JSON files from postman/, select **TaskGuard QA**, and run the collection with Collection Runner. The environment supplies base_url. Assertions cover schema, types, error bodies and write responses. JSONPlaceholder simulates POST, PUT, PATCH and DELETE. Subsequent GETs read the original fixtures. Live collection execution is pending. The cloud proxy returned HTTP 403 for the endpoint.

## Amplitude

The default build uses a no-op tracker. For live verification add `AMPLITUDE_API_KEY=your_test_project_key` to your user-level `%USERPROFILE%\.gradle\gradle.properties`, then sync, rebuild and reinstall. Use a QA project ingestion key. Application event properties exclude task titles, descriptions and search terms. Delivery and funnel conversion require an online device and a project-side check. [Event specification and verification procedure](qa/analytics-test-plan.md)

## QA evidence

- [Test plan](qa/test-plan.md) · [Scenario charters](qa/test-scenarios.md) · [31 manual cases](qa/test-cases.csv) · [Traceability matrix](qa/requirements-traceability-matrix.csv)
- [Execution summary](qa/test-summary.md) · [Regression report](qa/regression-report.md) · [Release checklist](qa/release-checklist.md)
- [Defect register and lifecycle](qa/bug-reports.md) · [Issue template](qa/bug-report-template.md) · [Database checks](qa/sql-validation.sql)

## Screenshots

[Capture instructions and evidence](screenshots/README.md)

