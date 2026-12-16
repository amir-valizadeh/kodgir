package com.otpcopier

/**
 * Extracts OTP / verification codes from Persian and English SMS/notification text
 * with strict noise filtering for timestamps, currency amounts, card numbers, phone numbers, and dates.
 */
object OtpExtractor {

    private val TIMESTAMP_REGEX = Regex("""(?<!\d)\d{1,2}:\d{2}(?::\d{2})?(?!\d)""")
    private val DATE_REGEX = Regex(
        """(?<!\d)(?:\d{4}[/\-.]\d{1,2}[/\-.]\d{1,2}|\d{1,2}[/\-.]\d{1,2}[/\-.]\d{2,4})(?!\d)"""
    )
    private val CARD_MASKED_REGEX = Regex("""(?<!\d)\d{4}[\s\-]?[\d\*]{2,8}[\s\-]?\d{4}(?!\d)""")
    private val CARD_FULL_REGEX = Regex("""(?<!\d)\d{16}(?!\d)""")
    private val DURATION_REGEX = Regex(
        """(?<!\d)\d{1,3}\s*(?:ثانیه|دقیقه|seconds?|minutes?|mins?)(?![\p{L}\p{N}])""",
        RegexOption.IGNORE_CASE
    )
    private val PHONE_IRAN_REGEX = Regex(
        """(?<!\d)(?:\+98|0098|98|0)9(?:[\s\-]?\d){7,9}(?!\d)"""
    )
    private val PHONE_INTL_98_REGEX = Regex(
        """(?<!\d)\+98(?:[\s\-]?\d){8,10}(?!\d)"""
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
    private const val KEYWORDS_PATTERN =
        "(?:رمز دوم پویا|رمز یکبار مصرف|رمز یکبارمصرف|رمز اینترنتی|کد یکبار مصرف|کد یکبارمصرف|" +
            "کد تاییدیه|کد امنیتی|کد فعال سازی|کد فعالسازی|رمز پویا|رمز دوم|" +
            "کد ورود|کد تایید|کد احراز|شناسه ورود|" +
            "verification code|security code|login code|verification|passcode|password|code|otp|pin|رمز|کد)"

    private val BOUNDED_KEYWORD = """(?<![\p{L}\p{N}])$KEYWORDS_PATTERN(?![\p{L}\p{N}])"""

    private val KEYWORD_BEFORE_CODE_REGEX = Regex(
        """$BOUNDED_KEYWORD(?:[\s:：\-–—=]+(?:شما|موقت|به|در|برای|اپلیکیشن|بانک|بلو|اسنپ|تپسی|دیجی[\s‌]*کالا|is|number|for|to|G)){0,3}[\s:：\-–—=]+(?:G\-)?(?<!\d)(\d{4,8})(?!\d)""",
        RegexOption.IGNORE_CASE
    )

    private val CODE_BEFORE_KEYWORD_REGEX = Regex(
        """(?<![\p{L}\p{N}\d])(?:G\-)?(\d{4,8})(?!\d)[\s:：\-–—=]+(?:is\s+(?:your\s+)?(?:[\p{L}]+\s+)?)?$BOUNDED_KEYWORD""",
        RegexOption.IGNORE_CASE
    )

    private val FALLBACK_BANKING_TERMS_REGEX = Regex(
        """(?<![\p{L}\p{N}])(?:ریال|تومان|تومن|مانده|مبلغ|موجودی|برداشت|واریز|حساب|کارت|تراکنش|بانکداری|بانک|rial|irr|toman|balance|amount|debit|credit|usd|eur)(?![\p{L}\p{N}])""",
        RegexOption.IGNORE_CASE
    )

    private val FALLBACK_CODE_REGEX = Regex("""(?<!\d)(\d{4,6})(?!\d)""")

    fun extract(rawText: String?): String? {
        if (rawText.isNullOrBlank()) return null

        // Step A: Normalize digits, Arabic letter variants, ZWNJ, and bidi controls.
        val normalized = normalize(rawText)

        // Step B: Noise Removal (replace matches with space to preserve boundaries).
        val cleaned = removeNoise(normalized)

        // Step C: Keyword-Anchored Extraction (Highest Priority).
        KEYWORD_BEFORE_CODE_REGEX.find(cleaned)?.let { return it.groupValues[1] }
        CODE_BEFORE_KEYWORD_REGEX.find(cleaned)?.let { return it.groupValues[1] }

        // Step D: Fallback for short non-banking messages.
        if (normalized.length < 120 && !FALLBACK_BANKING_TERMS_REGEX.containsMatchIn(normalized)) {
            FALLBACK_CODE_REGEX.find(cleaned)?.let { return it.groupValues[1] }
        }

        return null
    }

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
        result = CARD_MASKED_REGEX.replace(result, " ")
        result = CARD_FULL_REGEX.replace(result, " ")
        result = DURATION_REGEX.replace(result, " ")
        result = PHONE_IRAN_REGEX.replace(result, " ")
        result = PHONE_INTL_98_REGEX.replace(result, " ")
        result = CURRENCY_SUFFIX_REGEX.replace(result, " ")
        result = CURRENCY_PREFIX_REGEX.replace(result, " ")
        result = THOUSAND_SEP_REGEX.replace(result, " ")
        return result
    }
}
