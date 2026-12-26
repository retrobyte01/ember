<p align="center">
  <img src="docs/images/ember-icon.svg" alt="Ember app icon" width="112" height="112" />
</p>

<h1 align="center">Ember</h1>

<p align="center">
  <strong>Personal Money, Simplified.</strong><br/>
  An offline-first, SQLCipher-encrypted personal finance app for Android built with Kotlin, Jetpack Compose, Room, and DataStore.
</p>

<p align="center">
  <a href="https://github.com/retrobyte01/ember/releases/latest">
    <img src="https://img.shields.io/github/v/release/retrobyte01/ember?label=Download%20APK&color=D97757&labelColor=141413&style=for-the-badge" alt="Download Latest APK" />
  </a>
  <a href="https://retrobyte01.github.io/ember/">
    <img src="https://img.shields.io/badge/Website-Live%20Preview-C8FF00?labelColor=141413&style=for-the-badge" alt="Ember Website" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-24D4FF?labelColor=141413&style=for-the-badge" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Encryption-SQLCipher%20AES--256-34D399?labelColor=141413&style=for-the-badge" alt="SQLCipher AES-256" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-F59E0B?labelColor=141413&style=for-the-badge" alt="MIT License" />
  </a>
</p>

<p align="center">
  <a href="https://github.com/retrobyte01/ember/releases/latest"><strong>Download Latest APK</strong></a> ·
  <a href="https://retrobyte01.github.io/ember/"><strong>Interactive Website</strong></a> ·
  <a href="CHANGELOG.md"><strong>Changelog</strong></a> ·
  <a href="#features"><strong>Features</strong></a> ·
  <a href="#security-architecture"><strong>Security</strong></a>
</p>

---

## Screenshots

<p align="center">
  <img src="docs/images/screenshots/dashboard.jpg" width="230" alt="Ember Dashboard" />
  <img src="docs/images/screenshots/iou-detail.jpg" width="230" alt="IOU Partial Payments" />
  <img src="docs/images/screenshots/qr-share.jpg" width="230" alt="Offline IOU QR Sync" />
</p>

<p align="center">
  <img src="docs/images/screenshots/onboarding.jpg" width="230" alt="Welcome Onboarding" />
  <img src="docs/images/screenshots/new-iou.jpg" width="230" alt="New IOU Sheet" />
  <img src="docs/images/screenshots/analytics.jpg" width="230" alt="Monthly Analytics" />
</p>

---

<a id="features"></a>
## Key Features

### 1. Honest Available Balance vs. Potential Balance
Most finance apps blur what you actually hold with money you expect to collect. Ember keeps your **Available Balance** strictly anchored to your opening balance plus actual recorded income minus expenses. When active IOUs exist, a separate **Potential** pill previews your net position (`Available + Owed to you − You owe`) without ever distorting real cash. Your opening balance is modeled directly on first launch rather than creating a fake income entry.

### 2. Fast Transactions, Inline Math & Recurring Rules
- **One-Tap Quick Add:** Open `+ Income`, `− Expense`, `They owe me`, or `I owe them` straight from the floating action button or the Home quick-action strip.
- **Inline Expression Evaluator:** Type quick calculations like `350+120` or `1000-249.50`, or use `+50`/`+100`/`+500` chips right in the amount field — Ember shows the live `=` total and saves deterministic integer minor units (zero floating-point drift).
- **Recurring Schedule Manager:** Automate weekly, monthly, or yearly transactions (rent, salary, subscriptions, pocket money). Due cycles catch up atomically on app resume without duplicates, and upcoming items within 7 days appear on Home.
- **Timeline & Quick Repeat:** Group transactions by day (`TODAY`, `YESTERDAY`), search notes/amounts, filter by category/type, sort oldest/newest, or tap **Log Again Today** on any past entry to repeat it in one tap.

### 3. Complete Peer IOU Ledger & Partial Repayments
- **Clear Tracking:** Record **They owe you** or **I owe them** entries with person autocomplete, reason, date, optional due date, and notes.
- **Partial Payments with Full History:** Record multiple repayments over time (with `Half` / `Full` quick chips) without deleting the original record. Statuses update automatically to `Pending`, `Partially Paid`, `Paid`, or `Overdue`.
- **Optional Balance Sync:** Choose per repayment whether settling an IOU should also add an income/expense entry to your available cash balance.
- **Full Management:** Edit existing IOUs, search across people/reasons/notes, sort by **Due soon**, **Highest**, or **Recent**, and share clean text summaries via Android's share sheet.

### 4. Offline Peer-to-Peer QR Sync
Two Ember users can stay in sync with zero server or internet access:
- **Share IOU QR:** Display a QR code for an IOU; scanning it on the other phone flips the direction automatically (e.g., *They owe me* becomes *I owe them*), shows a confirmation sheet, and saves under a linked reference ID.
- **One-Time Settlement QR:** Generate a payment QR for a partial or full amount backed by a unique `nonce` so the same settlement code can never be deducted twice.
- **Camera + Flash + Gallery Picker:** Powered by pure open-source on-device ZXing QR decoding, supporting live camera scanning (with flashlight toggle) and direct scanning from saved gallery screenshots via Android Photo Picker.

### 5. Analytics, Category Budgets & Printable A4 PDFs
- **Monthly & 6-Month Overview:** Inspect Income vs. Expenses, Net Change, a month-over-month spend comparison badge, **Daily Avg Spend**, **Largest Expense**, a daily bar chart, a 6-month cashflow trend chart, and category ring + progress bars.
- **Overall & Per-Category Budgets:** Set an overall monthly budget (with remaining daily allowance shown on Home) as well as individual spending caps for categories like Food, Shopping, Transport, or Bills, with `80%` / `OVER` warnings.
- **Offline Exports:** Generate multi-page **A4 PDF monthly statements** (summary KPIs, category bars, active IOUs, itemized ledger), export **formula-safe CSV spreadsheets**, or export/restore validated **JSON backups** via Android's Storage Access Framework.

---

<a id="security-architecture"></a>
## Security & Privacy Architecture

- **SQLCipher AES-256 Encrypted Database:** Every transaction, IOU, payment, budget, and recurring rule is stored in an encrypted SQLite vault with a random 256-bit passphrase wrapped under an Android Keystore `AES/GCM` key inside `noBackupFilesDir`.
- **Flexible App Lock & Bruteforce Protection:** Choose **Off**, **Same as device lock screen** (biometrics/PIN/pattern), or a **Separate Ember PIN** (4–6 digits, PBKDF2-HMAC-SHA256 with salted verification and a persistent 30-second lockout after 5 wrong attempts). Exports, lock changes, and resets require re-authentication when lock is enabled.
- **Screen Privacy & Zero Tracking:** Toggle `FLAG_SECURE` to block screenshots and hide previews in Android Recents, mask balances across every screen (`••••`) with one tap, and choose from **6 home-screen app icons & names** (`Ember`, `Vault Prism`, `Terminal Classic`, `Vault`, `Ledger`, `Calc`).
- **Minimal Permissions:** `allowBackup="false"`, `usesCleartextTraffic="false"`, zero accounts, zero analytics SDKs, and no SMS, Contacts, or Location permissions. Camera permission is only requested on demand when opening the live QR scanner.

---

## Themes & Currencies

- **Ember Terminal** *(default)* — AMOLED obsidian surfaces, neon lime & cyan accents, hairline borders, and pixel utility icons.
- **Ember CLI** — Warm charcoal surfaces with terracotta orange accents and the retro pixel CRT mascot.
- **Material 3 Expressive** — Dynamic wallpaper color palettes on Android 12+ (with light/dark fallbacks), organic shapes, and grouped lists.
- **Display Currencies:** `INR (₹)` with Indian numbering grouping (`₹1,25,000`), `USD ($)`, `EUR (€)`, and `GBP (£)`.

---

## Installation & Building

1. Download the latest `Ember-*.apk` from [GitHub Releases](https://github.com/retrobyte01/ember/releases/latest) (Android 8.0–17 / API 26–37).
2. Open the APK on your Android device and allow installation from your browser/files app if prompted. *(Note: `v1.6.0+` uses a dedicated release signing key — if you installed an older debug-signed build, uninstall it first after exporting a JSON backup.)*

To build from source (requires JDK 17+ / 21 recommended and Android SDK API 37):

```bash
./gradlew testDebugUnitTest
./gradlew assembleRelease
```

The release APK is generated at `app/build/outputs/apk/release/app-release.apk`.
