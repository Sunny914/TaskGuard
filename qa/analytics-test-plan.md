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

1. Set the local build property following the README, rebuild, and launch on a networked device. Open the project's live event stream and filter by the current test session.
2. Open the editor, submit a blank title and then a valid high-priority task. Double-tap Save. Expect one validation event and one creation event. Confirm the status and priority values.
3. Complete the task. In Funnel Analysis add app_opened → create_task_clicked → task_created → task_completed in this order, within one day. Filter by this test installation and check one conversion after ingestion.
4. Edit, reopen and delete another task. Check each event against the table. Cancelled deletes and failed writes must produce zero success events.
5. Disconnect before import. Retry online, then repeat. Check the failure category, insertion count and subsequent zero count. Record timestamps, app commit, redacted event details and funnel evidence. Live verification is pending.
