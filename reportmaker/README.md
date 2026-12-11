# Report Maker — CSC303 Lab 10

Android application using WorkManager and Jetpack Compose to generate CSV reports asynchronously with UI status updates and accessibility checks.

## Project & Environment Details
- **Application ID / Package:** `com.example.reportmaker`
- **Compile SDK:** 37
- **Target SDK:** 37
- **Min SDK:** 24
- **Build System:** Gradle with AGP 9.4.1
- **Language / UI Toolkit:** Kotlin 2.2.10 & Jetpack Compose (BOM 2026.02.01)

## Resolved Key Dependencies
- `androidx.work:work-runtime-ktx:2.9.1`
- `androidx.work:work-testing:2.9.1`
- `androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7`
- `androidx.lifecycle:lifecycle-runtime-compose:2.8.7`
- `androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7`
- `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0`

## Architecture & Implementation Overview
- **`ReportWorker`**: Extends `CoroutineWorker`. Validates `COUNT` input (1..1000). Writes CSV file to app private storage (`filesDir/reports/report-<UUID>.csv`) via atomic temporary file renaming. Supports progress updates and bounded retries (max 2 attempts on `IOException`).
- **`ReportRepository`**: Enqueues unique work (`lab10-report`) with `ExistingWorkPolicy.KEEP` to prevent duplicate concurrent jobs. Exposes `getWorkInfosForUniqueWorkFlow`.
- **`ExportViewModel`**: Transforms `WorkInfo` list into `ExportJob` state objects for Compose UI, managing `stateIn` flow.
- **`ExportUi` (`ExportRoute`, `ExportScreen`, `ExportCard`)**: Modern Compose UI displaying job status, progress indicator (while `RUNNING`), file metadata (when `SUCCEEDED`), and polite accessibility live regions for screen readers.
- **`ReportWorkerTest`**: Instrumented tests validating CSV output format, input validation, bounded retry logic, and 1000/1001 record boundaries.
- **`ExportScreenTest`**: Instrumented UI tests verifying button enabled states, action callbacks, error descriptions, progress semantics, and succeeded state output.
