# Product analytics with Amplitude

## Questions the instrumentation supports

TaskGuard records product actions to show how users discover the editor, create tasks, and return to complete them. It also records validation failures and import errors so QA can locate friction. Events originate from the app’s actual workflows. Write-success events are emitted after successful repository operations.

| Event | App-defined properties |
|---|---|
| `app_opened`, `create_task_clicked` | None |
| `task_created`, `task_updated`, `task_completed`, `task_reopened`, `task_deleted` | String `priority` (Low, Medium, or High) and `status=success` |
| `task_filter_changed` | String `filter` (All, Pending, or Completed) when the selection changes |
| `validation_failed` | String `reason` from the app’s fixed validation messages |
| `tasks_imported` | Integer `count` of new rows and string `status=success` |
| `api_error` | String `category` for a failed import |

See the [event contract and trigger rules](../qa/analytics-test-plan.md) for the source of truth.

## Set up a private QA build

1. Put `AMPLITUDE_API_KEY` in user-level Gradle properties, typically `%USERPROFILE%\.gradle\gradle.properties` on Windows. Select a dedicated QA project in the SDK’s configured region. The recorded run used US.
2. Build and install a debug APK without a blank-key override. Gradle supplies the value to BuildConfig and the SDK initializes when the value is nonblank. A blank value or initialization failure uses the no-op tracker.
3. Run the workflows with synthetic data and inspect `adb logcat -s TaskGuardAnalytics:I`. Debug builds request a flush and report the event name, app-defined properties, and available SDK HTTP callback. Android network-state permission supports offline detection. Keep any keyed APK local because the key is embedded in it.
4. Open the Amplitude QA project. Find the test installation in **User Look-Up** using an event and the run time. Inspect **Activity → Raw** for received properties and types. Use **Event Explorer** to watch a repeat run. Record only redacted evidence.

Payload checks exclude task titles, descriptions, search terms and account identifiers from the app-defined properties. The SDK can supply pseudonymous installation and standard app/device metadata. The run’s Logcat data exposes only explicit app properties and numeric HTTP status. Raw ingestion and privacy checks have to be performed in the QA project.

## What was verified

The API 34 run matched BuildConfig to the key in user-level Gradle properties. The final process queued **18 app events across 11 names**. The run created three priorities, edited and deleted a task, completed two, reopened one, changed filters, rejected a blank title, and exercised import and offline retry. Rapid Save produced one visible task and one queued creation event. The offline import queued `api_error` and the retry imported zero new rows on the populated emulator.

Amplitude returned **HTTP 200 for `app_opened` and `api_error`**. The other 16 event instances had queue evidence without matching callbacks in the captured logs. The dashboard event stream, raw payload checks and saved charts remain pending. The [detailed run record](../qa/analytics-test-plan.md#api-34-run) lists counts and observed properties.

## Dashboard charts to build after verification

| Chart | Definition |
|---|---|
| Task Management Funnel | Ordered, one-day funnel from `app_opened` through `create_task_clicked`, `task_created` and `task_completed`. |
| Task Activity | Daily event totals for `task_created`, `task_updated`, `task_completed` and `task_deleted`. |
| Task Priority Distribution | Event totals for `task_created`, grouped by `priority`. |
| Application Quality Monitoring | Daily event totals for `validation_failed` and `api_error`, with optional `reason` and `category` breakdowns. |
| Task Completion Conversion | Ordered, one-day unique-user funnel from `task_created` to `task_completed`. |

The last chart measures people who create a task and later complete a task. No shared task identifier is sent, so it cannot match a completion to the same created task. The app dashboard’s completed/total statistic is a task-level snapshot of its local database. Follow the [chart configuration steps](../qa/analytics-test-plan.md#project-verification-and-charts) for the project-side setup.
