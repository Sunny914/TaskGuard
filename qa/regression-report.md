# Regression report

The [execution summary](test-summary.md) is the current result. On API 34 the existing Compose UI test ran to completion using its isolated Room database. Both Room tests passed. The API 37 Espresso issue remains open for that device API.

## Regression history

| Run | JVM | Instrumentation | Build and lint |
|---|---|---|---|
| Initial Linux verification | 25 passed | Test APK built. No connected device. | Debug APK built. Zero lint errors, one kapt advisory. |
| Windows stabilization on API 37 | 27 passed | Two Room tests passed. Compose failed during Espresso initialization. | Both APKs built. Zero lint errors, eight warnings. |
| Windows final verification on API 34, Gradle 8.7 / AGP 8.5.2 | 27 passed | Three passed, zero failed or skipped. | Both APKs built. Zero lint errors, eight warnings. |
| Windows working-copy check, Gradle 8.13 / AGP 8.13.2 | 27 passed in a fresh run | Test APK built. API 34 results above are from the repository toolchain. | Both APKs built. Zero lint errors, 20 warnings. |

Historical standalone JVM output is retained in `junit-regression.txt`. API 34 results supersede the pending device status in earlier records.
