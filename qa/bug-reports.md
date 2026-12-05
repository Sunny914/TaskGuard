# Defect register

**TG-B001 · Missing launcher icon declaration**  
Environment: TaskGuard 1.0 debug, SDK 34, Linux Gradle build. Device: static manifest check.  
Reproduction: run lintDebug on d64a4a7 and inspect MissingApplicationIcon. Expected: application declares launcher artwork. Actual: manifest omitted android:icon. Severity minor, priority P2. Root cause: initial manifest lacked an icon resource. Fix: added vector artwork and manifest reference. Retest: lintDebug passed without MissingApplicationIcon. Status: Closed for manifest verification. Launcher artwork visual acceptance is pending. Current lint still reports no missing-icon issue.

**Workflow**  
New → Assigned → In Progress → Fixed → Retest → Closed. A failed retest goes to Reopened, then Assigned with build and evidence. Link each issue to a regression check. Use [the template](bug-report-template.md) for Jira and GitHub Issues.


## TG-B002 — API 37 UI automation initialization failure
Type: reproduced infrastructure defect. Severity major, priority P1.
Steps: boot Medium_Phone_API_37.0; run connectedDebugAndroidTest.
Expected: Compose acceptance test executes. Actual: Espresso initialization throws NoSuchMethodException for InputManager.getInstance.
Root cause evidence: Espresso reflection-based input injection is incompatible with this device API. No application CRUD failure demonstrated.
Status: Open for API 37. The last API 37 run had one infrastructure failure and two passing Room tests. The API 34 retest passed all three instrumented tests. API 34 is the verified workaround.

## TG-B003 — Database observation failure has no recovery
Type: source-level risk covered with injected failure; severity major, priority P1.
Reproduction fixture: Flow emits rows then throws IllegalStateException.
Expected: retain rows, expose error, permit retry. Previous code: exception escaped collector.
Fix: guarded collector with cancellation propagation, separate storageError and retryStorage.
Status: Closed for the injected failure regression. RecoveryTest.observationFailurePreservesRowsAndRetryRecovers passed. Real disk failure not reproduced.

## TG-B004 — Analytics exception misreports successful save
Type: source-level risk covered with injected failure; severity major, priority P1.
Fixture: successful repository save with tracker throwing IllegalStateException.
Expected: save remains successful. Previous code: tracker exception reached operation error handler.
Fix: isolate analytics exceptions; preserve cancellation.
Status: Closed for the injected failure regression. RecoveryTest.analyticsFailureDoesNotFailCreation passed. No live SDK failure or ingestion test claimed.
