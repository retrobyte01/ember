<p align="center">
  <img src="docs/images/nivra-icon.svg" alt="Nivra app icon" width="112" height="112" />
</p>

<h1 align="center">Nivra</h1>

<p align="center">
  <strong>Personal Money, Simplified.</strong><br/>
  An offline-first personal finance app for Android built with Kotlin, Jetpack Compose, Room, and DataStore.
</p>

<p align="center">
  <a href="https://github.com/retrobyte01/nivra/releases">
    <img src="https://img.shields.io/github/v/release/retrobyte01/nivra?include_prereleases&label=latest&color=C8FF00&labelColor=070B0E" alt="Latest release" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-24D4FF?labelColor=070B0E" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Offline--First-Room%20DB-C8FF00?labelColor=070B0E" alt="Offline First" />
</p>

---

## Features

- **Dashboard** — Available balance with a smooth count-up animation, separate potential balance when IOUs are active, monthly income/expense summary, and recent activity.
- **Transactions** — Add, edit, and delete income and expenses with categories, notes, search, filtering, and date sorting.
- **People / IOUs** — Track who owes you and who you owe with due dates, reasons, partial or full repayments, payment history, and automatic status updates (`Pending`, `Partially Paid`, `Paid`, `Overdue`). IOUs stay separate from your available balance.
- **Offline QR Sync** — Share an IOU QR or a one-time Settlement QR with another Nivra user. Scanning flips the direction automatically, guards against duplicate payments, and asks for confirmation before saving.
- **Analytics** — Monthly income, expenses, net change, ring chart, and category breakdown bars.
- **Multi-Currency Display** — Supports Indian Rupee (`₹`), US Dollar (`$`), Euro (`€`), and British Pound (`£`) with regional grouping (display formatting only).
- **Backup & Restore** — Export and restore your local data as a JSON file via Android's Storage Access Framework. Backups never include your PIN hash.
- **App Lock** — Choose **Off**, **Same as lock screen** (device biometrics/PIN/pattern), or a **Separate Nivra PIN** (4–6 digits, stored as a salted PBKDF2-HMAC-SHA256 hash) with optional fingerprint/face unlock.
- **Private & Local** — No account, no cloud sync, and no SMS, contacts, or location permissions. Camera permission is only requested when scanning QR codes.

## Themes

- **Nivra Terminal** *(default)* — AMOLED dark palette with acid lime and cyan accents, thin hairline borders, and pixel-grid icons.
- **Material 3 Expressive** — Dynamic wallpaper colors on Android 12+ (with light/dark fallback), organic shapes, tonal containers, and grouped lists.
- **Liquid Glass** — Light/dark aware translucent glass with live backdrop blur (Haze), diagonal specular rims, aurora bokeh backdrop, and a sliding capsule tab bar.

## Building Locally

Requires JDK 17+ (21 recommended) and Android SDK API 35.

```bash
./gradlew testDebugUnitTest
./gradlew assembleRelease
```

The generated APK is saved to `app/build/outputs/apk/release/app-release.apk`.

## Download

Grab the latest prerelease APK from the [Releases](https://github.com/retrobyte01/nivra/releases) page.
