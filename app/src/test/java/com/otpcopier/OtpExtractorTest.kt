package com.otpcopier

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OtpExtractorTest {

    @Test
    fun samanBankSampleExtractsExactOtp() {
        val sms = "بانک سامان\nخريد\nاعتبارسنجی ایران\nمبلغ 330,000 ريال\nرمز 689014\nزمان اعتبار رمز 21:42:35"
        assertEquals("689014", OtpExtractor.extract(sms))
    }

    @Test
    fun samanBankCafeBazaarOtpAndDebitSms() {
        val otpSms = "بانک سامان\nخريد\nكافه بازار\nمبلغ 400,000 ريال\nرمز 889249\nزمان اعتبار رمز 20:23:26"
        assertEquals("889249", OtpExtractor.extract(otpSms))

        val debitSms = "بانك سامان\nبرداشت مبلغ 400,000 خريدکالا\nاز \u202A9621-888-3053894-1\u202C\nمانده 60,858,091\n1405/10/8\n20:22:27"
        assertNull(OtpExtractor.extract(debitSms))
    }

    @Test
    fun iranianBanksRealFormats() {
        // Bank Mellat (Persian digits + validity seconds + currency)
        val mellat = "بانک ملت\nمبلغ 250,000 ریال\nرمز پویا: ۴۹۲۸۱۷\nمدت اعتبار 120 ثانیه"
        assertEquals("492817", OtpExtractor.extract(mellat))

        // Bank Pasargad (masked card number before OTP)
        val pasargad = "بانک پاسارگاد\nکارت 5022-2910-****-1234\nمبلغ 1,200,000 ریال\nرمز دوم: 738291\n1403/09/24 14:20"
        assertEquals("738291", OtpExtractor.extract(pasargad))

        // Bank Melli
        val melli = "بانک ملی ایران\nبرداشت از حساب با مبلغ 500,000 ریال\nرمز دوم پویا 819204"
        assertEquals("819204", OtpExtractor.extract(melli))

        // Bank Saderat
        val saderat = "بانک صادرات ایران\nرمز یکبار مصرف: 604912\nمبلغ: 450,000 ریال"
        assertEquals("604912", OtpExtractor.extract(saderat))

        // Bank Tejarat
        val tejarat = "بانک تجارت\nکد امنیتی: 951753\nاعتبار 2 دقیقه"
        assertEquals("951753", OtpExtractor.extract(tejarat))

        // Bank Sepah
        val sepah = "بانک سپه\nرمز اینترنتی: 382910\nمبلغ 100,000 ریال"
        assertEquals("382910", OtpExtractor.extract(sepah))

        // BluBank
        val blubank = "کد ورود شما به بلو: 394812\nاین کد را در اختیار دیگران قرار ندهید."
        assertEquals("394812", OtpExtractor.extract(blubank))
    }

    @Test
    fun iranianAndGlobalServicesFormats() {
        assertEquals("49210", OtpExtractor.extract("کد ورود به اسنپ: 49210\nSnapp"))
        assertEquals("83719", OtpExtractor.extract("تپسی - کد تایید شما: 83719"))
        assertEquals("618294", OtpExtractor.extract("دیجی‌کالا\nکد تاییدیه ورود به دیجی‌کالا: 618294"))
        assertEquals("59201", OtpExtractor.extract("Telegram code: 59201. Do not give this code to anyone."))
        assertEquals("482910", OtpExtractor.extract("G-482910 is your Google verification code."))
    }

    @Test
    fun persianAndArabicDigitsAreNormalized() {
        assertEquals("689014", OtpExtractor.extract("رمز پویا: ۶۸۹۰۱۴"))
        assertEquals("741258", OtpExtractor.extract("كود التحقق code: ٧٤١٢٥٨"))
        assertEquals("123456", OtpExtractor.extract("کد تایید شما: ۱۲۳۴۵۶"))
    }

    @Test
    fun englishKeywordAnchoredCases() {
        assertEquals("482910", OtpExtractor.extract("Your verification code is: 482910"))
        assertEquals("8392", OtpExtractor.extract("OTP - 8392"))
        assertEquals("992817", OtpExtractor.extract("992817 is your passcode"))
        assertEquals("55443322", OtpExtractor.extract("PIN: 55443322"))
        assertEquals("71920", OtpExtractor.extract("Use password: 71920 to sign in"))
        assertEquals("391048", OtpExtractor.extract("Security code: 391048 (valid for 5 minutes)"))
    }

    @Test
    fun persianKeywordVariationsBeforeAndAfterCode() {
        assertEquals("512904", OtpExtractor.extract("کد فعالسازی: 512904"))
        assertEquals("90312", OtpExtractor.extract("کد ورود- 90312"))
        assertEquals("448120", OtpExtractor.extract("شناسه ورود\n448120"))
        assertEquals("314159", OtpExtractor.extract("رمز دوم شما 314159 است"))
        assertEquals("667788", OtpExtractor.extract("667788 کد احراز"))
    }

    @Test
    fun noiseRejectionWithoutValidOtpReturnsNull() {
        assertNull(OtpExtractor.extract("زمان اعتبار رمز 21:42:35"))
        assertNull(OtpExtractor.extract("تاریخ تراکنش 1403/09/24 ساعت 09:15"))
        assertNull(OtpExtractor.extract("Date: 2026-12-14 Time: 19:47:54"))
        assertNull(OtpExtractor.extract("تماس با پشتیبانی 09123456789 یا +989123456789 یا 989123456789"))
        assertNull(OtpExtractor.extract("مبلغ 330,000 ريال\nمانده 500000 تومان"))
        assertNull(OtpExtractor.extract("برداشت 250000 ریال از حساب"))
        assertNull(OtpExtractor.extract("واریز به کارت 5022-2910-****-1234\nمدت 120 ثانیه"))
    }

    @Test
    fun wordBoundaryProtectsAgainstSubstringMatches() {
        assertNull(OtpExtractor.extract("سرویس بانکداری مدرن 12345 فعال شد"))
        assertNull(OtpExtractor.extract("Your barcode 1234567 is ready for pickup"))
        assertNull(
            OtpExtractor.extract(
                "Your barcode 12345 is ready for pickup at the local store today with all shipping and tracking details attached for your order"
            )
        )
    }

    @Test
    fun fallbackBehaviorForShortAndLongMessages() {
        // Short message (< 120 chars), no keyword, no banking terms -> Step D extracts 4-6 digit number
        assertEquals("48291", OtpExtractor.extract("Your login: 48291"))

        // Short message with banking/currency word -> Step D must reject
        assertNull(OtpExtractor.extract("مانده 12345"))

        // Long message (>= 120 chars) without keyword -> Step D must reject
        val longMsg = "Hello user, this is a very long informational notification message that contains a number 48291 inside a paragraph exceeding one hundred twenty characters."
        assertNull(OtpExtractor.extract(longMsg))
    }

    @Test
    fun iranGovBanksAndEzafeAndZwnjFormats() {
        assertEquals("123456", OtpExtractor.extract("کد ورود به حساب کاربری: 123456"))
        assertEquals("492817", OtpExtractor.extract("بانک ملت\nمبلغ 500,000 ریال\nرمز پویای شما جهت خرید اینترنتی: 492817"))
        assertEquals("604912", OtpExtractor.extract("بانک سامان\nرمز یک\u200Cبار مصرف: 604912\nمبلغ 100,000 ریال"))
        assertEquals("739184", OtpExtractor.extract("سامانه ثنا\nکد تائید شما: 739184"))
        assertEquals("519204", OtpExtractor.extract("رمز شخصی: 519204"))
        assertEquals("829104", OtpExtractor.extract("سجام\nشناسه تایید: 829104"))
    }

    @Test
    fun webOtpGroupedAndAlphanumericFormats() {
        assertEquals("482910", OtpExtractor.extract("پنجره ملی خدمات دولت\n@my.gov.ir #482910"))
        assertEquals("123456", OtpExtractor.extract("WhatsApp code: 123-456"))
        assertEquals("123456", OtpExtractor.extract("Instagram security code: 123 456"))
        assertEquals("R7K2M", OtpExtractor.extract("Steam Guard code: R7K2M"))
        assertNull(OtpExtractor.extract("Security code: LOGIN"))
    }

    @Test
    fun crossNewlineCardsLandlinesAndPromoTrackingProtection() {
        assertEquals("689014", OtpExtractor.extract("بانک سامان\nشماره پیگیری 998877\nرمز پویای شما: 689014"))
        assertNull(OtpExtractor.extract("بانک بلو\nکارت 6219-86**-****-1234\nبرداشت 200,000 ریال"))
        assertNull(OtpExtractor.extract("سفارش شما تحویل شد. پشتیبانی: 021-87641"))
        assertNull(OtpExtractor.extract("کد تخفیف ویژه شما: 482910"))
        assertNull(OtpExtractor.extract("تا ۵۰ هزار تومان تخفیف! کد: 482910"))
        assertNull(OtpExtractor.extract("سفارش ثبت شد. کد پیگیری: 849201"))
    }
}
