# Test plan

Verify that local task data survives changes and restarts, failures are recoverable, and measurement reflects committed operations. Cover API 26 and a current Android device, portrait and landscape, online and offline. Use Windows 11, Android Studio, JDK 17 and SDK 34 for acceptance.

Start device testing after a debug build installs on a clean test profile. Run JVM boundary, interaction and HTTP contract checks first. Exercise Room and Compose on-device, then execute the manual matrix and Postman collection. Use synthetic task text and a dedicated analytics project.

Exit after build, lint, automated suites and P1 manual checks pass, with no open critical defects. Record device/build, evidence and deviations before sign-off. External service availability, SDK delivery delay and device differences can affect results. Deliverables include the case matrix, issue records, regression evidence, analytics plan and release checklist.
