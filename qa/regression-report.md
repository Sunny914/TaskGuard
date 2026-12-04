# Regression report

The final JVM regression covers 13 rule cases, 3 ViewModel cases, 2 repository interaction cases and 7 deterministic API cases. All 25 passed in the independent runner and the project's Gradle runner. Counts refer to distinct tests. See [execution summary](test-summary.md).

The release candidate builds after adding launcher artwork and backup rules. The MissingApplicationIcon and DataExtractionRules lint findings cleared. One kapt performance advisory remains. Run RoomTest and DashboardTest on a device, execute manual smoke cases TG-001, TG-002, TG-013, TG-019 and TG-021, then attach device and commit evidence before sign-off.
