(function () {
  "use strict";

  const WEB_OTP_RE = /(?:^|\s)@[A-Za-z0-9.-]+\s+#(\d{4,8})(?!\d)/;
  const TIMESTAMP_RE = /(?<!\d)\d{1,2}:\d{2}(?::\d{2})?(?!\d)/g;
  const DATE_RE = /(?<!\d)(?:\d{2,4}[/.-]\d{1,2}[/.-]\d{1,2}|\d{1,2}[/.-]\d{1,2}[/.-]\d{2,4})(?!\d)/g;
  const CARD_FOUR_GROUP_RE = /(?<!\d)\d{4}(?:[\s-]?[\d*xX•]{4}){2}[\s-]?\d{4}(?!\d)/g;
  const CARD_MASKED_COMPACT_RE = /(?<!\d)\d{4,6}[*xX•]{2,8}\d{4}(?!\d)/g;
  const CARD_FULL_RE = /(?<!\d)\d{16}(?!\d)/g;
  const DURATION_RE = /(?<!\d)\d{1,4}\s*(?:ثانیه|دقیقه|ساعت|seconds?|secs?|minutes?|mins?|hours?)(?![\p{L}\p{N}])/giu;
  const PHONE_IRAN_MOBILE_RE = /(?<!\d)(?:\+98|0098|98|0)9(?:[\s-]?\d){7,9}(?!\d)/g;
  const PHONE_IRAN_LANDLINE_RE = /(?<!\d)(?:\+98|0098|0)[1-8]\d[\s-]?\d{4,8}(?!\d)/g;
  const PHONE_INTL_98_RE = /(?<!\d)\+98(?:[\s-]?\d){8,10}(?!\d)/g;
  const NEGATIVE_CONTEXT_RE = /(?<![\p{L}\p{N}])(?:(?:کد|شماره|شناسه)[ \t]+(?:تخفیف|هدیه|پیگیری|رهگیری|مرجع|سفارش|مرسوله|پستی|ملی|شعبه|پایانه|پذیرنده|خطا|قبض|پرونده)|(?:promo|discount|coupon|tracking|order|ref|reference|invoice|postal|zip|error)(?:[ \t]+(?:code|number|no|id))?)(?![\p{L}\p{N}])[ \t\u00A0:：–—=-]*[A-Za-z0-9-]{3,16}/giu;
  const CURRENCY_SUFFIX_RE = /[+-]?\d[\d,،٬.]*[ \t\u00A0]*(?:ریال|تومان|تومن|rial|irr|toman)(?![\p{L}\p{N}])/giu;
  const CURRENCY_PREFIX_RE = /(?<![\p{L}\p{N}])(?:مبلغ|مانده|موجودی|ریال|تومان|تومن|amount|balance)(?![\p{L}\p{N}])[ \t\u00A0]*[:：-]?[ \t\u00A0]*[+-]?\d[\d,،٬.]*(?:[ \t\u00A0]*(?:ریال|تومان|تومن|rial|irr|toman)(?![\p{L}\p{N}]))?/giu;
  const THOUSAND_SEP_RE = /(?<!\d)\d{1,3}(?:[,،٬.]\d{3})+(?!\d)/g;

  const STRONG_KEYWORDS =
    "(?:رمز دوم پویای|رمز دوم پویا|رمز یک بار مصرف|رمز یکبار مصرف|رمز یکبارمصرف|" +
    "رمز عبور موقت|رمز اینترنتی|رمز پویای|رمز پویا|رمز دوم|رمز موقت|رمز شخصی|رمز بازیابی|" +
    "کد یک بار مصرف|کد یکبار مصرف|کد یکبارمصرف|کد احراز هویت|کد اعتبار سنجی|کد اعتبارسنجی|" +
    "کد تاییدیه|کد تائیدیه|کد فعال سازی|کد فعالسازی|کد امنیتی|کد تایید|کد تائید|" +
    "کد ورود|کد احراز|کد موقت|کد بازیابی|کد محرمانه|" +
    "شناسه تایید|شناسه تائید|شناسه ورود|" +
    "verification code|security code|login code|steam guard code|" +
    "one[\\s-]time password|one[\\s-]time code|auth(?:entication)? code|confirmation code|" +
    "verification|passcode|password|otp|pin|رمز)";

  const ALL_KEYWORDS = "(?:" + STRONG_KEYWORDS + "|code|کد)";
  const BOUNDED_STRONG = "(?<![\\p{L}\\p{N}])" + STRONG_KEYWORDS + "(?![\\p{L}\\p{N}])";
  const BOUNDED_ALL = "(?<![\\p{L}\\p{N}])" + ALL_KEYWORDS + "(?![\\p{L}\\p{N}])";

  const PROMO_TERMS_RE = /(?<![\p{L}\p{N}])(?:تخفیف|کوپن|promo|discount|coupon)(?![\p{L}\p{N}])/iu;
  const STRONG_PRESENT_RE = new RegExp(BOUNDED_STRONG, "iu");

  const FILLER = "(?:[ \\t\\u00A0:：–—=()«»\"'-]+(?!\\d)[\\p{L}]+){0,5}[ \\t\\u00A0:：–—=()«»\"'-]*(?:\\n[ \\t\\u00A0]*)?(?:[A-Z]-|#|\\*)?(?<!\\d)(\\d{3}[ \\t-]\\d{3}|\\d{4,8})(?!\\d)";
  const KW_BEFORE_ALL_RE = new RegExp(BOUNDED_ALL + FILLER, "iu");
  const KW_BEFORE_STRONG_RE = new RegExp(BOUNDED_STRONG + FILLER, "iu");

  const CODE_BEFORE_PREFIX = "(?<![\\p{L}\\p{N}\\d])(?:[A-Z]-|#|\\*)?(\\d{3}[ \\t-]\\d{3}|\\d{4,8})(?!\\d)[ \\t\\u00A0:：–—=-]+(?:is[ \\t]+(?:your[ \\t]+)?(?:[\\p{L}]+[ \\t]+)?)?";
  const KW_AFTER_ALL_RE = new RegExp(CODE_BEFORE_PREFIX + BOUNDED_ALL, "iu");
  const KW_AFTER_STRONG_RE = new RegExp(CODE_BEFORE_PREFIX + BOUNDED_STRONG, "iu");

  const ALPHA_OTP_RE = /(?<![\p{L}\p{N}])(?:steam guard code|verification code|security code|login code|کد تایید|کد تائید|کد ورود|رمز پویا|رمز موقت|رمز شخصی)(?![\p{L}\p{N}])[ \t\u00A0:：–—=-]+([A-Z0-9]{5,8})(?![\p{L}\p{N}])/iu;

  const FALLBACK_BLOCKED_RE =
    /(?<![\p{L}\p{N}])(?:ریال|تومان|تومن|مانده|مبلغ|موجودی|برداشت|واریز|حساب|کارت|تراکنش|بانکداری|بانک|تخفیف|هدیه|کوپن|پیگیری|رهگیری|مرسوله|سفارش|پستی|rial|irr|toman|balance|amount|debit|credit|usd|eur|promo|discount|coupon|tracking|invoice)(?![\p{L}\p{N}])/iu;

  const FALLBACK_CODE_RE = /(?<!\d)(\d{4,6})(?!\d)/;

  function cleanCode(raw) {
    return raw.replace(/[\s-]+/g, "");
  }

  function normalize(input) {
    let out = "";
    for (let i = 0; i < input.length; i++) {
      const ch = input[i];
      const code = input.charCodeAt(i);
      if (code >= 0x06f0 && code <= 0x06f9) {
        out += String.fromCharCode(48 + (code - 0x06f0));
      } else if (code >= 0x0660 && code <= 0x0669) {
        out += String.fromCharCode(48 + (code - 0x0660));
      } else if (ch === "\u064a") {
        out += "\u06cc";
      } else if (ch === "\u0643") {
        out += "\u06a9";
      } else if (ch === "\u0623" || ch === "\u0625") {
        out += "\u0627";
      } else if (ch === "\u200c") {
        out += " ";
      } else if (
        ch === "\u200e" ||
        ch === "\u200f" ||
        (code >= 0x202a && code <= 0x202e) ||
        (code >= 0x2066 && code <= 0x2069)
      ) {
        continue;
      } else {
        out += ch;
      }
    }
    return out;
  }

  function removeNoise(text) {
    return text
      .replace(TIMESTAMP_RE, " ")
      .replace(DATE_RE, " ")
      .replace(CARD_FOUR_GROUP_RE, " ")
      .replace(CARD_MASKED_COMPACT_RE, " ")
      .replace(CARD_FULL_RE, " ")
      .replace(DURATION_RE, " ")
      .replace(PHONE_IRAN_MOBILE_RE, " ")
      .replace(PHONE_IRAN_LANDLINE_RE, " ")
      .replace(PHONE_INTL_98_RE, " ")
      .replace(NEGATIVE_CONTEXT_RE, " ")
      .replace(CURRENCY_SUFFIX_RE, " ")
      .replace(CURRENCY_PREFIX_RE, " ")
      .replace(THOUSAND_SEP_RE, " ");
  }

  function extract(rawText) {
    if (!rawText || !rawText.trim()) return null;
    const normalized = normalize(rawText);

    const webOtp = WEB_OTP_RE.exec(normalized);
    if (webOtp) return webOtp[1];

    const cleaned = removeNoise(normalized);
    const hasPromoWithoutStrong = PROMO_TERMS_RE.test(normalized) && !STRONG_PRESENT_RE.test(normalized);

    let match = (hasPromoWithoutStrong ? KW_BEFORE_STRONG_RE : KW_BEFORE_ALL_RE).exec(cleaned);
    if (match) return cleanCode(match[1]);

    match = (hasPromoWithoutStrong ? KW_AFTER_STRONG_RE : KW_AFTER_ALL_RE).exec(cleaned);
    if (match) return cleanCode(match[1]);

    match = ALPHA_OTP_RE.exec(cleaned);
    if (match) {
      const candidate = match[1].toUpperCase();
      if (/\d/.test(candidate) && /[A-Z]/.test(candidate)) return candidate;
    }

    if (normalized.length < 120 && !FALLBACK_BLOCKED_RE.test(normalized)) {
      match = FALLBACK_CODE_RE.exec(cleaned);
      if (match) return match[1];
    }

    return null;
  }

  if (typeof module !== "undefined" && module.exports) {
    module.exports = { extract, normalize };
    return;
  }

  window.KodgirExtractor = { extract, normalize };

  const SAMPLES = {
    saman: "بانک سامان\nخريد\nاعتبارسنجی ایران\nمبلغ 330,000 ريال\nرمز 689014\nزمان اعتبار رمز 21:42:35",
    mellat: "بانک ملت\nرمز پویای شما جهت خرید اینترنتی: ۵۲۹۱۸۴\nمبلغ: ۱,۲۵۰,۰۰۰ ریال\nتاریخ: ۱۴۰۳/۰۹/۲۴\nساعت 18:30",
    blu: "بلوبانک\nکد ورود به حساب کاربری: 741852\nاین کد را در اختیار دیگران قرار ندهید.",
    digikala: "دیجی‌کالا\nکد تاییدیه ورود به دیجی‌کالا: 93847\nمدت اعتبار: 2 دقیقه",
    english: "Your verification code is: 482910\nValid for 2 minutes.",
    google: "G-319420 is your Google verification code.",
    balance: "بانک ملی\nبرداشت مبلغ 500,000 ریال\nمانده 12,450,000 ریال\nساعت 14:22"
  };

  document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll("[data-otp-demo]").forEach(function (root) {
      const textarea = root.querySelector(".demo-textarea");
      const resultBox = root.querySelector(".demo-result");
      const labelEl = root.querySelector(".demo-result-label");
      const codeEl = root.querySelector(".otp-code");
      const copyBtn = root.querySelector(".demo-copy-btn");
      const chips = root.querySelectorAll(".chip[data-sample]");
      const isEn = document.documentElement.lang === "en";

      const txtFound = isEn ? "Extracted code:" : "کد استخراج‌شده:";
      const txtEmpty = isEn ? "No OTP found (noise filtered)" : "کد تایید معتبری یافت نشد (پیام بانکی/عادی فیلتر شد)";
      const txtCopy = isEn ? "Copy" : "کپی";
      const txtCopied = isEn ? "Copied!" : "کپی شد!";

      let currentCode = null;

      function update() {
        currentCode = extract(textarea.value);
        if (currentCode) {
          resultBox.classList.remove("empty");
          labelEl.textContent = txtFound;
          codeEl.textContent = currentCode;
          codeEl.hidden = false;
          if (copyBtn) copyBtn.hidden = false;
        } else {
          resultBox.classList.add("empty");
          labelEl.textContent = txtEmpty;
          codeEl.textContent = "";
          codeEl.hidden = true;
          if (copyBtn) copyBtn.hidden = true;
        }
      }

      chips.forEach(function (chip) {
        chip.addEventListener("click", function () {
          const key = chip.getAttribute("data-sample");
          if (!SAMPLES[key]) return;
          textarea.value = SAMPLES[key];
          chips.forEach(function (c) { c.classList.remove("active"); });
          chip.classList.add("active");
          update();
        });
      });

      textarea.addEventListener("input", function () {
        chips.forEach(function (c) { c.classList.remove("active"); });
        update();
      });

      if (copyBtn) {
        copyBtn.addEventListener("click", function () {
          if (!currentCode) return;
          const done = function () {
            copyBtn.textContent = txtCopied;
            setTimeout(function () { copyBtn.textContent = txtCopy; }, 1400);
          };
          if (navigator.clipboard && navigator.clipboard.writeText) {
            navigator.clipboard.writeText(currentCode).then(done).catch(done);
          } else {
            done();
          }
        });
      }

      update();
    });

    const dlBtn = document.getElementById("apk-download-btn");
    if (dlBtn) {
      const isEn = document.documentElement.lang === "en";
      fetch("https://api.github.com/repos/amir-valizadeh/kodgir/releases/latest")
        .then(function (r) { return r.ok ? r.json() : null; })
        .then(function (rel) {
          if (!rel || !rel.assets || !rel.assets.length) return;
          const apk = rel.assets.find(function (a) { return a.name.endsWith(".apk"); }) || rel.assets[0];
          if (apk && apk.browser_download_url) {
            dlBtn.href = apk.browser_download_url;
            dlBtn.textContent = isEn
              ? "Download APK (" + rel.tag_name + ")"
              : "دانلود مستقیم APK (" + rel.tag_name + ")";
          }
        })
        .catch(function () {});
    }
  });
})();
