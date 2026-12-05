# Test execution summary

The passing verification used Gradle 8.7 and AGP 8.5.2 on Windows 11 with the API 34 `Medium_Phone_2` emulator (`emulator-5554`). ADB showed it was the only online device.

| Suite | Total | Passed | Failed | Skipped | Blocked |
|---|---:|---:|---:|---:|---:|
| JVM | 27 | 27 | 0 | 0 | 0 |
| Room on API 34 | 2 | 2 | 0 | 0 | 0 |
| Compose on API 34 | 1 | 1 | 0 | 0 | 0 |
| **Automated total** | **30** | **30** | **0** | **0** | **0** |

The debug and instrumentation APKs built successfully. The repository-toolchain lint run reported 0 errors and 8 warnings. A separate working-copy run with Gradle 8.13 and AGP 8.13.2 reran all 27 JVM tests successfully, built both APKs offline and reported 0 lint errors and 20 warnings. The newer lint report contains 17 dependency notices, one AGP version notice, one target SDK advisory and one kapt advisory. Its APK used a blank-key command-line override. Device results are from the repository toolchain. The debug APK installed and cold-launched on API 34. The isolated Compose test exercised validation, create, edit, search, complete, filter, cancel deletion and confirmed deletion. The [manual matrix](test-cases.csv) records 30 cases not run and one blocked case (live analytics). Cold launch and the populated dashboard were observed, but the clean-profile launch and full import acceptance conditions were not executed.

| Artifact | Path |
|---|---|
| Debug APK | `app/build/outputs/apk/debug/app-debug.apk` |
| JVM report | `app/build/reports/tests/testDebugUnitTest/index.html` |
| API 34 report | `app/build/reports/androidTests/connected/debug/index.html` |
| Lint report | `app/build/reports/lint-results-debug.html` |

Postman static review covered seven saved JSONPlaceholder requests with 20 scripted assertions. Live execution is pending. Write responses are simulated and subsequent GET requests still return the original fixtures. The verified debug build has a blank Amplitude key. Mocked payload and duplicate-save checks passed. The application supplies priority, status, counts, filter and predefined error or validation categories. It does not supply task titles, descriptions or search terms as event properties. A QA key was later configured in the local working copy of the tracked project Gradle properties. Move it to user-level Gradle properties before staging the project configuration. Live delivery and funnel results are pending. Release sign-off remains pending.

See [regression history](regression-report.md#regression-history) and the [release gates](release-checklist.md).
