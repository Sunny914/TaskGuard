# Defect register

**TG-B001 · Missing launcher icon declaration**  
Environment: TaskGuard 1.0 debug, SDK 34, Linux Gradle build. Device: static manifest check.  
Reproduction: run lintDebug on d64a4a7 and inspect MissingApplicationIcon. Expected: application declares launcher artwork. Actual: manifest omitted android:icon. Severity minor, priority P2. Root cause: initial manifest lacked an icon resource. Fix: added vector artwork and manifest reference. Retest: lintDebug passed without MissingApplicationIcon. Status: Closed for manifest verification. Visual acceptance awaits a device.

**Workflow**  
New → Assigned → In Progress → Fixed → Retest → Closed. A failed retest goes to Reopened, then Assigned with build and evidence. Link each issue to a regression check. Use [the template](bug-report-template.md) for Jira and GitHub Issues.
