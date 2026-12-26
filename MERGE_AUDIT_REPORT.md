# FORGOT APP — MERGE AUDIT REPORT

**Date:** 2026-12-26  
**Primary Workspace (Source of Truth):** `C:\Projects\Forgot_App` (Git repo, `origin: https://github.com/kingcobra2211/Forgot_App.git`, branch `main`, commit `bc30aeb`)  
**Secondary Workspace (Reference Only):** `C:\Users\vamshi\OneDrive\Desktop\Projects\Forgot_App` (non-Git copy)

## 1. Git & Workspace Baseline
- Primary had **10 uncommitted modified files** (`+2,659 / -1,132` lines) — all backed up to the session scratch directory with SHA-256 hashes before editing.
- Secondary has **no `.git` directory** and was never modified.

## 2. Features Unique to Primary (Preserved)
- Full Git history & remote (`kingcobra2211/Forgot_App`).
- Dark Vault UI redesign (`MemoryDetailScreen.kt` Bento grid, `SettingsScreen.kt` Vault Telemetry & Cold Storage, `AppVersionScreen.kt`).
- Category renaming/consolidation & legacy alias normalization (`CategoryRegistry.kt`: `Notes`, `Credentials`, `Vehicle`, `Medicine`, `Money`, `Places`, `Documents`, `People`, `Wishlist`).
- `Credentials`/`People`/`Vehicle` computed delegates in `MemoryDetails.kt` & `MemoryRepository.restoreBackup()` alias mappings.
- `MemoryViewModel.updateMoneySettlement()` toggle.
- Telugu & English localization additions in `LanguageUtils.kt`.
- GitHub OTA updater modules (`DownloadManager.kt`, `APKShareManager.kt`, `NotificationHelper.kt`, `UpdatePreferences.kt`, `ReleaseNotesFormatter.kt`).

## 3. Features Unique to Secondary (Selectively Ported)
- **AdMob Next-Gen (`1.7.0`) + UMP (`4.0.0`):** `AdsConfig.kt`, `AdsManager.kt`, `BannerAd.kt`.
- **Room v3 & Safe Migrations:** `MIGRATION_2_3`, removal of `fallbackToDestructiveMigration()`, `exportSchema = true`.
- **Multi-dose Medicine Reminders:** Slots `1..3` (`morningTime`, `afternoonTime`, `nightTime`), unique `Uri` data (`forgot://reminder/{id}/{slot}`), `BootReceiver` recovery, legacy v1.1 alarm cancellation.
- **Backup/Restore Hardening:** `Dispatchers.IO`, `BackupAttachment` for all `attachmentPaths`, original file extension preservation, UUID filenames, orphan attachment cleanup, restore confirmation dialog.
- **Play Store & Manifest Hygiene:** `allowBackup="false"`, removal of `USE_EXACT_ALARM`, `android.useFullClasspathForDexingTransform=false`, debug override `1.3-debug` / `versionCode 4`.
- **UI & Privacy Polish:** `WindowInsetsControllerCompat` light/dark status & nav bar icons, Home title/tagline `maxLines=1, softWrap=false`, `MemoryCard` category/priority `maxLines=1, softWrap=false`, honest Privacy Policy dialog & `"Ad privacy choices"` entry.

## 4. Conflicts Resolved
- **Categories & `MemoryDetails.kt`:** Merged `morningTime`/`afternoonTime`/`nightTime` into `MedicineDetail` while keeping all primary `Credentials`/`People`/`Vehicle` delegates.
- **`MemoryRepository.kt`:** Added `allMemories` flow while keeping primary `updateMoneyDetail()` and category alias mappings in `restoreBackup()`.
- **`MemoryViewModel.kt`:** Kept `updateMoneySettlement()` while porting `Dispatchers.IO` backup/restore, `BackupAttachment`, orphan cleanup, and `scheduleMemory()`.
- **`SettingsScreen.kt`:** Preserved primary Vault Telemetry & Cold Storage Bento UI while replacing misleading encryption copy, adding `Ad privacy choices`, and adding restore confirmation dialog.
- **`gradle.properties`:** Kept primary `-Xmx2048m` (preventing OneDrive's `-Xmx512m` JVM crashes) while adopting `android.useFullClasspathForDexingTransform=false`.
- **`ReminderScheduler.kt`:** Adopted multi-dose slot scheduling while preserving primary `BigPictureStyle` photo notifications and `ic_app_logo` small icon.

## 5. Data Migration Risks
- **Low/Managed:** `MIGRATION_2_3` only executes additive `ALTER TABLE ... ADD COLUMN ... DEFAULT ...` statements — all existing v1/v2 memories, categories, attachments, and reminders are preserved.
