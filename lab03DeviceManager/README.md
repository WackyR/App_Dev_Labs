# DeviceManager - CSC303 Lab 03

## Overview
DeviceManager is an Android application built using Java and XML layouts. It demonstrates explicit intents for data transfer, receiving activity results using the AndroidX Activity Result API (`ActivityResultLauncher`), invoking implicit intents safely to launch external applications, and observing Activity Lifecycle callbacks via Logcat.

## Application Architecture

### 1. MainActivity (`MainActivity.java` / `activity_main.xml`)
- **Role:** Launcher activity (`exported="true"`). Displays current device summary (`deviceName` and `battery`).
- **Features:**
  - Launch `EditDeviceActivity` via explicit Intent using `ActivityResultLauncher`.
  - Handle returned updated values on `RESULT_OK`.
  - Launch external browser for documentation via implicit `ACTION_VIEW` intent with safety exception handling (`ActivityNotFoundException`).
  - Logcat lifecycle tag: `MainActivityLC`.

### 2. EditDeviceActivity (`EditDeviceActivity.java` / `activity_edit_device.xml`)
- **Role:** Internal editing activity (`exported="false"`).
- **Features:**
  - Receives `EXTRA_DEVICE_NAME` and `EXTRA_BATTERY` extras.
  - Form validation:
    - Non-empty device name.
    - Valid integer battery percentage between `0` and `100` inclusive.
  - Returns updated data via `RESULT_OK` with Intent extras on Save.
  - Cancels editing via `RESULT_CANCELED` without modifying state on Cancel/Back.
  - Logcat lifecycle tag: `EditDeviceActivityLC`.

---

## Deployment & Run Steps
1. Open the project in Android Studio.
2. Select target device / emulator.
3. Build and run using Gradle assembleDebug or Android Studio Run.

---

## Test Results (T1 - T8)

| ID | Input / Action | Expected Behaviour | Actual Behaviour | Pass/Fail |
|----|----------------|-------------------|------------------|-----------|
| T1 | Cold launch | Main screen displays "Device: Sensor-A" and "Battery: 15%"; no crash. | Main screen displays default values correctly. | PASS |
| T2 | Tap "Edit Device" | `EditDeviceActivity` opens with passed values pre-filled. | `etDeviceName` shows "Sensor-A" and `etBattery` shows "15". | PASS |
| T3 | Save "Tablet-C" & "45" | `MainActivity` updates to "Device: Tablet-C" and "Battery: 45%" via `RESULT_OK`. | `MainActivity` summary text updated to "Tablet-C" and "45%". | PASS |
| T4 | Edit, then tap Cancel or Back | `MainActivity` retains previous values without change. | Previous values retained intact. | PASS |
| T5 | Blank name / non-numeric battery | Relevant field error displayed (`setError`) and focus requested; edit screen stays open. | Validation error shown on input field; activity stays open. | PASS |
| T6 | Battery values: -1, 0, 100, 101 | Reject -1 and 101 with error; accept 0 and 100 boundaries. | Error shown for -1 and 101; 0 and 100 accepted. | PASS |
| T7 | Tap "Open Documentation" | `ACTION_VIEW` opens default browser or shows Toast if no handler app installed. | Browser launched to `https://developer.android.com` / handled safely. | PASS |
| T8 | Navigation, Home, Return & Rotation | Logcat tags (`MainActivityLC`, `EditDeviceActivityLC`) record lifecycle callbacks accurately. | Full lifecycle sequence logged correctly. | PASS |

---

## Diagnosed Issue & Resolution
- **Issue:** Attempting to parse non-numeric strings or empty strings for battery level caused a `NumberFormatException` crash.
- **Diagnosis:** `Integer.parseInt(batteryText)` throws an unchecked exception when user enters invalid string or leaves field blank.
- **Resolution:** Enclosed integer parsing in a `try-catch (NumberFormatException ex)` block, setting field error `batteryInput.setError(...)` and requesting focus instead of allowing app crash.

---

## Lifecycle Evidence Summary
- **Cold Launch MainActivity:** `onCreate` -> `onStart` -> `onResume`
- **Open EditDeviceActivity:** `MainActivity.onPause` -> `EditDeviceActivity.onCreate` -> `EditDeviceActivity.onStart` -> `EditDeviceActivity.onResume` -> `MainActivity.onStop`
- **Save / Back to MainActivity:** `EditDeviceActivity.onPause` -> `MainActivity.onRestart` -> `MainActivity.onStart` -> `MainActivity.onResume` -> `EditDeviceActivity.onStop` -> `EditDeviceActivity.onDestroy`
