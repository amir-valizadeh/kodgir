<div align="center">

**English** | [فارسی (Persian)](README.fa.md)

<br />

<img src="fastlane/metadata/android/en-US/images/icon.png" alt="Kodgir Icon" width="128" height="128" />

# Kodgir (کدگیر)

**Lightweight, 100% Offline Persian & English Android OTP Auto-Copier**

[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-0F766E.svg)](LICENSE)
[![GitHub Release](https://img.shields.io/github/v/release/amir-valizadeh/kodgir?label=Release&color=14B8A6)](https://github.com/amir-valizadeh/kodgir/releases/latest)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](https://github.com/amir-valizadeh/kodgir/releases/latest)
[![100% Offline](https://img.shields.io/badge/Privacy-100%25%20Offline-064E3B.svg)](#privacy--security)
[![VirusTotal](https://img.shields.io/badge/VirusTotal-0%2F67%20Clean-16A34A?logo=virustotal&logoColor=white)](https://www.virustotal.com/gui/file/f9109383ed5a9b3b981f7c051ec791e9fe47c02fd6351dd9a3b4a2d0fe024df7)
[![F-Droid RFP #5023](https://img.shields.io/badge/F--Droid-RFP%20%235023-1976D2?logo=f-droid&logoColor=white)](https://gitlab.com/fdroid/rfp/-/issues/5023)

[![Install with Obtainium](https://img.shields.io/badge/Install%20with-Obtainium-7C3AED?style=for-the-badge)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22io.github.amirvalizadeh.kodgir%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Famir-valizadeh%2Fkodgir%22%2C%22author%22%3A%22amir-valizadeh%22%2C%22name%22%3A%22Kodgir%22%7D)
[![Download APK](https://img.shields.io/badge/Download-Latest%20APK-0F766E?style=for-the-badge)](https://github.com/amir-valizadeh/kodgir/releases/latest)
[![Website](https://img.shields.io/badge/Website-kodgir-115E59?style=for-the-badge)](https://amir-valizadeh.github.io/kodgir/en/)

<br />

<img src="fastlane/metadata/android/en-US/images/featureGraphic.png" alt="Kodgir Feature Graphic" width="100%" />

</div>

---

## Overview

**Kodgir** is a fast, open-source (GPL-3.0), **100% offline** Android utility built with Kotlin and Jetpack Compose (Material 3). It listens to incoming notifications locally via `NotificationListenerService` and automatically extracts **Persian and English OTP / verification codes** and **Iranian banking dynamic passwords (رمز پویا)** straight to your clipboard — with zero internet access, zero telemetry, and no ads.

---

## Download & Install

- **Official Landing Page:** [amir-valizadeh.github.io/kodgir/en](https://amir-valizadeh.github.io/kodgir/en/)
- **Obtainium (Recommended for auto-updates from GitHub):**
  [1-Click Install in Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22io.github.amirvalizadeh.kodgir%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Famir-valizadeh%2Fkodgir%22%2C%22author%22%3A%22amir-valizadeh%22%2C%22name%22%3A%22Kodgir%22%7D)
- **GitHub Releases:** Download the signed APK directly from [Releases](https://github.com/amir-valizadeh/kodgir/releases/latest).
- **F-Droid:** Packaging Merge Request submitted at [fdroiddata !62631](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/62631) ([RFP #5023](https://gitlab.com/fdroid/rfp/-/issues/5023)).

---

## Screenshots

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" alt="Active Status & Auto-Copy Control" width="270" /><br />
      <sub><b>Active Status & Background Control</b></sub>
    </td>
    <td align="center">
      <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" alt="Live SMS Sandbox Tester" width="270" /><br />
      <sub><b>Live SMS Sandbox Tester</b></sub>
    </td>
  </tr>
</table>
</div>

---

## Features

- **Smart Persian & English OTP Parser (`OtpExtractor`):**
  - **Normalization:** Converts Persian (`۰–۹`) and Arabic-Indic (`٠–٩`) digits to standard ASCII `0–9`, normalizes Arabic letter variants (`ي`/`ك`), and strips ZWNJ/bidi control characters.
  - **Strict Noise Filtering:** Ignores timestamps (`HH:MM`, `HH:MM:SS`), Jalali & Gregorian dates (`1403/09/24`, `2026-12-14`), Iranian phone numbers (`09...`, `+98...`, `989...`), thousand-separated amounts, and currency terms (`ریال`, `تومان`, `مانده`, `مبلغ`, `amount`, `balance`).
  - **Keyword-Anchored Priority:** Extracts 4–8 digit codes anchored to Persian keywords (`رمز پویا`, `رمز دوم`, `کد تایید`, `کد ورود`, `کد فعالسازی`, `کد احراز`, `شناسه ورود`, `رمز`, `کد`) and English keywords (`OTP`, `PIN`, `code`, `verification`, `passcode`, `password`), with a safe fallback for short non-banking messages (< 120 chars).
- **Real-Time Background Listener (`NotificationListenerService`):**
  - Reads `android.title`, `android.text`, and `android.bigText`, plus the newest entry in stacked `MessagingStyle` (`EXTRA_MESSAGES`) and `InboxStyle` (`EXTRA_TEXT_LINES`) threads used by Samsung Messages and Google Messages.
  - Ignores duplicate notifications for the same OTP within a 10-second window.
  - Automatically requests service rebinding (`onListenerDisconnected` -> `requestRebind`).
- **Material 3 RTL Interface:**
  - Notification Access status banner with Android 13+ Restricted Settings guidance and App Info shortcut.
  - Master auto-copy toggle, optional 2-minute clipboard auto-clear toggle, last 15 extracted codes persisted locally via DataStore Preferences with one-tap copy, and a built-in Live Sandbox Tester.
- **F-Droid Ready:** 100% FOSS dependencies, `dependenciesInfo` disabled, `android:allowBackup="false"`, and full `en-US` & `fa-IR` Fastlane metadata.

---

## Privacy & Security

- **Zero `INTERNET` Permission:** Kodgir cannot make network requests; all parsing happens strictly on-device.
- **Zero `READ_SMS` Permission:** Only incoming notifications you explicitly allow via Android's Notification Access are inspected.
- **No Cloud Backups or Trackers:** `android:allowBackup="false"`, zero analytics, zero ads.

---

## Samsung One UI & Xiaomi HyperOS Setup

When installing an APK outside an app store on Android 13+ (especially **Samsung One UI** and **Xiaomi HyperOS / MIUI**):

1. **Google Play Protect / Auto Blocker during APK install:**
   - Because the app is signed with an independent developer key (`kodgir-release.jks`), Play Protect may show a prompt: tap **More details → Install anyway**.
   - On One UI 6.1+, if sideloading is blocked, temporarily disable **Settings → Security and privacy → Auto Blocker** during installation.
2. **Restricted Settings for Notification Access:**
   - If Kodgir is greyed out in Notification Access, tap it once to trigger the restriction dialog, then tap **App Info → ⋮ (top menu) → Allow restricted settings**, and enable Notification Access.
3. **Keep Running in Background:**
   - **Samsung One UI:** Set Battery to **Unrestricted** and exclude Kodgir from *Deep Sleeping Apps*.
   - **Xiaomi HyperOS / MIUI:** Set Battery saver to **No restrictions** and enable **Autostart** if needed.

---

## FAQ

<details>
<summary><strong>Does Kodgir access the internet or my SMS inbox?</strong></summary>

No. Kodgir declares zero `INTERNET` and zero `READ_SMS` permissions. It only processes incoming notifications locally on your device.
</details>

<details>
<summary><strong>Does it work with Iranian bank dynamic passwords (رمز پویا)?</strong></summary>

Yes. `OtpExtractor` filters out Rial/Toman amounts, dates, timestamps, and phone numbers, converts Persian/Arabic digits to English, and accurately extracts the code next to keywords like `رمز پویا`, `رمز دوم`, `کد تایید`, and `رمز`.
</details>

---

## Signing Verification

Verify the SHA-256 fingerprint of the official release certificate before installing:

- **Package ID:** `io.github.amirvalizadeh.kodgir`
- **Signer:** `CN=Amir Valizadeh, O=Kodgir, C=IR`
- **Signing Certificate SHA-256:** `8889e8730e8e8a18c23150b839a20a0f6159458c433a28c860c16478a02fc97e`
- **APK SHA-256 (`v1.0.1`):** `f9109383ed5a9b3b981f7c051ec791e9fe47c02fd6351dd9a3b4a2d0fe024df7`
- **VirusTotal Report (`v1.0.1`):** [View VirusTotal Scan](https://www.virustotal.com/gui/file/f9109383ed5a9b3b981f7c051ec791e9fe47c02fd6351dd9a3b4a2d0fe024df7)

---

## Building from Source

```bash
./gradlew testDebugUnitTest assembleRelease
```

To sign a release APK locally, create `keystore.properties` in the project root (gitignored):

```properties
storeFile=/path/to/kodgir-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=kodgir
keyPassword=YOUR_KEY_PASSWORD
```

## License

[GNU General Public License v3.0 (GPL-3.0)](LICENSE)
