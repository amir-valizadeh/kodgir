<div align="center">

<img src="fastlane/metadata/android/fa-IR/images/icon.png" alt="Kodgir Icon" width="128" height="128" />

# کدگیر (Kodgir)

**کپی خودکار رمز پویا و کد تایید پیامکی در اندروید | Offline Persian & English Android OTP Auto-Copier**

[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-0F766E.svg)](LICENSE)
[![GitHub Release](https://img.shields.io/github/v/release/amir-valizadeh/kodgir?label=Release&color=14B8A6)](https://github.com/amir-valizadeh/kodgir/releases/latest)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](https://github.com/amir-valizadeh/kodgir/releases/latest)
[![100% Offline](https://img.shields.io/badge/Privacy-100%25%20Offline-064E3B.svg)](#امنیت-و-حریم-خصوصی--privacy--security)
[![F-Droid RFP #5023](https://img.shields.io/badge/F--Droid-RFP%20%235023-1976D2?logo=f-droid&logoColor=white)](https://gitlab.com/fdroid/rfp/-/issues/5023)

[![Install with Obtainium](https://img.shields.io/badge/Install%20with-Obtainium-7C3AED?style=for-the-badge)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22io.github.amirvalizadeh.kodgir%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Famir-valizadeh%2Fkodgir%22%2C%22author%22%3A%22amir-valizadeh%22%2C%22name%22%3A%22Kodgir%22%7D)
[![Download APK](https://img.shields.io/badge/Download-APK%20v1.0.0-0F766E?style=for-the-badge)](https://github.com/amir-valizadeh/kodgir/releases/latest)

<br />

<img src="fastlane/metadata/android/en-US/images/featureGraphic.png" alt="Kodgir Feature Graphic" width="100%" />

</div>

---

## معرفی / Overview

**کدگیر (Kodgir)** یک اپلیکیشن سبک، متن‌باز (FOSS) و **۱۰۰٪ آفلاین** برای اندروید (ساخته‌شده با Kotlin و Jetpack Compose) است که به محض دریافت پیامک یا اعلان، **کپی خودکار رمز پویا**، **رمز دوم** بانکی و **کد تایید پیامکی** فارسی و انگلیسی را انجام می‌دهد و کد را در کلیپ‌بورد گوشی قرار می‌دهد.

**Kodgir** is a lightweight, 100% offline, open-source **Persian OTP auto copy** and English verification code extractor for Android. It reads incoming SMS and messenger notifications locally via Android's `NotificationListenerService` and copies the OTP straight to your clipboard — with zero internet access, no ads, and no telemetry.

---

## دانلود و نصب / Download & Install

- **Obtainium (نصب و آپدیت خودکار مستقیم از گیت‌هاب):**
  [نصب تک‌کلیکی با Obtainium / 1-Click Install in Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22io.github.amirvalizadeh.kodgir%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Famir-valizadeh%2Fkodgir%22%2C%22author%22%3A%22amir-valizadeh%22%2C%22name%22%3A%22Kodgir%22%7D)
- **GitHub Releases:** دریافت مستقیم فایل APK امضاشده از صفحه [Releases](https://github.com/amir-valizadeh/kodgir/releases/latest).
- **F-Droid:** درخواست ثبت در مخزن رسمی F-Droid در حال بررسی است ([RFP #5023](https://gitlab.com/fdroid/rfp/-/issues/5023)).

---

## تصاویر برنامه / Screenshots

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="fastlane/metadata/android/fa-IR/images/phoneScreenshots/1.png" alt="وضعیت فعال سرویس و تاریخچه کدها" width="270" /><br />
      <sub><b>وضعیت فعال و مدیریت پس‌زمینه</b></sub>
    </td>
    <td align="center">
      <img src="fastlane/metadata/android/fa-IR/images/phoneScreenshots/2.png" alt="آزمایشگر زنده پیامک (Sandbox)" width="270" /><br />
      <sub><b>آزمایشگر زنده پیامک (Sandbox)</b></sub>
    </td>
  </tr>
</table>
</div>

---

## ویژگی‌ها / Features

- **کپی خودکار رمز پویا و رمز دوم بانک‌های ایرانی:** سازگار با قالب پیامک‌های بانکی ایران از جمله **بانک سامان**، **بانک ملت**، ملی، پاسارگاد، صادرات، تجارت و پیامک‌های کد ورود سرویس‌های فارسی و انگلیسی.
- **پشتیبانی هوشمند فارسی و انگلیسی (`OtpExtractor`):**
  - تبدیل خودکار ارقام فارسی (`۰-۹`) و عربی (`٠-٩`) به ارقام انگلیسی (`0-9`).
  - تشخیص اولویت‌دار با کلیدواژه‌های فارسی (`رمز پویا`، `رمز دوم`، `کد تایید`، `کد ورود`، `رمز`، `کد`...) و انگلیسی (`OTP`, `PIN`, `code`, `verification`, `passcode`, `password`).
  - حذف خودکار ساعت، تاریخ شمسی و میلادی، شماره موبایل (`09...`، `+98...`، `989...`) و مبالغ بانکی (`ریال`، `تومان`، `مبلغ`، `مانده` و اعداد دارای جداکننده هزارگان) برای جلوگیری از کپی اشتباه.
- **شنود اعلان‌ها در پس‌زمینه (`NotificationListenerService`):**
  - استخراج از `title`، `text`، `bigText` و آخرین پیام در رشته‌های پیامکی انباشته (`MessagingStyle` / `InboxStyle`) در Samsung Messages و Google Messages.
  - جلوگیری از کپی تکراری یک کد یکسان در بازه ۱۰ ثانیه.
- **رابط کاربری Material 3 راست‌به‌چپ (RTL):** تاریخچه ۱۵ کد اخیر با کپی تک‌لمسی، سوییچ فعال/غیرفعال و آزمایشگر زنده پیامک (Sandbox Tester).
- **آماده برای F-Droid:** بدون کتابخانه اختصاصی (Zero proprietary blobs)، غیرفعال بودن `dependenciesInfo`، `allowBackup="false"` و متادیتای کامل Fastlane (`fa-IR` و `en-US`).

---

## امنیت و حریم خصوصی / Privacy & Security

- **کاملاً آفلاین (Zero `INTERNET` Permission):** مجوز اینترنت در `AndroidManifest.xml` وجود ندارد؛ هیچ داده‌ای نمی‌تواند از گوشی شما خارج شود.
- **بدون دسترسی `READ_SMS`:** کدگیر تنها از دسترسی استاندارد اعلان (`NotificationListenerService`) استفاده می‌کند و به آرشیو پیامک‌های قدیمی شما دسترسی ندارد.
- **بدون ردیاب و بکاپ ابری:** بدون آنالیتیکس، بدون تبلیغات و با `android:allowBackup="false"`.

---

## راهنمای سامسونگ و شیائومی / Samsung One UI & Xiaomi HyperOS Setup

در اندروید ۱۳ و بالاتر (به‌ویژه در **Samsung One UI** و **Xiaomi HyperOS / MIUI**)، هنگام نصب مستقیم APK دو نکته را رعایت کنید:

1. **خطای Restricted Settings هنگام فعال‌سازی دسترسی اعلان:**
   اگر گزینه دسترسی اعلان برای کدگیر خاکستری/غیرفعال بود، یک بار روی آن بزنید تا پیام محدودیت نمایش داده شود؛ سپس از دکمه **App Info → منوی سه‌نقطه (⋮) → Allow restricted settings** مجوز را باز کنید و دوباره دسترسی اعلان را فعال نمایید.
2. **جلوگیری از بسته شدن در پس‌زمینه:**
   - در **Samsung One UI:** برنامه را از لیست *Deep Sleeping Apps* خارج کرده و باتری را روی **Unrestricted** بگذارید.
   - در **Xiaomi HyperOS / MIUI:** در *Battery saver* گزینه **No restrictions** را انتخاب کرده و در صورت نیاز **Autostart** را فعال کنید.

---

## پرسش‌های متداول / FAQ

<details>
<summary><strong>آیا کدگیر به اینترنت یا پیامک‌های قبلی من دسترسی دارد؟ / Does Kodgir access the internet or my SMS inbox?</strong></summary>

خیر. کدگیر هیچ مجوز اینترنت (`INTERNET`) و هیچ مجوز خواندن پیامک (`READ_SMS`) ندارد. تنها اعلان‌های ورودی پس از فعال‌سازی شما به صورت محلی روی دستگاه پردازش می‌شوند.

No. Kodgir declares zero `INTERNET` and zero `READ_SMS` permissions. Only incoming notifications are processed strictly on-device.
</details>

<details>
<summary><strong>آیا رمز پویا و رمز دوم بانک‌هایی مثل بانک سامان و بانک ملت را درست تشخیص می‌دهد؟ / Does it handle Iranian bank dynamic passwords (رمز پویا)?</strong></summary>

بله. موتور تحلیل‌گر برنامه مبالغ ریال/تومان، تاریخ، ساعت و شماره موبایل را فیلتر می‌کند و عدد مرتبط با کلیدواژه‌هایی مثل «رمز پویا»، «رمز دوم» و «کد تایید» را با تبدیل ارقام فارسی به انگلیسی استخراج و کپی می‌کند.

Yes. `OtpExtractor` filters out Rial/Toman amounts, dates, timestamps, and phone numbers, then normalizes Persian/Arabic digits and extracts the code associated with keywords like `رمز پویا`, `رمز دوم`, `کد تایید`, or `OTP`.
</details>

<details>
<summary><strong>چرا در صفحه دانلود یا نصب F-Droid یا Obtainium را پیشنهاد می‌دهید؟ / Why Obtainium or F-Droid?</strong></summary>

با **Obtainium** می‌توانید نسخه‌های امضاشده را مستقیماً از GitHub Releases دریافت و آپدیت کنید، و با ثبت در **F-Droid** (RFP #5023) کد منبع به‌صورت مستقل توسط F-Droid بیلد و منتشر می‌شود.
</details>

---

## تایید اصالت فایل نصبی / Signing Verification

پیش از نصب فایل APK می‌توانید اثر انگشت SHA-256 گواهی امضای رسمی کدگیر را بررسی کنید:

- **Package ID:** `io.github.amirvalizadeh.kodgir`
- **Signer:** `CN=Amir Valizadeh, O=Kodgir, C=IR`
- **SHA-256:** `8889e8730e8e8a18c23150b839a20a0f6159458c433a28c860c16478a02fc97e`

---

## ساخت از سورس / Building from Source

```bash
./gradlew testDebugUnitTest assembleRelease
```

برای امضای نسخه Release با کلید اختصاصی خودتان، فایل `keystore.properties` را در ریشه پروژه بسازید (این فایل در `.gitignore` قرار دارد):

```properties
storeFile=/path/to/kodgir-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=kodgir
keyPassword=YOUR_KEY_PASSWORD
```

---

## مجوز / License

[GNU General Public License v3.0 (GPL-3.0)](LICENSE)
