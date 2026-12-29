# FORGOT APP — COMPLETE FUNCTIONAL QA REPORT

**Date:** 2026-12-29 | **Device:** `RMX3242` (Android 13, `360×800 dp`) | **Build:** `1.3-debug` (`versionCode = 4`)  
**Build & Tests:** `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --console=plain` → **`BUILD SUCCESSFUL in 48s`** (6/6 unit test suites passed)  
**Install:** `adb install -r app-debug.apk` → **`Success`** (`PID 15783`, **0 `AndroidRuntime:E` crashes**)

## Summary of Fixes Verified Live
- **Form Validation & Asterisks:** 9 misleading `*` removed from optional fields; save validation aligned (`fix_vehicle_form.png`).
- **Medicine Form Dose Wrapping:** `Morning`, `Afternoon`, `Night` single-line, zero mid-word wrap (`fix_medicine_form.png`).
- **Medicine `MemoryCard` Doses Row:** `Doses: Morning Noon Night` single-line, zero `Nig / ht` wrap (`fix_medicine_card_doses.png`).
- **AdMob Adaptive Banner:** Live Google **Test Ad** verified rendering cleanly in compact Home-only slot (`fix_medicine_card_doses.png`).
- **Data Persistence:** All **6 saved memories** persisted cleanly across `am force-stop`, cold restart, and in-place `adb install -r` (`fix_medicine_card.png`).
- **Camera / Gallery / Voice:** Camera launch/cancel, Photo Picker launch/cancel, and Voice record/stop/saved UI all verified on device (`12_camera_launch.png` .. `15_voice_saved.png`).

## Remaining Manual / Not Tested Items
- Physical camera shutter photo save & gallery file selection persistence.
- Audible human-speech playback verification through device speaker.
- 2-min / 10-min live wall-clock notification shade delivery & reboot recovery.
- Interactive SAF JSON backup/restore round-trip with binary attachments.
- Full E2E save/edit/delete of `Places`, `People`, and `Wishlist` forms.
- Zero Git commits/pushes, zero uninstalls, zero user data wiped.
