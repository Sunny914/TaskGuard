# Architecture and implementation

## Product scope and stack

TaskGuard is a single-activity Android app. Compose Material 3 renders a dashboard and dialogs for editing tasks and confirming deletion. Kotlin coroutines and StateFlow carry application state. Room persists tasks, Retrofit and OkHttp perform the sample request, Moshi decodes the response, and Amplitude records QA telemetry when a project key is configured.

```mermaid
flowchart LR
    UI["MainActivity and DashboardScreen"] -->|User actions| VM["TaskModel"]
    VM -->|StateFlow Dashboard| UI
    VM --> R["LocalRepository"]
    R --> DAO["TaskDao"]
    DAO --> DB[("Room tasks.db")]
    R --> API["Retrofit / OkHttp / Moshi"]
    API --> JP["JSONPlaceholder GET /todos"]
    VM --> T["AnalyticsTracker"]
    T --> A["Amplitude or no-op"]
```

The implementation uses manual constructor injection. `TaskGuardApp` supplies the repository and tracker. `MainActivity` creates the ViewModel and connects it to Compose. This keeps storage and telemetry replaceable in tests without a dependency injection framework. The [original diagram](architecture.mmd) and [repository map](project-layout.md) are also available.

## Data and state

| Component | Responsibility |
|---|---|
| [MainActivity.kt](../app/src/main/java/dev/taskguard/MainActivity.kt) | Renders the dashboard, search, filters, counts, editor, and deletion dialog. Keeps draft inputs with `rememberSaveable`. |
| [Model.kt](../app/src/main/java/dev/taskguard/Model.kt) | Maintains dashboard state, handles actions and validation, coordinates writes and import, and publishes intentional analytics events. |
| [Task.kt](../app/src/main/java/dev/taskguard/Task.kt) | Defines the Room entity, priority and status enums, validation rules, visible-list filtering, and completion counting. |
| [Data.kt](../app/src/main/java/dev/taskguard/Data.kt) | Defines the DAO, version-one database, repository interface, and local repository. |
| [Api.kt](../app/src/main/java/dev/taskguard/Api.kt) | Defines the remote schema and the read-only sample endpoint. |
| [Analytics.kt](../app/src/main/java/dev/taskguard/Analytics.kt) | Creates the application database and chooses an Amplitude or no-op tracker. |

A task has a generated local ID, title, description, priority, completion flag, and an optional remote ID. Local tasks omit the remote ID. Imported tasks retain it for deduplication. The DAO observes rows in descending local-ID order. The model retains a copy of the observed list and the UI derives visible rows by status and a trimmed, case-insensitive title search. Completion statistics use the full observed list.

## How the main workflows work

1. **Create and edit.** The editor submits a title, description, and priority. The model rejects blank titles and trims input before enforcing the 100-character title and 500-character description limits. The repository inserts a new local task or checks that the update affected exactly one row. The busy guard blocks overlapping mutations, and Room publishes the resulting list.
2. **Complete and reopen.** The checkbox writes an updated completion flag. The statistics and status filters reflect the resulting Room state. Analytics distinguishes completion from reopening.
3. **Delete.** The first tap opens a confirmation dialog. Cancel leaves the row intact. Confirmation deletes the task and checks that exactly one row was affected.
4. **Import samples.** Retrofit reads `GET /todos`. The repository checks positive remote IDs and nonblank titles, trims remote titles to 100 characters, and inserts through Room using conflict-ignore behavior. It counts only new rows. A repeat import preserves edits on rows whose remote IDs still exist. A deleted sample can be inserted again by a later import.
5. **Handle failures.** On observation failure, the model preserves the last loaded rows, sets a separate storage error, and lets the user restart observation. Import failures produce a category and retry state. Coroutine cancellation is rethrown. Analytics failures are caught separately from successful task writes.

The app stores tasks locally and uses the remote service as a source of example data. Task changes are local Room operations. The ViewModel survives ordinary activity recreation and the editor uses saved Compose state. Full restoration after process death and full rotation/restart acceptance remain separate checks. See [testing and QA](testing-and-qa.md).
