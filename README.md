# TaskGuard

A native Android task list built as a QA portfolio for the Primetrace Technologies Software QA Intern role. A short workflow connects UI acceptance criteria to local database checks, deterministic HTTP tests and product analytics.

**Execution status** · 19 of 27 automated tests passed in standalone JVM runs. Eight await the Android toolchain. Debug build, lint, device acceptance and release sign-off are pending.

## Application

Create and edit tasks with a title, description and priority. Complete or reopen tasks, search their titles, filter by status and review global completion statistics. Deletion requires confirmation. Room stores local changes across launches. Import reads JSONPlaceholder and uses a unique remote ID to skip previously imported tasks. Long sample titles are trimmed to the local 100-character limit. Retry is available after import errors.

## Design

```mermaid
flowchart LR
    UI[Compose Material 3] --> VM[TaskModel / StateFlow]
    VM --> R[Repository]
    R --> DB[(Room)]
    R --> API[Retrofit / OkHttp / JSONPlaceholder]
    VM --> A[AnalyticsTracker]
    A --> SDK[Amplitude SDK or no-op]
```

Kotlin, coroutines, manual constructor injection, Gradle Kotlin DSL. Minimum API 26, compile and target API 34. Saved editor fields and a retained ViewModel support rotation.

## Windows 11 setup

1. Open this repository root in Android Studio Koala or a compatible later version. Set Gradle JDK to 17.
2. In SDK Manager install Android SDK Platform 34, Build Tools 34.0.0 and Platform Tools. Sync Gradle. The repository supplies the Gradle 8.7 wrapper.
3. Open Device Manager and start an API 26+ emulator, or attach a USB-debugging device. Run the app configuration.
4. From PowerShell at the repository root run:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
adb devices
.\gradlew.bat connectedDebugAndroidTest
```

Inspect app/build/reports and app/build/outputs/androidTest-results. A successful debug build writes app/build/outputs/apk/debug/app-debug.apk.

## Verification

| Suite | Technique | Tests | Cloud result |
|---|---|---:|---|
| RulesTest | JUnit 4 boundaries, search, status and totals | 13 | Passed |
| ApiTest | Retrofit and MockWebServer, including malformed data, HTTP failures and timeout | 6 | Passed |
| ModelTest | MockK and coroutine test dispatcher, duplicate taps, write failures, analytics payloads | 3 | Pending |
| RepositoryMockitoTest | Mockito-Kotlin stubs and DAO interaction checks | 2 | Pending |
| RoomTest | AndroidX Test and in-memory Room CRUD, status queries and uniqueness | 2 | Pending |
| DashboardTest | Compose semantics, editor validation and create-to-delete flow | 1 | Pending |

The cloud machine lacked the Android SDK and a connected device. Standalone JUnit used Kotlin 1.9.22, while the Android project specifies 1.9.24. The CI workflow runs JVM tests, lint and the debug build on GitHub and retains reports and APK. Its first run is pending.

## Postman

Import both JSON files from postman/, select **TaskGuard QA**, and run the collection with Collection Runner. The environment supplies base_url. Assertions cover schema, types, error bodies and write responses. JSONPlaceholder simulates POST, PUT, PATCH and DELETE. Subsequent GETs read the original fixtures. Live collection execution is pending. The cloud proxy returned HTTP 403 for the endpoint.

## Amplitude

The default build uses a no-op tracker. For live verification add `AMPLITUDE_API_KEY=your_test_project_key` to your user-level `%USERPROFILE%\.gradle\gradle.properties`, then sync, rebuild and reinstall. Use a QA project ingestion key. Application event properties exclude task titles, descriptions and search terms. Delivery and funnel conversion require an online device and a project-side check. [Event specification and verification procedure](qa/analytics-test-plan.md)

## QA evidence

- [Test plan](qa/test-plan.md) · [Scenario charters](qa/test-scenarios.md) · [31 manual cases](qa/test-cases.csv) · [Traceability matrix](qa/requirements-traceability-matrix.csv)
- [Execution summary](qa/test-summary.md) · [Regression report](qa/regression-report.md) · [Release checklist](qa/release-checklist.md)
- [Defect register and lifecycle](qa/bug-reports.md) · [Issue template](qa/bug-report-template.md) · [Database checks](qa/sql-validation.sql)

## Screenshots

Device captures are pending the first successful Android run. [Capture list](screenshots/README.md)

