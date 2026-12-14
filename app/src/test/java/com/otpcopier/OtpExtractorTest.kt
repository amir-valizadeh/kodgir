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
}
