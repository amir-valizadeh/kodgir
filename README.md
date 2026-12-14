# کدگیر (Kodgir)

اپلیکیشن سبک، متن‌باز و کاملاً آفلاین اندروید برای شناسایی و کپی خودکار کدهای تایید و رمزهای پویا (OTP) فارسی و انگلیسی از اعلان‌های ورودی (پیامک و پیام‌رسان‌ها).

**Kodgir** is a lightweight, 100% offline, FOSS Android app built with Kotlin and Jetpack Compose that automatically extracts Persian and English OTP / verification codes from incoming notifications and copies them to your clipboard.

---

## ویژگی‌ها / Features

- **کاملاً آفلاین و بدون مجوز اینترنت:** هیچ دسترسی `INTERNET` در برنامه وجود ندارد؛ تمامی پردازش‌ها روی خود دستگاه انجام می‌شود.
- **سرویس پس‌زمینه (`NotificationListenerService`):** خواندن `title`, `text`, `bigText` و جدیدترین پیام در رشته‌های انباشته‌شده (`MessagingStyle` / `InboxStyle` در Samsung Messages و Google Messages)، با جلوگیری از تکرار کد یکسان تا ۱۰ ثانیه.
- **تحلیل‌گر هوشمند فارسی و انگلیسی (`OtpExtractor`):**
  - تبدیل خودکار ارقام فارسی (`۰-۹`) و عربی (`٠-٩`) به انگلیسی.
  - حذف ساعت، تاریخ شمسی/میلادی، شماره موبایل (`09...`، `+98...`، `989...`) و مبالغ بانکی (`ریال`، `تومان`، `مبلغ`، `مانده` و اعداد با جداکننده هزارگان).
  - استخراج اولویت‌دار بر اساس کلیدواژه‌های فارسی (`رمز پویا`، `رمز دوم`، `کد تایید`، `کد ورود`، `رمز`، `کد` و...) و انگلیسی (`OTP`, `PIN`, `code`, `verification`, `passcode`, `password`).
- **رابط کاربری Material 3 راست‌به‌چپ (RTL):** تاریخچه ۱۵ کد اخیر با کپی تک‌لمسی، تاگل فعال/غیرفعال و آزمایشگر زنده پیامک (Sandbox).
- **آماده برای F-Droid:** بدون کتابخانه اختصاصی (Zero proprietary blobs)، غیرفعال بودن `dependenciesInfo`، `allowBackup="false"`، و شامل متادیتای Fastlane به دو زبان فارسی و انگلیسی.

---

## نکات مهم در سامسونگ و شیائومی (اندروید ۱۳ به بالا)

1. **خطای Restricted Settings هنگام فعال‌سازی دسترسی اعلان:**
   اگر برنامه را به‌صورت APK نصب کرده باشید، گزینه دسترسی اعلان ممکن است خاکستری باشد. یک بار روی آن بزنید تا پیام محدودیت نمایش داده شود، سپس از دکمه **App Info → منوی سه‌نقطه (⋮) → Allow restricted settings** مجوز را فعال کنید.
2. **جلوگیری از خوابیدن در پس‌زمینه:**
   در گوشی‌های سامسونگ (Deep Sleeping Apps) و شیائومی (MIUI/HyperOS Battery Saver)، باتری برنامه را روی **Unrestricted / بدون محدودیت** قرار دهید.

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

## تایید اصالت فایل نصبی / Signing Verification

برای اطمینان از عدم دستکاری فایل APK، پیش از نصب می‌توانید اثر انگشت SHA-256 گواهی امضای رسمی را بررسی کنید:

- **Signer:** `CN=Amir Valizadeh, O=Kodgir, C=IR`
- **SHA-256:** `8889e8730e8e8a18c23150b839a20a0f6159458c433a28c860c16478a02fc97e`

## مجوز / License

[GNU General Public License v3.0 (GPL-3.0)](LICENSE)
