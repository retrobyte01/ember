<p align="center">
  <img src="docs/images/ember-icon.svg" alt="Ember app icon" width="112" height="112" />
</p>

<h1 align="center">Ember</h1>

<p align="center">
  <strong>Your friendly money notebook.</strong><br/>
  Track what you spend, what you earn, and who owes you money — right on your phone, with no internet needed.
</p>

<p align="center">
  <a href="https://github.com/retrobyte01/ember/releases/latest">
    <img src="https://img.shields.io/github/v/release/retrobyte01/ember?label=Download%20Free&color=D97757&labelColor=141413&style=for-the-badge" alt="Download Free App" />
  </a>
  <a href="https://retrobyte01.github.io/ember/">
    <img src="https://img.shields.io/badge/Website-Take%20a%20Peek-C8FF00?labelColor=141413&style=for-the-badge" alt="Ember Website" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-24D4FF?labelColor=141413&style=for-the-badge" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Works-100%25%20Offline-34D399?labelColor=141413&style=for-the-badge" alt="Works 100% Offline" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/Free-Open%20Source-F59E0B?labelColor=141413&style=for-the-badge" alt="MIT License" />
  </a>
</p>

<p align="center">
  <a href="https://github.com/retrobyte01/ember/releases/latest"><strong>Get the App</strong></a> ·
  <a href="https://retrobyte01.github.io/ember/"><strong>Website</strong></a> ·
  <a href="#what-ember-can-do"><strong>What It Does</strong></a> ·
  <a href="#your-stuff-stays-yours"><strong>Privacy</strong></a> ·
  <a href="#how-to-get-it"><strong>Install</strong></a>
</p>

---

## Take a Look

<p align="center">
  <img src="docs/images/screenshots/dashboard.jpg" width="230" alt="Ember Home Screen" />
  <img src="docs/images/screenshots/iou-detail.jpg" width="230" alt="Tracking Who Owes You" />
  <img src="docs/images/screenshots/qr-share.jpg" width="230" alt="Share With a Quick Scan" />
</p>

<p align="center">
  <img src="docs/images/screenshots/onboarding.jpg" width="230" alt="Welcome Screen" />
  <img src="docs/images/screenshots/new-iou.jpg" width="230" alt="Adding a Friendly IOU" />
</p>

---

<a id="what-ember-can-do"></a>
## What Ember Can Do

### Know how much money you *really* have
Ever let a friend borrow money and forget whether it's still in your wallet? Ember never gets tricked. It shows the money you can actually spend right now — and puts money friends owe you (or you owe them) in a separate little bubble so you always know the truth.

### Add spending in two seconds
- Tap **+ Income** when you get paid, or **− Expense** when you buy snacks.
- Type simple math right inside the box, like `350 + 120`, and Ember adds it up for you.
- Bought the same coffee again? Tap **Log Again Today** and you're done.
- Have bills, rent, or pocket money that happen every week or month? Tell Ember once, and it remembers for you.

### Keep track of "I owe you" with friends
- Write down who borrowed what, why, and when they'll pay you back.
- If they pay you back a little at a time, Ember keeps track of every piece until it's all paid off.
- Want to share the note with a friend? Just show a **QR code** on your screen. They scan it with their phone, and both phones match — no internet needed!
- Send a clean payment code when someone pays you back, and Ember makes sure it only gets counted once.
- You can even scan a screenshot from your photo gallery.

### See where your money goes
- Simple, colorful charts show how much came in, how much went out, and what you spend the most on.
- Set a monthly spending limit (and smaller limits for things like Food or Shopping). Ember gives you a gentle heads-up before you go over.
- Need a copy on paper? Make a neat **PDF report** in one tap, or save a spreadsheet or backup file anytime.

---

<a id="your-stuff-stays-yours"></a>
## Your Stuff Stays Yours

Think of Ember like a secret diary with a padlock on your desk:

- **No sign-up, no account, no internet.** Everything lives safely inside your phone and never leaves it.
- **No ads, no sneaking around.** Ember doesn't read your texts, your contacts, or where you go. It only asks for your camera when *you* want to scan a QR code.
- **Lock it up.** Put a secret PIN, your fingerprint, or your phone's lock screen in front of Ember so nobody else can peek.
- **Hide your numbers in public.** Tap one little eye icon to turn your balance into `••••` whenever someone sits next to you.
- **Block screenshots if you want.** Keep your money screens out of your phone's recent-apps preview.
- **Play dress-up with your app icon.** Pick from 6 different home-screen icons and names (`Ember`, `Vault Prism`, `Terminal Classic`, `Vault`, `Ledger`, or `Calc`) to keep things low-key.

---

## Pick Your Look & Money

Choose the style that feels most like you:
- **Ember Terminal** *(default)* — Sleek dark screen with bright green and blue pops.
- **Ember CLI** — Cozy dark look with warm orange accents and the cute Ember pixel robot.
- **Material 3 Expressive** — Soft, playful colors that match your phone's wallpaper.

Supports **₹ INR**, **$ USD**, **€ EUR**, and **£ GBP**.

---

<a id="how-to-get-it"></a>
## How to Get It

1. Tap **[Download Latest Version](https://github.com/retrobyte01/ember/releases/latest)** on your Android phone (works on Android 8 and newer).
2. Open the downloaded file and tap **Install**. *(If your phone asks if it's okay to install from your browser, say yes.)*
3. *(Upgrading from a very old test version? Save a backup inside Settings first, uninstall the old app, then install the new one.)*

---

<details>
<summary><strong>For developers (building the app yourself)</strong></summary>

<br/>

Requires JDK 17+ (21 recommended) and Android SDK API 37:

```bash
./gradlew testDebugUnitTest
./gradlew assembleRelease
```

The release APK is saved at `app/build/outputs/apk/release/app-release.apk`.

See [CHANGELOG.md](CHANGELOG.md) for what changed in each version. Ember is released under the [MIT License](LICENSE).

</details>
