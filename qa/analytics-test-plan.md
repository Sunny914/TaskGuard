# Event contract

All property names below refer to explicit application event properties. Test in a dedicated Amplitude project. Use synthetic text and search the payload for the title, description and search term. None should appear. The SDK associates the steps with an anonymous installation.

| Event | Trigger | Required properties |
|---|---|---|
| app_opened | Fresh activity launch | None |
| create_task_clicked | Open a new-task editor | None |
| task_created | Local insert succeeds | priority, status=success |
| task_updated | Edited task saved | priority, status=success |
| task_completed | Checkbox changes to complete and write succeeds | priority, status=success |
| task_reopened | Checkbox changes to pending and write succeeds | priority, status=success |
| task_deleted | Confirmed deletion succeeds | priority, status=success |
| validation_failed | Attempt to save an invalid field | reason (fixed validation message) |
| task_filter_changed | Select a different filter | filter (All/Pending/Completed) |
| tasks_imported | Import transaction succeeds | count (new rows only), status=success |
| api_error | Import fails | category (HTTP code, Timeout, Network error, Invalid response or Storage error) |

## QA procedure

1. Set `AMPLITUDE_API_KEY` in your user-level Gradle properties. Build a debug APK with no blank-key override, install it on API 34, and cold-launch. Keep the APK local because the client key is embedded in it.
2. Use synthetic tasks. Open the editor, submit a blank title, create Low, Medium, and High tasks, edit one with two rapid Save taps, complete two, reopen one, switch filters, import samples, and confirm deletion. Verify the event sequence and compare counts against the intended actions.
3. Inspect `adb logcat -s TaskGuardAnalytics:I`. Debug builds request a flush after each app event and log the event name, explicit properties and HTTP status if the SDK calls back. HTTP 200 is SDK-level acceptance. Verify dashboard visibility and inspect Raw event properties separately.
4. For an offline check, temporarily disable Wi-Fi and mobile data on the test emulator, import, then restore the original connection settings. Expect `api_error` with a fixed category and no `tasks_imported` success for the failed attempt. Retry and record the result.

Priority and status are strings. Priorities are `Low`, `Medium`, and `High`. `count` is an integer. `filter`, `reason`, and `category` are strings. Launch and editor-open events have no explicit app properties. The SDK still uses a pseudonymous installation identifier and standard app/device metadata.

## Project verification and charts

Select the QA project in Amplitude. In **User Look-Up**, use **Filter by events** with `task_created` or `validation_failed` and the QA run time to find the test installation. Open its **Activity** stream, enable **Live event updates**, and inspect **Raw** to compare event properties and types with the table. If targeting the installation in **Event Explorer**, use **Add new user → Device ID** and the ID from User Look-Up. Compare the key and data residency in your project's settings locally.

| Chart | Type and settings |
|---|---|
| Task Management Funnel | **Funnel Analysis**, `app_opened → create_task_clicked → task_created → task_completed`, **This order**, **1 day** |
| Task Activity | **Event Segmentation**, `task_created`, `task_updated`, `task_completed`, `task_deleted`, **Event Totals**, daily |
| Task Priority Distribution | **Event Segmentation**, `task_created`, **Event Totals**, event **Group by → priority** |
| Application Quality Monitoring | **Event Segmentation**, `validation_failed` and `api_error`, **Event Totals**, daily. Optionally group each event by `reason` or `category` respectively. |
| Task Completion Conversion | **Funnel Analysis**, `task_created → task_completed`, **This order**, **1 day**, unique-user conversion |

Start each chart from **Create → Chart** in the QA project. Use a date range including the QA run, then save using the chart name above. The completion funnel counts users who create at least one task and later complete a task within the window. It cannot match a completion to the same created task because events contain no shared task identifier. The dashboard's current completed/total count is a separate task-level snapshot.

[Event Explorer guide](https://amplitude.com/docs/analytics/charts/event-explorer) · [Event Segmentation guide](https://amplitude.com/docs/analytics/charts/event-segmentation/event-segmentation-build) · [Funnel guide](https://amplitude.com/docs/analytics/charts/funnel-analysis/funnel-analysis-build)

## API 34 run

Windows debug build, Gradle 8.13 / AGP 8.13.2, Amplitude Android SDK 1.16.8. Installed and cold-launched on API 34. BuildConfig matched the nonblank user-level Gradle value, and the project-level file had no key. The live SDK initialized with the US region. The APK build and 27 JVM tests passed. The earlier no-op QA build and its results remain separate.

| Event | Count from app interactions (final process) | App properties observed |
|---|---:|---|
| `app_opened` | 1 | None |
| `create_task_clicked` | 3 | None |
| `task_created` | 3 | `priority` Low, Medium and High, `status=success` |
| `task_updated` | 1 | `priority=High`, `status=success` |
| `task_completed` | 2 | `priority` High and Medium, `status=success` |
| `task_reopened` | 1 | `priority=High`, `status=success` |
| `task_deleted` | 1 | `priority=High`, `status=success` |
| `task_filter_changed` | 3 | `filter` Completed, Pending and All |
| `validation_failed` | 1 | `reason=Title required` |
| `tasks_imported` | 1 | Integer `count=0`, `status=success` on online retry against an already populated device |
| `api_error` | 1 | `category=Network error` on offline import |

The invalid submission did not queue a creation success. The rapid Save check produced one visible task and one queued creation success. No task title, description, search term or account identity was observed in the explicit application properties. Standard SDK metadata and the final raw dashboard payload are separate checks. The SDK's offline warning led to adding `ACCESS_NETWORK_STATE`. The app showed Retry import while offline and recovered when connectivity returned.

SDK callbacks returned HTTP 200 for `app_opened` at 17:24:18 and `api_error` at 17:25:00 on the emulator clock. The UI run was approximately 17:23–17:31. Queue evidence verifies application triggering and property values. Project visibility, raw payload inspection, and saved charts remain pending.
