<p align="center">
  <img src="docs/images/ember-icon.svg" alt="Ember app icon" width="112" height="112" />
</p>

<h1 align="center">Ember</h1>

<p align="center">
  <strong>Personal Money, Simplified.</strong><br/>
  An offline-first, SQLCipher-encrypted personal finance app for Android built with Kotlin, Jetpack Compose, Room, and DataStore.
</p>

<p align="center">
  <a href="https://github.com/retrobyte01/ember/releases">
    <img src="https://img.shields.io/github/v/release/retrobyte01/ember?label=latest&color=D97757&labelColor=141413" alt="Latest release" />
  </a>
  <a href="https://retrobyte01.github.io/ember/">
    <img src="https://img.shields.io/badge/Website-retrobyte01.github.io%2Fember-FAF9F5?labelColor=141413" alt="Ember Website" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-24D4FF?labelColor=141413" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Vault-SQLCipher%20AES--256-C8FF00?labelColor=141413" alt="SQLCipher Encrypted" />
</p>

---

## Features

- **Dashboard** — Available balance with smooth startup count-up, separate potential balance when IOUs are active, quick-action shortcuts, overall monthly budget & daily allowance tracker, cashflow savings ratio bar, upcoming recurring alert, privacy balance mask toggle, and recent activity.
- **Transactions & Recurring** — Add, edit, repeat-today, and delete income/expenses with inline `+`/`−` math evaluation, categories, notes, search, filtering, date sorting, and a full weekly/monthly/yearly recurring schedule manager.
- **People / IOUs** — Track who owes you and who you owe with editing, search, sorting (`Due soon`, `Highest`, `Recent`), due dates, reasons, partial or full repayments (with optional cash balance sync), shareable plain-text summaries, and automatic status updates (`Pending`, `Partially Paid`, `Paid`, `Overdue`). IOUs stay separate from your available balance.
- **Offline QR Sync (ML Vision)** — Share an IOU QR or one-time Settlement QR with another Ember user. On-device ML Kit barcode scanning works offline via the camera (with flashlight toggle) or directly from gallery screenshots.
- **Analytics, Budgets & PDF Statements** — Monthly income/expenses/net summary, month-over-month change, daily average & largest expense cards, daily bar chart, 6-month cashflow trend chart, per-category monthly spending caps, category breakdown rings/bars, and offline A4 PDF statement export.
- **Multi-Currency Display** — Supports Indian Rupee (`₹`), US Dollar (`$`), Euro (`€`), and British Pound (`£`) with regional grouping (display formatting only).
- **Encrypted Storage & Backups** — Room database encrypted at rest using SQLCipher AES-256 with a Keystore-wrapped passphrase in `noBackupFilesDir`, plus full JSON backup/restore (with schema/limit validation) and formula-safe CSV export.
- **Security & Discretion** — Choose **Off**, **Same as lock screen**, or a **Separate Ember PIN** (4–6 digits, PBKDF2-HMAC-SHA256 with persistent lockout), optional `FLAG_SECURE` screenshot/Recents shield, balance masking across screens, and 6 selectable home-screen launcher icons & names (with **Ember** as the default).

## Themes

- **Ember Terminal** *(default)* — AMOLED dark palette with acid lime and cyan accents, thin hairline borders, and pixel-grid icons.
- **Ember CLI** — Warm charcoal palette with terracotta orange accents and a retro pixel CRT terminal mascot.
- **Material 3 Expressive** — Dynamic wallpaper colors on Android 12+ (with light/dark fallback), organic shapes, tonal containers, and grouped lists.

## Building Locally

Requires JDK 17+ (21 recommended) and Android SDK API 35.

```bash
./gradlew testDebugUnitTest
./gradlew assembleRelease
```

The generated APK is saved to `app/build/outputs/apk/release/app-release.apk`.

## Website & Download

Visit [retrobyte01.github.io/ember](https://retrobyte01.github.io/ember/) or download the latest APK directly from the [Releases](https://github.com/retrobyte01/ember/releases) page.
