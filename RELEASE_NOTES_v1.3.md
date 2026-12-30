## Forgot App v1.3

**Package:** `com.forgot.app`  
**Version:** `1.3` (`versionCode: 5`)  
**Previous Release:** `v1.2` (`versionCode: 3`)  
**Upgrade:** In-place update compatible with `v1.2` (same package name and upload signing certificate).

### What's New
- **Instant Capture (Capture First, Organize Later):** New cyan-bordered strip on the Home Screen with four fast actions — **Photo**, **Voice**, **Gallery**, and **Quick Text** — saving directly to Inbox without mandatory forms.
- **Optional Titles for Instant Capture:** All four Instant Capture flows now include an optional **Title** field (auto-generates unique timestamped titles when left blank).
- **Vault Telemetry → Classification Browser:** Every classification (`Notes`, `Credentials`, `Vehicle`, `Medicine`, `Money`, `Places`, `Documents`, `People`, `Wishlist`) plus a separate **Instant Capture** entry is now clickable with dynamic counts and dedicated filtered listing screens.
- **16-Theme Gallery & Centralized Typography:** Multi-color theme registry with miniature UI previews and consistent spacing/typography across Home, Search, Reminders, and Settings.
- **Multi-Dose Medicine Reminders:** Persisted morning, afternoon, and night reminder slots with unique alarm identities and Room v3 migration (`MIGRATION_2_3`, `exportSchema = true`, destructive migration fallback removed).
- **Public Privacy Policy:** Published at https://kingcobra2211.github.io/Forgot_App/privacy-policy.html.

### Improvements & Fixes
- Hardened JSON Backup & Restore (`Dispatchers.IO`, attachment preservation, orphan cleanup, `allowBackup="false"`).
- Home Screen banner ad now uses Google Mobile Ads Next-Gen SDK (`1.7.0`) with UMP consent management (production IDs in release; test IDs in debug).
- Added diagnostic logging (`ForgotAds`) for banner load/failure verification.
- Fixed category alias filtering, reminder clear/snooze actions, optional form asterisks, and Medicine dose label wrapping.
- Added unit tests for Instant Capture, delegates, themes, reminders, category registry, and AdMob config.

### Build Notes
- Built with `compileSdk 36`, `targetSdk 36`, `minSdk 24`.
- Release APK asset: **`Forgot-v1.3.apk`**
