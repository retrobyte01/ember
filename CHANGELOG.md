# Changelog

All notable changes to Ember are documented in this file.

## v1.6.0 — 2026-12-26

### Fixed
- **QR Scanner Navigation Bar Overlap:** Replaced the separate `Dialog` window with an edge-to-edge in-window scanner overlay (`QrScannerOverlay`) with dark scrims, `BackHandler` support, display cutout padding, and guaranteed light system-bar icons over the camera viewport so 3-button and gesture navigation bars never cover `Flash` or `Scan Gallery`.
- **Insets & Scroll Safety Across Screens and Sheets:** Added horizontal navigation bar and display cutout insets to `EmberTopBar`, `EmberBottomBar`, and the `EmberNavHost` scaffold body; added scrollable safe-area containers with keyboard (`IME`) padding to `LockScreen`, `OnboardingScreen`, `QuickAddSheet`, `TransactionDetailSheet`, `CategoryBudgetsSheet`, `QrShareSheet`, and `QrConfirmSheet`.

### Changed & Added
- **Android 17 Support (API 37):** Updated `compileSdk` and `targetSdk` to `37` (`versionCode = 10`) alongside Gradle `9.3.1`, AGP `9.1.1`, Kotlin `2.2.10`, KSP `2.3.2`, and Room `2.8.5`.
- **100% Open-Source QR Scanning:** Replaced proprietary Google ML Kit barcode scanning with pure ZXing decoding (`QrDecoder`) for both CameraX frames and gallery screenshots.
- **Release Signing & Store Readiness:** Configured private release keystore signing for CI releases, added the `MIT` license, and added Fastlane metadata.

> **Upgrade note:** `v1.6.0` is signed with a dedicated release key instead of the old debug key. Export a JSON backup first and uninstall older `v1.5.0` or earlier debug-signed installs before installing `Ember-v1.6.0.apk`.

---

## v1.5.0 — 2026-12-25
- Rebranded the application, package (`app.ember`), and default icon/label to **Ember**.
- Added 6 home-screen icon & name options (`Ember`, `Vault Prism`, `Terminal Classic`, `Vault`, `Ledger`, `Calc`).
- Polished **Ember Terminal**, **Ember CLI**, and **Material 3 Expressive** themes.

## v1.0.1 — 2026-12-25
- Hardened SQLCipher AES-256 vault storage, PIN brute-force lockout, and privacy controls.
- Replaced any third-party brand references with original Ember CLI styling.

## v1.0.0 — 2026-12-25
- Added inline math evaluator, recurring schedules, category budgets, 6-month analytics, A4 PDF statements, CSV exports, and validated JSON backups.
