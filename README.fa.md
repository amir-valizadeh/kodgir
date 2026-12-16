<div dir="rtl">

<div align="center">

**فارسی** | [English](README.md)

<br />

<img src="fastlane/metadata/android/fa-IR/images/icon.png" alt="آیکون کدگیر" width="128" height="128" />

# کدگیر (Kodgir)

**کپی خودکار رمز پویا و کد تایید پیامکی در اندروید — سبک، متن‌باز و ۱۰۰٪ آفلاین**

[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-0F766E.svg)](LICENSE)
[![GitHub Release](https://img.shields.io/github/v/release/amir-valizadeh/kodgir?label=Release&color=14B8A6)](https://github.com/amir-valizadeh/kodgir/releases/latest)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](https://github.com/amir-valizadeh/kodgir/releases/latest)
[![100% Offline](https://img.shields.io/badge/Privacy-100%25%20Offline-064E3B.svg)](#امنیت-و-حریم-خصوصی)
[![VirusTotal](https://img.shields.io/badge/VirusTotal-0%2F67%20Clean-16A34A?logo=virustotal&logoColor=white)](https://www.virustotal.com/gui/file/f9109383ed5a9b3b981f7c051ec791e9fe47c02fd6351dd9a3b4a2d0fe024df7)
[![F-Droid RFP #5023](https://img.shields.io/badge/F--Droid-RFP%20%235023-1976D2?logo=f-droid&logoColor=white)](https://gitlab.com/fdroid/rfp/-/issues/5023)

[![Install with Obtainium](https://img.shields.io/badge/Install%20with-Obtainium-7C3AED?style=for-the-badge)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22io.github.amirvalizadeh.kodgir%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Famir-valizadeh%2Fkodgir%22%2C%22author%22%3A%22amir-valizadeh%22%2C%22name%22%3A%22Kodgir%22%7D)
[![Download APK](https://img.shields.io/badge/Download-Latest%20APK-0F766E?style=for-the-badge)](https://github.com/amir-valizadeh/kodgir/releases/latest)
[![Website](https://img.shields.io/badge/Website-کدگیر-115E59?style=for-the-badge)](https://amir-valizadeh.github.io/kodgir/)

<br />

<img src="fastlane/metadata/android/fa-IR/images/featureGraphic.png" alt="بنر کدگیر" width="100%" />

</div>

---

## معرفی

**کدگیر (Kodgir)** یک اپلیکیشن سبک، رایگان، متن‌باز (GPL-3.0) و **کاملاً آفلاین** برای اندروید (ساخته‌شده با Kotlin و Jetpack Compose) است که به محض دریافت پیامک یا اعلان، **کد تایید (OTP)** و **رمز پویای بانکی** را به‌صورت هوشمند استخراج کرده و بلافاصله در کلیپ‌بورد گوشی کپی می‌کند — بدون نیاز به اینترنت، بدون تبلیغات و بدون ارسال هیچ اطلاعاتی به بیرون از گوشی.

---

## دانلود و نصب

- **وب‌سایت رسمی کدگیر:** [amir-valizadeh.github.io/kodgir](https://amir-valizadeh.github.io/kodgir/)
- **Obtainium (پیشنهادی برای دریافت خودکار آپدیت‌ها از گیت‌هاب):**
  [نصب تک‌کلیکی با Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22io.github.amirvalizadeh.kodgir%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Famir-valizadeh%2Fkodgir%22%2C%22author%22%3A%22amir-valizadeh%22%2C%22name%22%3A%22Kodgir%22%7D)
- **GitHub Releases:** دانلود مستقیم فایل APK امضاشده از صفحه [Releases](https://github.com/amir-valizadeh/kodgir/releases/latest).
- **F-Droid:** درخواست ادغام در مخزن رسمی F-Droid ثبت شده است ([MR !62631](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/62631) · [RFP #5023](https://gitlab.com/fdroid/rfp/-/issues/5023)).

---

## تصاویر برنامه

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="fastlane/metadata/android/fa-IR/images/phoneScreenshots/1.png" alt="وضعیت فعال سرویس و مدیریت پس‌زمینه" width="270" /><br />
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

## ویژگی‌ها

- **تشخیص دقیق رمز پویا و رمز دوم بانک‌های ایرانی:** سازگار با فرمت پیامک بانک‌هایی مانند **بانک سامان**، **بانک ملت**، ملی، پاسارگاد، صادرات، تجارت و پیامک‌های کد ورود سرویس‌های داخلی و خارجی.
- **موتور هوشمند تحلیل متن فارسی و انگلیسی (`OtpExtractor`):**
  - تبدیل خودکار ارقام فارسی (`۰-۹`) و عربی (`٠-٩`) به انگلیسی (`0-9`) و یکسان‌سازی حروف عربی/فارسی.
  - حذف خودکار ساعت (`21:42:35`)، تاریخ شمسی و میلادی (`1403/09/24`، `2026-12-14`)، شماره موبایل (`09...`، `+98...`، `989...`) و مبالغ ریال و تومان (`مبلغ 330,000 ریال`، `مانده`) برای جلوگیری از کپی عدد اشتباه.
  - استخراج اولویت‌دار بر پایه کلیدواژه‌های فارسی (`رمز پویا`، `رمز دوم`، `کد تایید`، `کد ورود`، `کد فعالسازی`، `کد احراز`، `شناسه ورود`، `رمز`، `کد`) و انگلیسی (`OTP`, `PIN`, `code`, `verification`, `passcode`, `password`).
- **پشتیبانی از اعلان‌های چندخطی و انباشته:**
  - خواندن `title`، `text`، `bigText` و جدیدترین پیام در رشته‌های پیامکی انباشته (`MessagingStyle` و `InboxStyle` در Samsung Messages و Google Messages).
  - جلوگیری از کپی تکراری یک کد یکسان در بازه ۱۰ ثانیه و درخواست اتصال مجدد خودکار (`requestRebind`) در صورت قطع توسط سیستم‌عامل.
- **رابط کاربری Material 3 راست‌به‌چپ (RTL):**
  - نگهداری ۱۵ کد اخیر به صورت محلی همراه با دکمه کپی سریع، سوییچ فعال/غیرفعال، گزینه اختیاری پاک‌سازی خودکار کلیپ‌بورد پس از ۲ دقیقه و بخش آزمایشگر زنده پیامک (Sandbox).

---

## امنیت و حریم خصوصی

- **بدون مجوز اینترنت (`INTERNET`):** برنامه اصلاً به اینترنت متصل نمی‌شود و تمام پردازش‌ها روی دستگاه خودتان انجام می‌گیرد.
- **بدون دسترسی `READ_SMS`:** کدگیر به آرشیو پیامک‌های قدیمی شما دسترسی ندارد و فقط اعلان‌های ورودی را می‌خواند.
- **بدون بکاپ ابری و ردیاب:** با `android:allowBackup="false"`، بدون تبلیغات و بدون هیچ ابزار ردیابی.

---

## راهنمای نصب و تنظیم در سامسونگ و شیائومی

در اندروید ۱۳ و بالاتر (به‌خصوص **Samsung One UI** و **Xiaomi HyperOS / MIUI**):

1. **هشدار Google Play Protect یا Auto Blocker هنگام نصب APK:**
   - چون فایل با کلید مستقل توسعه‌دهنده امضا شده و از استور نصب نمی‌شود، روی **More details (جزئیات بیشتر) ← Install anyway (به‌هرحال نصب شود)** بزنید.
   - در گوشی‌های جدید سامسونگ (One UI 6.1+)، در صورت مسدود شدن نصب، از مسیر **Settings → Security and privacy → Auto Blocker** موقتاً آن را خاموش و بعد از نصب دوباره روشن کنید.
2. **باز کردن قفل Restricted Settings برای دسترسی اعلان:**
   - اگر گزینه دسترسی اعلان برای «کدگیر» خاکستری بود، یک بار روی آن بزنید؛ سپس از دکمه **App Info ← منوی سه‌نقطه (⋮) ← Allow restricted settings** مجوز را فعال کنید.
3. **عملکرد پایدار در پس‌زمینه:**
   - **سامسونگ:** باتری برنامه را روی **Unrestricted** بگذارید و از لیست *Deep Sleeping Apps* خارج کنید.
   - **شیائومی:** در *Battery saver* گزینه **No restrictions** را انتخاب و در صورت نیاز **Autostart** را روشن کنید.

---

## پرسش‌های متداول

<details>
<summary><strong>آیا کدگیر به اینترنت یا پیامک‌های قبلی من دسترسی دارد؟</strong></summary>

خیر. کدگیر هیچ مجوز اینترنت (`INTERNET`) و هیچ مجوز خواندن پیامک (`READ_SMS`) ندارد و تمام پردازش‌ها کاملاً آفلاین روی گوشی انجام می‌شود.
</details>

<details>
<summary><strong>آیا در پیامک‌های بانکی به‌جای کد تایید، مبلغ یا ساعت را کپی نمی‌کند؟</strong></summary>

خیر. تحلیل‌گر `OtpExtractor` قبل از جست‌وجوی کد، مبالغ `ریال`/`تومان`، ساعت، تاریخ و شماره تلفن‌ها را حذف می‌کند و تنها کد متصل به کلیدواژه‌های رمز یا کد را برمی‌دارد.
</details>

---

## تایید اصالت فایل نصبی

پیش از نصب فایل APK می‌توانید اثر انگشت SHA-256 گواهی امضای رسمی کدگیر را بررسی کنید:

- **شناسه بسته:** `io.github.amirvalizadeh.kodgir`
- **امضاکننده:** `CN=Amir Valizadeh, O=Kodgir, C=IR`
- **SHA-256 گواهی امضا:** `8889e8730e8e8a18c23150b839a20a0f6159458c433a28c860c16478a02fc97e`
- **SHA-256 فایل APK (`v1.0.1`):** `f9109383ed5a9b3b981f7c051ec791e9fe47c02fd6351dd9a3b4a2d0fe024df7`
- **گزارش اسکن VirusTotal (`v1.0.1`):** [مشاهده گزارش امنیتی VirusTotal](https://www.virustotal.com/gui/file/f9109383ed5a9b3b981f7c051ec791e9fe47c02fd6351dd9a3b4a2d0fe024df7)

---

## ساخت از سورس

```bash
./gradlew testDebugUnitTest assembleRelease
```

برای امضای نسخه Release با کلید شخصی، فایل `keystore.properties` را در ریشه پروژه بسازید (در `.gitignore` قرار دارد):

```properties
storeFile=/path/to/kodgir-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=kodgir
keyPassword=YOUR_KEY_PASSWORD
```

## مجوز انتشار

[GNU General Public License v3.0 (GPL-3.0)](LICENSE)

</div>
