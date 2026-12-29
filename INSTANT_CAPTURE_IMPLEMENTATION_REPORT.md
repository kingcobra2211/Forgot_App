# Instant Capture & Smart Inbox — Implementation Report

**Project:** `C:\Projects\Forgot_App`  
**Package:** `com.forgot.app`  
**Version:** `1.3-debug` (`versionCode = 4`)  
**Date:** 2026-12-29

## Summary

Implemented the **Capture First, Organize Later** Instant Capture strip and Inbox classification without changing the Room v3 database schema or disturbing the existing 9 Quick Capture categories, reminders, priorities, themes, AdMob/UMP, or backup/restore logic.

## Files Changed / Added

| File | Change | Details |
|---|---|---|
| `app/src/main/java/com/example/ui/utils/CategoryRegistry.kt` | Modified | Added `"inbox"` / `"unsorted"` alias resolution in `getCategoryItem()` returning `CategoryItem("Inbox", Icons.Default.Inbox, Color(0xFF38BDF8), "Unsorted captures", "Organize later")`. Preserved the 9 main `categories` list unchanged. |
| `app/src/main/java/com/example/ui/viewmodel/MemoryViewModel.kt` | Modified | Added `inboxMemories: StateFlow<List<MemoryWithDetails>>`, `saveInstantCapture(...)`, `saveQuickText(...)` (rejects blank input, auto-generates title), `organizeInboxMemory(memory, newCategory)` (in-place category update without duplication), plus `defaultInstantTitle()` and `generateQuickTextTitle()` helpers. |
| `app/src/main/java/com/example/ui/home/InstantCaptureSection.kt` | Created | 4-action strip (`Photo`, `Voice`, `Gallery`, `Text`) with `TakePicture` + `FileProvider`, `MediaRecorder` (`MPEG_4` / `AAC`) recording dialog with live timer, `PickVisualMedia` gallery copy into `filesDir/attachments/`, Quick Text dialog, and clickable `"<N> in Inbox"` pill. |
| `app/src/main/java/com/example/ui/home/HomeScreen.kt` | Modified | Collected `inboxMemories` and rendered `InstantCaptureSection` directly below the Home analytics stats card. |
| `app/src/test/java/com/example/InstantCaptureTest.kt` | Created | Unit tests covering `CategoryRegistry` Inbox resolution (9 categories unchanged), `generateQuickTextTitle()`, and `defaultInstantTitle()`. |

## Safety & Architecture Notes

- **Zero Room schema changes:** Reuses existing `category = "Inbox"`, `photoPath`, `voicePath`, and `attachmentPaths` columns.
- **No duplicate records on organize:** `organizeInboxMemory()` updates the existing memory's category in place.
- **Runtime permissions:** Camera (`CAMERA`) and microphone (`RECORD_AUDIO`) are requested on demand when tapping Photo or Voice. Gallery uses Android's `PickVisualMedia` photo picker and copies media into app-private `filesDir/attachments/`.
