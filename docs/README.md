# TaskGuard engineering and QA guide

TaskGuard is a native Android task list and a QA portfolio project. It combines a local task workflow, an optional sample-data import, automated verification, manual acceptance evidence, and product analytics. Start here for the project history, then use the linked guides to trace an implementation decision, reproduce a check, or review a release gate.

| Guide | What it covers |
|---|---|
| [Architecture and implementation](architecture-and-implementation.md) | Screen and state flow, Room data model, validation, REST import, failure handling, and trade-offs |
| [Testing and quality assurance](testing-and-qa.md) | Test layers, coverage, emulator compatibility, boundary and failure cases, Postman, SQL checks, and defect handling |
| [Product analytics with Amplitude](product-analytics.md) | Event contract, privacy and key setup, SDK verification, QA results, and five dashboard charts |
| [Build, CI, and release](build-ci-and-release.md) | Windows setup, Gradle commands, artifact locations, CI, safe publication, and outstanding release gates |
| [Repository map](project-layout.md) | Where source, tests, QA records, Postman files, and CI live |

## App screenshot

<img src="../screenshots/api34-dashboard.png" alt="TaskGuard dashboard on API 34 with sample tasks, completion progress, search, and status filters" width="260">

TaskGuard running on an Android 14 emulator. See the [screenshot evidence](../screenshots/README.md) for capture context.

## Project stages

| Stage | Work and evidence |
|---|---|
| 1. Define the product | Build a single-screen Android task list with title, description, priority, completion, search, filters, and confirmed deletion. Use a sample import as a separate integration workflow. |
| 2. Set up the Android project | Use Kotlin, Compose Material 3, a pinned Gradle wrapper, and a single app module. Set compile and target SDK to 34 and minimum SDK to 26. |
| 3. Implement local task flows | Connect Compose to a ViewModel with StateFlow. Validate and trim inputs, serialize mutations with a busy guard, and observe Room rows to refresh the screen. |
| 4. Integrate sample data | Use Retrofit, OkHttp, and Moshi to read JSONPlaceholder todos. Persist them in Room with a unique remote ID and support error classification and retry. |
| 5. Plan and automate quality checks | Define manual cases, traceability, SQL queries, API fixtures, a defect register, and release gates. Cover rules, model behavior, repository calls, HTTP behavior, Room, and the dashboard. |
| 6. Stabilize failures and test isolation | Preserve rows during a database observation failure and allow retry. Isolate analytics exceptions. Give the dashboard test its own in-memory database and teardown. |
| 7. Verify on a device | Investigate the API 37 Espresso startup failure. Run the existing suite successfully on API 34. Capture a populated dashboard and retain the distinction between automated and manual checks. |
| 8. Verify analytics in the app | Use a user-level Amplitude key, exercise the UI on API 34, compare event properties, and inspect SDK acknowledgements. Record dashboard and raw-payload review as pending. |
| 9. Prepare release evidence | Keep test and defect records in Git, check local configuration before publication, and package an APK without the QA key for distribution after sign-off. |

The [QA execution summary](../qa/test-summary.md), [regression history](../qa/regression-report.md), and [analytics run record](../qa/analytics-test-plan.md#api-34-run) hold the observed results. The guides below describe how to reproduce the work. The [release checklist](../qa/release-checklist.md) holds the remaining gates.
