(function () {
  "use strict";

  const TIMESTAMP_RE = /(?<!\d)\d{1,2}:\d{2}(?::\d{2})?(?!\d)/g;
  const DATE_RE = /(?<!\d)(?:\d{4}[/\-.]\d{1,2}[/\-.]\d{1,2}|\d{1,2}[/\-.]\d{1,2}[/\-.]\d{2,4})(?!\d)/g;
  const CARD_MASKED_RE = /(?<!\d)\d{4}[\s\-]?[\d*]{2,8}[\s\-]?\d{4}(?!\d)/g;
  const CARD_FULL_RE = /(?<!\d)\d{16}(?!\d)/g;
  const DURATION_RE = /(?<!\d)\d{1,3}\s*(?:ثانیه|دقیقه|seconds?|minutes?|mins?)(?![\p{L}\p{N}])/giu;
  const PHONE_IRAN_RE = /(?<!\d)(?:\+98|0098|98|0)9(?:[\s\-]?\d){7,9}(?!\d)/g;
  const PHONE_INTL_98_RE = /(?<!\d)\+98(?:[\s\-]?\d){8,10}(?!\d)/g;
  const CURRENCY_SUFFIX_RE = /[+-]?\d[\d,،٬.]*[ \t\u00A0]*(?:ریال|تومان|تومن|rial|irr|toman)(?![\p{L}\p{N}])/giu;
  const CURRENCY_PREFIX_RE = /(?<![\p{L}\p{N}])(?:مبلغ|مانده|موجودی|ریال|تومان|تومن|amount|balance)(?![\p{L}\p{N}])[ \t\u00A0]*[:：-]?[ \t\u00A0]*[+-]?\d[\d,،٬.]*(?:[ \t\u00A0]*(?:ریال|تومان|تومن|rial|irr|toman)(?![\p{L}\p{N}]))?/giu;
  const THOUSAND_SEP_RE = /(?<!\d)\d{1,3}(?:[,،٬.]\d{3})+(?!\d)/g;

  const KEYWORDS =
    "(?:رمز دوم پویا|رمز یکبار مصرف|رمز یکبارمصرف|رمز اینترنتی|کد یکبار مصرف|کد یکبارمصرف|" +
    "کد تاییدیه|کد امنیتی|کد فعال سازی|کد فعالسازی|رمز پویا|رمز دوم|" +
    "کد ورود|کد تایید|کد احراز|شناسه ورود|" +
    "verification code|security code|login code|verification|passcode|password|code|otp|pin|رمز|کد)";

  const BOUNDED_KEYWORD = "(?<![\\p{L}\\p{N}])" + KEYWORDS + "(?![\\p{L}\\p{N}])";

  const KEYWORD_BEFORE_CODE_RE = new RegExp(
    BOUNDED_KEYWORD +
      "(?:[\\s:：–—=-]+(?:شما|موقت|به|در|برای|اپلیکیشن|بانک|بلو|اسنپ|تپسی|دیجی[\\s\u200c]*کالا|is|number|for|to|G)){0,3}[\\s:：–—=-]+(?:G-)?(?<!\\d)(\\d{4,8})(?!\\d)",
    "iu"
  );

  const CODE_BEFORE_KEYWORD_RE = new RegExp(
    "(?<![\\p{L}\\p{N}\\d])(?:G-)?(\\d{4,8})(?!\\d)[\\s:：–—=-]+(?:is\\s+(?:your\\s+)?(?:[\\p{L}]+\\s+)?)?" +
      BOUNDED_KEYWORD,
    "iu"
  );

  const FALLBACK_BANKING_RE =
    /(?<![\p{L}\p{N}])(?:ریال|تومان|تومن|مانده|مبلغ|موجودی|برداشت|واریز|حساب|کارت|تراکنش|بانکداری|بانک|rial|irr|toman|balance|amount|debit|credit|usd|eur)(?![\p{L}\p{N}])/iu;

  const FALLBACK_CODE_RE = /(?<!\d)(\d{4,6})(?!\d)/;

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
      .replace(CARD_MASKED_RE, " ")
      .replace(CARD_FULL_RE, " ")
      .replace(DURATION_RE, " ")
      .replace(PHONE_IRAN_RE, " ")
      .replace(PHONE_INTL_98_RE, " ")
      .replace(CURRENCY_SUFFIX_RE, " ")
      .replace(CURRENCY_PREFIX_RE, " ")
      .replace(THOUSAND_SEP_RE, " ");
  }

  function extract(rawText) {
    if (!rawText || !rawText.trim()) return null;
    const normalized = normalize(rawText);
    const cleaned = removeNoise(normalized);

    let match = KEYWORD_BEFORE_CODE_RE.exec(cleaned);
    if (match) return match[1];

    match = CODE_BEFORE_KEYWORD_RE.exec(cleaned);
    if (match) return match[1];

    if (normalized.length < 120 && !FALLBACK_BANKING_RE.test(normalized)) {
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
    mellat: "بانک ملت\nرمز پویا: ۵۲۹۱۸۴\nمبلغ: ۱,۲۵۰,۰۰۰ ریال\nتاریخ: ۱۴۰۳/۰۹/۲۴\nساعت 18:30",
    blu: "بلوبانک\nکد ورود شما: 741852\nاین کد را در اختیار دیگران قرار ندهید.",
    digikala: "دیجی‌کالا\nکد تایید ورود به دیجی‌کالا: 93847\nمدت اعتبار: 2 دقیقه",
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
