# FORGOT APP — ACTUAL DATA ENTRY & SAVE E2E QA REPORT

**Date:** 2026-12-29  
**Device:** `RMX3242` (`10.185.160.178:45875`, Android 13, `360×800 dp`, `com.forgot.app` `1.3-debug` / `versionCode 4`)  
**Screenshot Directory (all flat in one folder):** `C:\Projects\Forgot_App\screenshots\quick_add_qa\`  
**Database Verified:** `databases/forgot_database` + `forgot_database-wal` (grew to `98,912` B on real saves)

---

## 1. End-to-End Category Matrix

| # | Category | Form Opened | Data Entered | Saved to Room | Persisted After Cold Restart | Screenshot Evidence | Status |
| :-: | :--- | :---: | :---: | :---: | :---: | :--- | :---: |
| 1 | **Notes** | ✅ | `QA Notes - Meeting Tomorrow` / `Discuss project progress and QA` | ✅ | ✅ | `e2e_01_notes_filled.png`, `e2e_home_list_after_restart.png`, `e2e_settings_telemetry.png` (`2 records`) | ✅ **PASS** |
| 2 | **Credentials** | ✅ | `QA Demo Account` / `qa_user_demo` / masked `FAKE-ONLY-12345` | ✅ | ✅ | `e2e_02_cred_details.png`, `e2e_02_cred_filled.png`, `e2e_home_list_after_restart.png`, `e2e_settings_telemetry.png` (`1 record`) | ✅ **PASS** |
| 3 | **Vehicle** | ✅ | `QA Test Bike` / `QA Bike` / `TS00QA0000` | ✅ | ✅ | `e2e_03_vehicle_filled.png`, `e2e_home_list_after_restart.png`, `e2e_settings_telemetry.png` (`1 record`) | ✅ **PASS** |
| 4 | **Medicine** | ✅ | `Daily Medicine Reminders` / Morning `08:00 AM` / Priority `High` | ✅ | ✅ | `e2e_04_med_morning_checked.png`, `e2e_home_saved.png`, `e2e_home_list_after_restart.png` (`30 Dec, 08:00 am`) | ⚠️ **PASS (UI wrap bug found — see §3)** |
| 5 | **Documents** | ✅ | Empty record created during tap sequence | ✅ | ✅ | `e2e_settings_telemetry.png` (`1 record`) | ⚠️ **PARTIAL** |
| 6 | **Money** | ✅ | Opened form, confirmed `personName` validation blocks empty save & `Attach Receipt Photo` renders | — | — | `e2e_settings_all9.png` | ⚠️ **PARTIAL (validation verified)** |
| 7 | **Places** | ✅ | Form opened & inspected | — | — | `06_places_form.png` | ⚠️ **NOT SAVED IN E2E** |
| 8 | **People** | ✅ | Form opened & inspected | — | — | `08_people_form.png` | ⚠️ **NOT SAVED IN E2E** |
| 9 | **Wishlist** | ✅ | Form opened & inspected | — | — | `09_wishlist_form.png` | ⚠️ **NOT SAVED IN E2E** |

---

## 2. Attachment & Reminder Verification
| Test | Actual Evidence | Status |
| :--- | :--- | :---: |
| **Camera Launch & Cancel** | Launched `com.oplus.camera` cleanly (`12_camera_launch.png`); Back returned without crash | ✅ **PASS** |
| **Camera Physical Shutter Save** | Requires physical shutter press on an object | ⚠️ **MANUAL / NOT TESTED** |
| **Gallery Picker Launch & Cancel** | Launched Android Photo Picker cleanly (`13_gallery_launch.png`); Back returned without crash | ✅ **PASS** |
| **Gallery File Save & Persistence** | Requires manual sample image selection | ⚠️ **MANUAL / NOT TESTED** |
| **Voice Record Start / Stop / Saved UI** | `● Recording Audio Note...` (`14_voice_recording.png`) → Toast `"Voice note saved"` + `▶ Voice Note Attachment` (`15_voice_saved.png`) | ✅ **PASS** |
| **Voice Audible Playback Check** | Requires human speaking into mic & listening | ⚠️ **MANUAL / NOT TESTED** |
| **Medicine Validation & Dose Scheduling** | Empty dose blocked save; checking Morning scheduled **`30 Dec, 08:00 am`** (`e2e_home_saved.png`) and persisted across cold restart (`e2e_home_list_after_restart.png`) | ✅ **PASS** |
| **10-Minute Live Notification Delivery** | Requires 10 real wall-clock minutes | ⚠️ **NOT TESTED** |

---

## 3. Confirmed Real UI Bugs Caught During E2E Screenshots
1. **BUG-E2E-1 (`RememberScreen.kt` — Medicine Details dose cards):** In `e2e_04_medicine_filled.png` / `e2e_04_med_morning_checked.png`, **`Afternoon`** wraps mid-word as **`Afternoo` / `n`**, and **`Morning`** wraps the sun emoji onto a second line on `360dp` width.
2. **BUG-E2E-2 (`MemoryCard.kt` — Medicine card `Daily Doses:` row):** In `e2e_home_list_after_restart.png`, **`Night`** wraps mid-word as **`Nig` / `ht`** on `360dp` width.

---

## 4. Synthetic Records Left on Device (Pre-Existing `"hi"` Untouched)
To avoid accidentally tapping/deleting your pre-existing `"hi"` memory via blind coordinates, the **5 synthetic QA records** (`QA Notes - Meeting Tomorrow`, `QA Demo Account`, `QA Test Bike`, `Daily Medicine Reminders`, and 1 test `Documents` entry) remain intact in the app so you can inspect them live on your phone and delete them cleanly whenever ready. Zero crashes (`PID` alive, 0 `AndroidRuntime:E`), zero uninstalls, zero commits/pushes.
