<h1 align="center">TaskGuard</h1>

<p align="center"><strong>A native Android task manager and software QA portfolio project</strong></p>
<p align="center"><code>Kotlin</code> · <code>Jetpack Compose</code> · <code>Room</code> · <code>Retrofit</code> · <code>Amplitude</code></p>

<p align="center">
  <img src="screenshots/api34-dashboard.png" alt="TaskGuard dashboard on API 34 with sample tasks, completion progress, search, and status filters" width="260">
  <br><sub>TaskGuard running on an Android 14 emulator</sub>
</p>

## What it does

- **Manage tasks** with priorities, title search, status filters, completion counts, and confirmation before deletion.
- **Save locally** with Room and keep the dashboard current through StateFlow. Input validation, duplicate-save protection, and database retry cover common failure paths.
- **Import sample tasks** from JSONPlaceholder with deduplication by remote ID and retry after a failed request.

## How it’s built

**Compose → ViewModel / StateFlow → Repository → Room and REST.** The repository keeps task changes local and uses Retrofit, OkHttp, and Moshi for sample imports. An optional Amplitude adapter records product events independently of task operations.

## Quality evidence

| Area | Recorded result |
|---|---|
| **Automated tests** | **30 passed** in the documented regression run. That includes 27 JVM, two Room, and one Compose test. The device suite passed on API 34. An Espresso startup issue remains open on API 37. |
| **Build and CI** | Debug and instrumentation APKs built. Gradle 8.13 lint reported **0 errors and 20 warnings**. GitHub Actions runs JVM tests, lint, and the debug build. |
| **Manual and database QA** | **31 documented scenarios** and SQL integrity checks. Rapid Save and offline import/retry have recorded passes. |
| **REST and Postman** | MockWebServer covers parsing, HTTP failures, timeouts, and import behavior. The Postman collection contains **7 requests and 20 scripted assertions**. A live collection run is pending. |
| **Amplitude** | **18 events queued across 11 types** on API 34. The SDK returned HTTP 200 for `app_opened` and `api_error`. Dashboard and raw payload verification remain pending. |

[Test results](qa/test-summary.md) · [Manual cases](qa/test-cases.csv) · [Traceability](qa/requirements-traceability-matrix.csv) · [Defects](qa/bug-reports.md) · [Postman collection](postman/TaskGuard.postman_collection.json) · [Analytics test plan](qa/analytics-test-plan.md)

## Run locally

Use Android Studio with **JDK 17**, **SDK Platform 34**, and Platform Tools. Use an **API 34 emulator** for the instrumented suite. TaskGuard’s minimum SDK is 26.

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
adb devices -l
.\gradlew.bat connectedDebugAndroidTest
```

**Debug APK** `app/build/outputs/apk/debug/app-debug.apk`

For Amplitude QA, set `AMPLITUDE_API_KEY` in user-level Gradle properties and keep the keyed APK local. A blank key disables telemetry.

**Release sign-off is pending.** See the [release checklist](qa/release-checklist.md) for the remaining acceptance checks.
