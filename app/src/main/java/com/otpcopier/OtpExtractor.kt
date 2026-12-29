package com.otpcopier

/**
 * Extracts OTP / verification codes from Persian and English SMS/notification text
 * with strict noise filtering for timestamps, currency amounts, card numbers, phone numbers,
 * landlines, promo/tracking IDs, and dates.
 */
object OtpExtractor {

    private val WEB_OTP_REGEX = Regex("""(?:^|\s)@[A-Za-z0-9.\-]+\s+#(\d{4,8})(?!\d)""")

    private val TIMESTAMP_REGEX = Regex("""(?<!\d)\d{1,2}:\d{2}(?::\d{2})?(?!\d)""")
    private val DATE_REGEX = Regex(
        """(?<!\d)(?:\d{2,4}[/\-.]\d{1,2}[/\-.]\d{1,2}|\d{1,2}[/\-.]\d{1,2}[/\-.]\d{2,4})(?!\d)"""
    )
    private val CARD_FOUR_GROUP_REGEX = Regex(
        """(?<!\d)\d{4}(?:[\s\-]?[\d\*xX•]{4}){2}[\s\-]?\d{4}(?!\d)"""
    )
    private val CARD_MASKED_COMPACT_REGEX = Regex("""(?<!\d)\d{4,6}[\*xX•]{2,8}\d{4}(?!\d)""")
    private val CARD_FULL_REGEX = Regex("""(?<!\d)\d{16}(?!\d)""")
    private val DURATION_REGEX = Regex(
        """(?<!\d)\d{1,4}\s*(?:ثانیه|دقیقه|ساعت|seconds?|secs?|minutes?|mins?|hours?)(?![\p{L}\p{N}])""",
        RegexOption.IGNORE_CASE
    )
    private val PHONE_IRAN_MOBILE_REGEX = Regex(
        """(?<!\d)(?:\+98|0098|98|0)9(?:[\s\-]?\d){7,9}(?!\d)"""
    )
    private val PHONE_IRAN_LANDLINE_REGEX = Regex(
        """(?<!\d)(?:\+98|0098|0)[1-8]\d[\s\-]?\d{4,8}(?!\d)"""
    )
    private val PHONE_INTL_98_REGEX = Regex(
        """(?<!\d)\+98(?:[\s\-]?\d){8,10}(?!\d)"""
    )
    private val NEGATIVE_CONTEXT_REGEX = Regex(
        """(?<![\p{L}\p{N}])(?:(?:کد|شماره|شناسه)[ \t]+(?:تخفیف|هدیه|پیگیری|رهگیری|مرجع|سفارش|مرسوله|پستی|ملی|شعبه|پایانه|پذیرنده|خطا|قبض|پرونده)|(?:promo|discount|coupon|tracking|order|ref|reference|invoice|postal|zip|error)(?:[ \t]+(?:code|number|no|id))?)(?![\p{L}\p{N}])[ \t\u00A0:：\-–—=]*[A-Za-z0-9\-]{3,16}""",
        RegexOption.IGNORE_CASE
    )
    private val CURRENCY_PREFIX_REGEX = Regex(
        """(?<![\p{L}\p{N}])(?:مبلغ|مانده|موجودی|ریال|تومان|تومن|amount|balance)(?![\p{L}\p{N}])[ \t\u00A0]*[:：\-]?[ \t\u00A0]*[+\-]?\d[\d,،٬.]*(?:[ \t\u00A0]*(?:ریال|تومان|تومن|rial|irr|toman)(?![\p{L}\p{N}]))?""",
        RegexOption.IGNORE_CASE
    )
    private val CURRENCY_SUFFIX_REGEX = Regex(
        """[+\-]?\d[\d,،٬.]*[ \t\u00A0]*(?:ریال|تومان|تومن|rial|irr|toman)(?![\p{L}\p{N}])""",
        RegexOption.IGNORE_CASE
    )
    private val THOUSAND_SEP_REGEX = Regex("""(?<!\d)\d{1,3}(?:[,،٬.]\d{3})+(?!\d)""")

    // Ordered longest-first so compound phrases match before single words.
    private const val STRONG_KEYWORDS_PATTERN =
        "(?:رمز دوم پویای|رمز دوم پویا|رمز یک بار مصرف|رمز یکبار مصرف|رمز یکبارمصرف|" +
            "رمز عبور موقت|رمز اینترنتی|رمز پویای|رمز پویا|رمز دوم|رمز موقت|رمز شخصی|رمز بازیابی|" +
            "کد یک بار مصرف|کد یکبار مصرف|کد یکبارمصرف|کد احراز هویت|کد اعتبار سنجی|کد اعتبارسنجی|" +
            "کد تاییدیه|کد تائیدیه|کد فعال سازی|کد فعالسازی|کد امنیتی|کد تایید|کد تائید|" +
            "کد ورود|کد احراز|کد موقت|کد بازیابی|کد محرمانه|" +
            "شناسه تایید|شناسه تائید|شناسه ورود|" +
            "verification code|security code|login code|steam guard code|" +
            "one[\\s\\-]time password|one[\\s\\-]time code|auth(?:entication)? code|confirmation code|" +
            "verification|passcode|password|otp|pin|رمز)"

    private const val ALL_KEYWORDS_PATTERN = "(?:$STRONG_KEYWORDS_PATTERN|code|کد)"

    private val BOUNDED_STRONG_KEYWORD = """(?<![\p{L}\p{N}])$STRONG_KEYWORDS_PATTERN(?![\p{L}\p{N}])"""
    private val BOUNDED_ALL_KEYWORD = """(?<![\p{L}\p{N}])$ALL_KEYWORDS_PATTERN(?![\p{L}\p{N}])"""

    private val PROMO_TERMS_REGEX = Regex(
        """(?<![\p{L}\p{N}])(?:تخفیف|کوپن|promo|discount|coupon)(?![\p{L}\p{N}])""",
        RegexOption.IGNORE_CASE
    )

    private val STRONG_KEYWORD_PRESENT_REGEX = Regex(BOUNDED_STRONG_KEYWORD, RegexOption.IGNORE_CASE)

    private val KEYWORD_BEFORE_CODE_REGEX = Regex(
        """$BOUNDED_ALL_KEYWORD(?:[ \t\u00A0:：\-–—=()«»"']+(?!\d)[\p{L}]+){0,5}[ \t\u00A0:：\-–—=()«»"']*(?:\n[ \t\u00A0]*)?(?:[A-Z]\-|#|\*)?(?<!\d)(\d{3}[ \t\-]\d{3}|\d{4,8})(?!\d)""",
        RegexOption.IGNORE_CASE
    )

    private val STRONG_KEYWORD_BEFORE_CODE_REGEX = Regex(
        """$BOUNDED_STRONG_KEYWORD(?:[ \t\u00A0:：\-–—=()«»"']+(?!\d)[\p{L}]+){0,5}[ \t\u00A0:：\-–—=()«»"']*(?:\n[ \t\u00A0]*)?(?:[A-Z]\-|#|\*)?(?<!\d)(\d{3}[ \t\-]\d{3}|\d{4,8})(?!\d)""",
        RegexOption.IGNORE_CASE
    )

    // Horizontal whitespace only so reference numbers on a previous line never match the next line's keyword.
    private val CODE_BEFORE_KEYWORD_REGEX = Regex(
        """(?<![\p{L}\p{N}\d])(?:[A-Z]\-|#|\*)?(\d{3}[ \t\-]\d{3}|\d{4,8})(?!\d)[ \t\u00A0:：\-–—=]+(?:is[ \t]+(?:your[ \t]+)?(?:[\p{L}]+[ \t]+)?)?$BOUNDED_ALL_KEYWORD""",
        RegexOption.IGNORE_CASE
    )

    private val STRONG_CODE_BEFORE_KEYWORD_REGEX = Regex(
        """(?<![\p{L}\p{N}\d])(?:[A-Z]\-|#|\*)?(\d{3}[ \t\-]\d{3}|\d{4,8})(?!\d)[ \t\u00A0:：\-–—=]+(?:is[ \t]+(?:your[ \t]+)?(?:[\p{L}]+[ \t]+)?)?$BOUNDED_STRONG_KEYWORD""",
        RegexOption.IGNORE_CASE
    )

    private const val ALPHANUMERIC_KEYWORDS =
        "(?:steam guard code|verification code|security code|login code|کد تایید|کد تائید|کد ورود|رمز پویا|رمز موقت|رمز شخصی)"

    private val ALPHANUMERIC_OTP_REGEX = Regex(
        """(?<![\p{L}\p{N}])$ALPHANUMERIC_KEYWORDS(?![\p{L}\p{N}])[ \t\u00A0:：\-–—=]+([A-Z0-9]{5,8})(?![\p{L}\p{N}])""",
        RegexOption.IGNORE_CASE
    )

    private val FALLBACK_BLOCKED_TERMS_REGEX = Regex(
        """(?<![\p{L}\p{N}])(?:ریال|تومان|تومن|مانده|مبلغ|موجودی|برداشت|واریز|حساب|کارت|تراکنش|بانکداری|بانک|تخفیف|هدیه|کوپن|پیگیری|رهگیری|مرسوله|سفارش|پستی|rial|irr|toman|balance|amount|debit|credit|usd|eur|promo|discount|coupon|tracking|invoice)(?![\p{L}\p{N}])""",
        RegexOption.IGNORE_CASE
    )

    private val FALLBACK_CODE_REGEX = Regex("""(?<!\d)(\d{4,6})(?!\d)""")
    private val GROUPED_SEP_REGEX = Regex("""[\s\-]""")

    fun extract(rawText: String?): String? {
        if (rawText.isNullOrBlank()) return null

        // Step A: Normalize digits, Arabic letter variants, ZWNJ, and bidi controls.
        val normalized = normalize(rawText)

        // Step B.0: W3C WebOTP origin-bound code (highest confidence, zero false positives).
        WEB_OTP_REGEX.find(normalized)?.let { return it.groupValues[1] }

        // Step B: Noise Removal (replace matches with space to preserve boundaries).
        val cleaned = removeNoise(normalized)

        // Step C: Keyword-Anchored Extraction (avoid bare "کد"/"code" on promotional messages).
        val hasPromoWithoutStrongAuth =
            PROMO_TERMS_REGEX.containsMatchIn(normalized) &&
                !STRONG_KEYWORD_PRESENT_REGEX.containsMatchIn(normalized)

        val beforeRegex = if (hasPromoWithoutStrongAuth) STRONG_KEYWORD_BEFORE_CODE_REGEX else KEYWORD_BEFORE_CODE_REGEX
        val afterRegex = if (hasPromoWithoutStrongAuth) STRONG_CODE_BEFORE_KEYWORD_REGEX else CODE_BEFORE_KEYWORD_REGEX

        beforeRegex.find(cleaned)?.let { return cleanCode(it.groupValues[1]) }
        afterRegex.find(cleaned)?.let { return cleanCode(it.groupValues[1]) }

        // Step C.3: Conservative uppercase alphanumeric OTPs (e.g., Steam Guard R7K2M).
        ALPHANUMERIC_OTP_REGEX.find(cleaned)?.let { match ->
            val candidate = match.groupValues[1].uppercase()
            if (candidate.any { it.isDigit() } && candidate.any { it in 'A'..'Z' }) {
                return candidate
            }
        }

        // Step D: Fallback for short non-banking, non-promo messages.
        if (normalized.length < 120 && !FALLBACK_BLOCKED_TERMS_REGEX.containsMatchIn(normalized)) {
            FALLBACK_CODE_REGEX.find(cleaned)?.let { return it.groupValues[1] }
        }

        return null
    }

    private fun cleanCode(raw: String): String = GROUPED_SEP_REGEX.replace(raw, "")

    internal fun normalize(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '\u06F0'..'\u06F9' -> sb.append(('0'.code + (ch.code - '\u06F0'.code)).toChar())
                in '\u0660'..'\u0669' -> sb.append(('0'.code + (ch.code - '\u0660'.code)).toChar())
                '\u064A' -> sb.append('\u06CC') // Arabic ي -> Persian ی
                '\u0643' -> sb.append('\u06A9') // Arabic ك -> Persian ک
                '\u0623', '\u0625' -> sb.append('\u0627') // أ / إ -> ا
                '\u200C' -> sb.append(' ') // ZWNJ -> space
                '\u200E', '\u200F',
                in '\u202A'..'\u202E',
                in '\u2066'..'\u2069' -> Unit // Strip bidi control characters
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun removeNoise(text: String): String {
        var result = text
        result = TIMESTAMP_REGEX.replace(result, " ")
        result = DATE_REGEX.replace(result, " ")
        result = CARD_FOUR_GROUP_REGEX.replace(result, " ")
        result = CARD_MASKED_COMPACT_REGEX.replace(result, " ")
        result = CARD_FULL_REGEX.replace(result, " ")
        result = DURATION_REGEX.replace(result, " ")
        result = PHONE_IRAN_MOBILE_REGEX.replace(result, " ")
        result = PHONE_IRAN_LANDLINE_REGEX.replace(result, " ")
        result = PHONE_INTL_98_REGEX.replace(result, " ")
        result = NEGATIVE_CONTEXT_REGEX.replace(result, " ")
        result = CURRENCY_SUFFIX_REGEX.replace(result, " ")
        result = CURRENCY_PREFIX_REGEX.replace(result, " ")
        result = THOUSAND_SEP_REGEX.replace(result, " ")
        return result
    }
}
