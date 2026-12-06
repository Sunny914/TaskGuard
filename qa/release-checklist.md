# Release checklist

- [x] Build debug APK, run JVM checks and review lint.
- [x] Run both Room checks and the Compose acceptance test on API 34.
- [x] Install and launch the debug APK on API 34.
- [ ] Verify minimum API 26 compatibility on a separate device.
- [ ] Review [manual acceptance evidence](test-cases.csv), including persistence, rotation, import retry and SQL integrity.
- [ ] Review the [defect register](bug-reports.md) and confirm API 34 as the instrumentation target.
- [ ] Run the Postman collection against JSONPlaceholder and retain the results.
- [ ] Verify events and the funnel in a dedicated Amplitude QA project.
- [x] Verify the Amplitude key is in user-level Gradle properties and absent from project Gradle properties.
- [x] Verify SDK upload acceptance on the keyed API 34 QA build.
- [ ] Prepare a distribution APK with QA analytics credentials excluded.
- [ ] Review captures and approve release.
- [ ] Attach the approved APK to a GitHub Release.

[Current build and test evidence](test-summary.md)

## Manual acceptance run

Use an API 34 test AVD and synthetic tasks. Use a fresh app profile for TG-001 and the first import. Keep the existing profile if it contains data you need.

1. **TG-001–TG-011 and TG-020.** Launch the fresh profile and verify zero tasks. Open Create task, submit empty and whitespace-only titles, then try a 1-, 100- and 101-character title and a 500- and 501-character description. Reopen the saved 100/500 case and compare the full text. Save a padded title and confirm trimming. Select High for a unique task and tap Save rapidly. Verify one row. The success-event portion of TG-020 needs the QA Amplitude project.
2. **TG-012–TG-019.** Create Milk and Walk. Edit Milk to Revised, complete it, verify the count increases, then reopen it and verify the count returns. Give the other task a different completion status, then check All, Pending and Completed. Test a mixed-case search and an unmatched search. Cancel deletion and confirm the row remains. Confirm deletion and check the resulting row count.
3. **TG-021, TG-022 and TG-030.** Force-stop TaskGuard and reopen it. Verify a saved High task keeps its title and priority. Enter an unsaved editor draft and rotate without closing the dialog. Verify the draft fields and priority, then repeat rotation with a query and status filter set. Record the orientation and whether the activity recreated.
4. **TG-023–TG-026.** Import on a fresh online profile and compare the inserted count to the resulting list. Edit one imported entry and reimport. Expect zero new rows and the local edit retained. On the emulator, turn off Wi-Fi and mobile data and try an import. Record the error and retry state, restore connectivity, then retry. Run [the SQL checks](sql-validation.sql) in Android Studio Database Inspector. Save counts and whether duplicate or invalid rows were returned.
5. **TG-027–TG-031.** Verify the blank-key build still saves tasks. At the largest font size confirm Save and Cancel are reachable. Run Postman with the checked-in environment and check live events with the [Amplitude plan](analytics-test-plan.md). Record device/build, case ID, expected versus actual, result and screenshot or report link.
