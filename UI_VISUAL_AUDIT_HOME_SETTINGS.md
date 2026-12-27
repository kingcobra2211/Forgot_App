# FORGOT APP — HOME & SETTINGS UI VISUAL AUDIT REPORT

**Audit Date:** 2026-12-27  
**Mode:** Strictly Inspection-Only (no Kotlin, layout, theme, APK, or Git changes made)  
**Project:** `C:\Projects\Forgot_App`  
**Installed Build:** `com.forgot.app` — `1.3-debug` (`versionCode 4`)

## 1. Device & Display Information
| Property | Value |
| :--- | :--- |
| **Model** | `RMX3242` (`10.80.214.223:42235`, `product:RMX3242`, `device:RE513CL1`) |
| **Android Version** | `13` |
| **Physical Resolution** | `1080 × 2400` px |
| **Screen Density** | `480` dpi (`3.0x` scale → **`360 × 800` dp** logical viewport) |
| **Font Scale** | `1.0` |
| **Navigation Mode** | `0` (3-button navigation bar) |
| **Active Theme** | `Dark Vibe` (`dark`) |

## 2. Visual Evidence Saved
All original uncropped screenshots and UI hierarchy dumps are in `C:\Projects\Forgot_App\screenshots\ui_audit\`:
- `home_screen.png` — Home Screen (initial frame before ad rendered)
- `home_loaded.png` — Home Screen (with live Google AdMob **Test Ad** adaptive banner rendered)
- `home_scroll1.png` — Home Screen scrolled down (showing `All Caught Up!`, `Recent Memories`, `MemoryCard`)
- `home_window.xml` — Home Screen UIAutomator hierarchy dump
- `settings_screen.png` — Settings Screen (top section: `VAULT TELEMETRY`, `COLD STORAGE & RECOVERY`, `AESTHETICS & THEMES`)
- `settings_scroll1.png` — Settings Screen scrolled (`BACKUP & LOCAL SYNC`, `SYSTEM INTEGRITY & VERSION`)
- `settings_scroll2.png` — Settings Screen bottom scroll confirmation
- `settings_window.xml` — Settings Screen UIAutomator hierarchy dump

*(Bonus verification: Live Google **Test Ad** adaptive banner renders on **Home Screen only** and is absent on **Settings Screen**.)*

---

## 3. Defect Inventory (Screenshot-Verified)

### Defect 1 — `Export Backup` / `Restore Backup` Buttons Clip Text Vertically
- **Screen:** Settings
- **Screenshot:** `settings_scroll1.png`
- **Component:** `BACKUP & LOCAL SYNC` action buttons (`OutlinedButton` / `Button`)
- **Observed Issue:** Both `"Export Backup"` and `"Restore Backup"` wrap onto 2 lines inside `height(46.dp)`, and the entire second line (`"Backup"`) is **sliced in half / clipped vertically**.
- **Why Incorrect:** Default horizontal button padding (`24.dp` each side) leaves insufficient width on `360dp` screens for icon + 2-word label in a 2-column row; fixed `46.dp` height prevents the wrapped text from fitting.
- **Severity:** **Critical**
- **Recommended Correction:** Use `contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)`, `heightIn(min = 48.dp)` (instead of fixed `height`), and `maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis` (or concise labels `"Export"` / `"Restore"`).
- **Source File:** `app/src/main/java/com/example/ui/profile/SettingsScreen.kt` (`SettingsScreen`, lines ~600–635)

---

### Defect 2 — `VAULT TELEMETRY` Cards Have Uneven Heights & Misaligned Numbers
- **Screen:** Settings
- **Screenshot:** `settings_screen.png`
- **Bounds (`settings_window.xml`):**
  - `ACTIVE`: `[114,583][378,811]` → height **`228px` (`76dp`)**, value `1` at `y=703..775`
  - `COLD STORAGE`: `[408,583][672,883]` → height **`300px` (`100dp`)**, value `0` at `y=775..847`
  - `TRASH`: `[702,583][966,811]` → height **`228px` (`76dp`)**, value `0` at `y=703..775`
- **Observed Issue:** The middle card (`COLD STORAGE`) wraps to 2 lines, making it **`72px` (`24dp`) taller** than its two siblings and pushing its metric `0` downward by `72px` out of horizontal alignment.
- **Severity:** **High**
- **Recommended Correction:** Apply `IntrinsicSize.Max` on the parent `Row` with `fillMaxHeight()` on each card (and/or shorten `"COLD STORAGE"` to `"ARCHIVED"` with `maxLines = 1, softWrap = false`), and `Arrangement.SpaceBetween` inside each card so all three numbers share the exact same baseline.
- **Source File:** `app/src/main/java/com/example/ui/profile/SettingsScreen.kt` (`SettingsScreen`, Vault Telemetry section)

---

### Defect 3 — Bottom Navigation `"Reminde..."` Truncated & `Quick Add` Vertically Misaligned
- **Screen:** Home & Settings (shared bottom bar)
- **Screenshots:** `home_screen.png`, `home_loaded.png`, `settings_screen.png`, `settings_scroll1.png`
- **Bounds (`settings_window.xml`):**
  - `Home`, `Search`, `Reminders`, `Settings` icons: `y=2070..2142` (`72px`)
  - `Quick Add` circular button: `[476,2043][602,2148]` (`126px` wide, starts `27px` higher!)
- **Observed Issue:** `"Reminders"` truncates to **`"Reminde..."`** on `360dp` width. The oversized `Quick Add` circular `+` button sits higher than the other 4 icons and pushes its **`"Quick Add"`** label noticeably lower than the baseline of the other 4 labels.
- **Severity:** **High**
- **Recommended Correction:** Use a shorter label (`"Alerts"` or `"Remind"` / slightly smaller `10.sp` font with reduced horizontal padding) and normalize icon container height (`size(36.dp)` or center `Quick Add` without pushing its label off the shared baseline).
- **Source File:** `app/src/main/java/com/example/MainActivity.kt` (`MainAppCoordinator`, `NavigationBar` section)

---

### Defect 4 — Home Adaptive Banner (`113dp` Tall) Crowds Out Home Content
- **Screen:** Home
- **Screenshots:** `home_loaded.png`, `home_scroll1.png`
- **Bounds (`home_window.xml`):** Banner `[0,1689][1080,2028]` → **`339px` (`113dp`)** tall; Home scrollable viewport shrinks to `[0,318][1080,1689]` (`457dp`).
- **Observed Issue:** Using `AdSize.getLargeAnchoredAdaptiveBannerAdSize` consumes nearly **1/4 of the usable viewport**, cutting off the `Upcoming Reminders` card and pushing `Recent Memories` completely below the fold on initial load.
- **Severity:** **High**
- **Recommended Correction:** Switch to `AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, widthDp)` (typically `~50–60dp`) to reclaim `~55dp` of vertical space while staying fully AdMob-compliant.
- **Source File:** `app/src/main/java/com/example/ads/BannerAd.kt` (`BannerAd`)

---

### Defect 5 — Home `Search` Placeholder Wraps onto 2 Lines
- **Screen:** Home
- **Screenshots:** `home_screen.png`, `home_loaded.png`
- **Bounds (`home_window.xml`):** `[229,952][989,1075]` inside `[43,929][1037,1097]`
- **Observed Issue:** `"Search memories, documents,\nmoney..."` wraps onto 2 lines inside the pill search bar, creating an awkward tall line stack.
- **Severity:** **High**
- **Recommended Correction:** Shorten placeholder to `"Search memories, docs, notes..."` and set `maxLines = 1, overflow = TextOverflow.Ellipsis` with vertical centering.
- **Source File:** `app/src/main/java/com/example/ui/home/HomeScreen.kt` (`HomeScreen`)

---

### Defect 6 — Home `Quick Capture` Cards Are Too Wide & Clip Off-Screen
- **Screen:** Home
- **Screenshots:** `home_screen.png`, `home_loaded.png`
- **Bounds (`home_window.xml`):**
  - `Notes`: `[43,1268][583,1523]` (`540px` = `180dp` wide!)
  - `Credentials`: `[619,1268][1080,1523]` (clipped at right screen edge!)
- **Observed Issue:** Only ~1.8 cards fit horizontally on `360dp`, clipping `Credentials` at the edge and displaying a nested box-in-box background inside `Notes`.
- **Severity:** **Medium**
- **Recommended Correction:** Reduce card width (`~112dp–132dp`) so 2.5–3 cards are clearly visible (signaling horizontal scrollability), and remove the redundant inner rectangular surface background.
- **Source File:** `app/src/main/java/com/example/ui/home/HomeScreen.kt` (`HomeScreen`, Quick Capture `LazyRow`)

---

### Defect 7 — `LAYER: COLD STORAGE & RECOVERY` Left Edge Misaligned
- **Screen:** Settings
- **Screenshot:** `settings_screen.png`
- **Bounds (`settings_window.xml`):**
  - `"LAYER: COLD STORAGE & RECOVERY"`: `x=276` (shifted right because of inline green dot)
  - `"Archived Vault & Trash Bin"`: `x=240`
- **Observed Issue:** The label line starts **`36px` (`12dp`)** further right than the heading directly beneath it.
- **Severity:** **Medium**
- **Recommended Correction:** Either place the dot inside the icon badge or remove the inline dot so both text lines share exact left alignment (`x=240`).
- **Source File:** `app/src/main/java/com/example/ui/profile/SettingsScreen.kt` (`SettingsScreen`, Cold Storage card)

---

### Defect 8 — Inconsistent Horizontal Outer Margins (Home vs Settings)
- **Screen:** Home vs Settings
- **Bounds:**
  - Home cards: `x=43..1037` (`43px` ≈ `14.3dp` horizontal padding)
  - Settings cards: `x=60..1020` (`60px` = `20dp` horizontal padding)
- **Observed Issue:** Switching between Home and Settings shifts the entire left/right content margin by **`17px` (`5.7dp`)**.
- **Severity:** **Medium**
- **Recommended Correction:** Standardize both screens on `metrics.horizontalPadding` (or a consistent `16.dp` horizontal gutter).
- **Source File:** `app/src/main/java/com/example/ui/home/HomeScreen.kt` & `app/src/main/java/com/example/ui/profile/SettingsScreen.kt`

---

### Defect 9 — Empty `CLASSIFICATION DISTRIBUTION` Section + Blank Space
- **Screen:** Settings
- **Screenshot:** `settings_screen.png`
- **Bounds:** Header at `y=970..1042` inside card ending at `y=1096`
- **Observed Issue:** Shows the `"CLASSIFICATION DISTRIBUTION"` heading with no category rows or empty-state message underneath.
- **Severity:** **Medium**
- **Recommended Correction:** Either render the distribution rows for active categories (or show a compact `"1 category active"` / bar summary), or hide the header when empty.
- **Source File:** `app/src/main/java/com/example/ui/profile/SettingsScreen.kt` (`SettingsScreen`, Vault Telemetry card)

---

### Defect 10 — Home Stat Card Labels Are Crowded Horizontally
- **Screen:** Home
- **Screenshots:** `home_screen.png`, `home_loaded.png`
- **Bounds (`home_window.xml`):**
  - `Total Memories`: `[99,767][371,809]`
  - `Active Reminders`: `[388,767][696,809]` (**`17px` / `5.6dp`** gap)
  - `Pending Money`: `[712,767][981,809]` (**`16px` / `5.3dp`** gap)
- **Observed Issue:** The 3 labels sit nearly touching horizontally with minimal breathing room on `360dp` width.
- **Severity:** **Low**
- **Recommended Correction:** Slightly shorten labels (`"Memories"`, `"Reminders"`, `"Pending"`) or add `horizontalArrangement = Arrangement.spacedBy(8.dp)` and `fontSize = 11.sp`.
- **Source File:** `app/src/main/java/com/example/ui/home/HomeScreen.kt` (`HomeScreen`, Stats summary card)

---

### Defect 11 — Unnecessary Subtitle Ellipsis & Leftover `"cryptographic"` Copy
- **Screen:** Settings
- **Screenshot:** `settings_scroll1.png`
- **Observed Issue:**
  - `Release Notes`: `"View changelog and cryptographic buil..."` *(also still contains unsubstantiated `"cryptographic"` wording)*
  - `Privacy Policy`: `"On-device records and advertising dat..."`
  - `Share Forgot App`: `"Transmit APK installer directly to anot..."`
- **Severity:** **Low**
- **Recommended Correction:** Rewrite to concise single-line subtitles (e.g., `"View version changelog"`, `"Storage and ad data details"`, `"Share app APK"`).
- **Source File:** `app/src/main/java/com/example/ui/profile/SettingsScreen.kt` (`SettingsScreen`, System Integrity card)

---

### Subjective Design Note (Non-Defect)
- **Reminder date pill on `MemoryCard` (`home_scroll1.png`):** `"31 Aug, 04:24 pm"` renders with a bright white/cream fill inside a dark card. It is readable, though a subtle dark tinted pill would match the surrounding `NOTES` and `HIGH` badges more cohesively.
- **Theme mismatch reminder (from prior audit):** `SettingsScreen` uses hardcoded dark colors (`#111317` / `#1E2024`) while `HomeScreen` uses `MaterialTheme.colorScheme`. Unifying both onto `MaterialTheme.colorScheme` will keep Light/Custom themes consistent.

---

## 4. Recommended Fix Order (Awaiting Your Approval)
1. **Critical:** Fix `Export Backup` / `Restore Backup` clipped buttons (`SettingsScreen.kt`).
2. **High:** Equalize `VAULT TELEMETRY` card heights & baselines (`SettingsScreen.kt`).
3. **High:** Fix bottom nav `"Reminde..."` truncation and `Quick Add` vertical alignment (`MainActivity.kt`).
4. **High:** Switch Home banner to standard anchored adaptive height (`BannerAd.kt`).
5. **High:** Fix Home search placeholder 2-line wrap (`HomeScreen.kt`).
6. **Medium:** Tighten `Quick Capture` card widths, align `LAYER: COLD STORAGE & RECOVERY`, standardize horizontal margins (`16.dp`), populate/hide `CLASSIFICATION DISTRIBUTION`.
7. **Low:** Shorten Home stat labels & Settings list subtitles (removing `"cryptographic"` copy).

**No code was modified. Waiting for your approval before implementing any UI fixes.**
