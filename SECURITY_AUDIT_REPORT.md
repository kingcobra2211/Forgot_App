# FORGOT APP — SECURITY & PRIVACY AUDIT REPORT

**Date:** 2026-12-26  
**Workspace:** `C:\Projects\Forgot_App`

## 1. Remediated During This Merge
- **Disabled Android Auto Backup (`android:allowBackup="false"`):** Prevents unencrypted local SQLite database and credentials from being uploaded to Android cloud/device-transfer backups.
- **Removed `USE_EXACT_ALARM` permission:** Reduced Play Store policy exposure while preserving `SCHEDULE_EXACT_ALARM`.
- **Corrected misleading encryption claims:** Replaced unsubstantiated UI claims (`"HARDWARE-SEALED"`, `"ENCRYPTED AUDIO NOTE"`, `"Encrypted Memo"`, `"256-bit vault"`, `"Encrypted PDF"`, `"encrypted JSON"`, `"encryption standards"`) across `MemoryDetailScreen.kt`, `SettingsScreen.kt`, `CategoryRegistry.kt`, and `AppVersionScreen.kt`.
- **Updated Privacy Policy dialog:** Accurately discloses local unencrypted storage, disabled auto-backup, manual unencrypted SAF JSON export, GitHub release metadata check, and Google Mobile Ads + UMP consent data handling.
- **Added UMP `"Ad privacy choices"` entry** in `SettingsScreen.kt` (shown dynamically when `AdsManager.privacyOptionsRequired` is true).
- **Backup/Restore safety:** Added confirmation dialog before replacing existing DB contents, UUID filenames for restored attachments, canonical-path confinement on orphan attachment cleanup, and `Dispatchers.IO` threading.
- **No hardcoded production AdMob IDs:** Debug uses Google's official test App ID and banner unit ID; release reads `ADMOB_APP_ID` / `ADMOB_BANNER_AD_UNIT_ID` from Gradle/env properties.

## 2. CRITICAL — Still Requires User Decision (Not Automatically Modified)
1. **Committed signing key (`forgot-upload-key`):**
   - A keystore file named `forgot-upload-key` is tracked in Git (and was NOT deleted or rewritten per safety rules).
   - **Recommended remediation:** Rotate your upload key via Google Play App Signing (if used for Play), move the keystore outside the repo, add `*.jks`, `*.keystore`, and `forgot-upload-key` to `.gitignore`, and purge from Git history only when ready.
2. **Tracked APKs:** `Forgot-v1.1.apk` and `app/release/app-release.apk` (stale v1.1) are tracked in Git. Consider adding `*.apk` to `.gitignore` and removing them from tracking in a future cleanup commit.
3. **Database & Backup Encryption:** Data at rest (`forgot_database`, attachments, exported JSON) is **currently plaintext**. If encrypting user credentials is a product goal, implement SQLCipher / Android Keystore AES-GCM in a dedicated security milestone.
4. **Google Play `REQUEST_INSTALL_PACKAGES`:** Retained in `AndroidManifest.xml` for the primary repo's GitHub OTA updater. For Google Play submission, split into `direct` (OTA) vs `play` (no `REQUEST_INSTALL_PACKAGES`, Play Store link share) product flavors.

*(No credentials, passwords, tokens, or key contents were read or printed in this report.)*
