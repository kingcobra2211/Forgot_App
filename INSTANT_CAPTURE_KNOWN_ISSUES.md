# Instant Capture & Smart Inbox — Known Issues & Deferred Items

1. **Share-to-Inbox (`ACTION_SEND`) not yet added:** Receiving shared text, images, or PDFs from other apps into Inbox via `AndroidManifest.xml` / `MainActivity.kt` was left out of this commit to keep the diff focused and minimal.
2. **Optional Speech-to-Text / On-device OCR:** Not implemented yet. Audio recordings and photos are saved directly without network-dependent transcription or OCR.
3. **Document/PDF picker in Instant Capture:** `InstantCaptureSection` currently uses `PickVisualMedia.ImageOnly` for the `Gallery` tile. PDF/document instant capture can be added with `ActivityResultContracts.OpenDocument`.
4. **Compiler deprecation warnings (pre-existing, non-blocking):**
   - `MemoryDetailScreen.kt`: `Icons.Filled.CallReceived`, `Icons.Filled.StickyNote2`, `Icons.Filled.Notes` → AutoMirrored variants.
   - `RememberScreen.kt`: `Icons.Filled.ArrowBack` → AutoMirrored variant.
5. **Pre-existing tracked binaries/keys:** `forgot-upload-key`, `Forgot-v1.1.apk`, and `app/release/app-release.apk` remain untouched in Git pending explicit user decision.
6. **Hardware/interactive QA pending:** Physical camera shutter capture, live microphone recording/playback, and gallery selection via the new Instant Capture strip should be manually exercised on `RMX3242` before Play Store release.
