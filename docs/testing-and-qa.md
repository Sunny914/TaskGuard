# Testing and quality assurance

## Verification strategy

The project checks validation rules, application state, storage, and the external API at separate layers. Fast JVM tests exercise boundaries and controlled failures. Instrumentation runs Room and the Compose workflow on a device. Manual checks cover acceptance details and environmental behavior that the automated suite does not establish. Use synthetic fixtures and record the build, device, date, and expected versus actual result.

| Layer | Tests and purpose |
|---|---|
| Rules | `RulesTest` checks blank/whitespace titles, length boundaries, title search, status filters, and completion counts. |
| ViewModel | `ModelTest` uses MockK and a test dispatcher to check duplicate-save protection, retained drafts on write failure, and selected event properties. |
| Recovery | `RecoveryTest` injects a failed database Flow and a throwing analytics tracker. It checks retained data, retry, and successful task creation despite tracker failure. |
| Repository | `RepositoryMockitoTest` checks inserted-row counting and verifies the DAO is untouched when the network call fails. |
| HTTP | `ApiTest` uses MockWebServer for request shape, parsing, empty or malformed data, HTTP failures, timeouts, and repeated imports. |
| Database | `RoomTest` uses in-memory Room on-device to verify inserts, reads, updates, deletes, status queries, and remote-ID uniqueness. |
| UI | `DashboardTest` uses an isolated in-memory database and tests validation, create, edit, search, completion, filters, cancel deletion, and confirmed deletion. |

See [JVM tests](../app/src/test/java/dev/taskguard), [device tests](../app/src/androidTest/java/dev/taskguard), and [execution summary](../qa/test-summary.md).

## What ran and what remains

- The documented API 34 regression reported **27 JVM and 3 instrumented passes**. The two Room tests also passed on API 37, where the Compose test failed during Espresso initialization. The same Compose coverage passed on API 34. TG-B002 remains open for API 37.
- Lint reported zero errors. The Windows Gradle 8.7 run reported eight warnings, and a separate run with Gradle 8.13 reported 20. Keep the toolchain alongside each result when comparing warning counts.
- The keyed Amplitude APK had a separate device QA run and 27 passing JVM checks. The prior three instrumented passes are evidence from the earlier run. The [regression history](../qa/regression-report.md) tracks the environments.
- The 31-case [manual matrix](../qa/test-cases.csv) holds per-case results. Rapid Save and offline import/retry have recorded evidence. A cold launch and a populated dashboard were observed. A first import on a clean profile, full persistence and rotation acceptance, and minimum API 26 acceptance are still separate release checks.

## Manual acceptance and database checks

Follow the [release checklist](../qa/release-checklist.md) in a dedicated test profile. Start with cold launch, create and edit, completion and reopen, search and filters, and delete with both cancel and confirm. Check 100/101-character titles and 500/501-character descriptions. Test saved task persistence across a force-stop, a draft across rotation, a repeated import, and a retry after restoring connectivity. Record the observed result for each scenario in the matrix.

Use Android Studio **App Inspection → Database Inspector** with the debug process and open `tasks.db`. Run the [SQL checks](../qa/sql-validation.sql) to compare saved rows against UI counts, check completion grouping, find duplicate remote IDs, and inspect invalid text lengths. Record counts and fixture assumptions. A passing in-memory Room test supports DAO behavior. A query against the running app’s database supplies separate device-state evidence.

## API testing and Postman

The [Postman collection](../postman/TaskGuard.postman_collection.json) and [QA environment](../postman/QA.postman_environment.json) contain seven requests and 20 scripted assertions for schema, status, payload, and a 404 case. Import both JSON files, select **TaskGuard QA**, and run the collection in Postman Desktop. Retain the request and assertion results. The collection was reviewed statically and live execution remains pending. JSONPlaceholder simulates writes and subsequent GETs return the original fixtures. The Android client itself only reads sample rows.

## Defects and evidence

Use the [traceability matrix](../qa/requirements-traceability-matrix.csv) to link a requirement to its manual case and automated evidence. Use the [defect template](../qa/bug-report-template.md) to capture reproduction steps, expected and actual behavior, severity, and evidence. After the fix, retest the original failure under comparable conditions and link the regression. The [defect register](../qa/bug-reports.md) distinguishes the API 37 infrastructure issue from the injected application failures covered by the tests.
