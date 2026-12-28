# حافظهٔ پایدار پروژهٔ SilanVPN (Project Context)

این فایل حافظهٔ رسمی پروژه برای تمام به‌روزرسانی‌های آینده است. هر جلسهٔ کاری
قبل از هر تغییری باید این فایل، `AGENTS.md` و `docs/provenance.md` را بخواند.
آخرین به‌روزرسانی: 2026-12-29.

---

## ۱. هویت پروژه

| مورد | مقدار |
|---|---|
| نام نمایشی برنامه | `SilanVPN` |
| مخزن | `https://github.com/Ajalvip/SilanfastVPN` (branch `main`) |
| `applicationId` | `ir.silanvpn.apk` (تأیید شده و برقرار — تغییر نکنید) |
| `namespace` | `app.wayout` (به‌عمد دست‌نخورده؛ با applicationId اشتباه نشود) |
| Fork از | WayOut — مجوز AGPL-3.0-only |
| minSdk / targetSdk / compileSdk | 29 / 35 / 35 |

- راه اندروید نسخهٔ اصلی است؛ راه ویندوز (`windows/`) پروژهٔ جانبی است.
- Attribution بالادست حفظ شود: `LICENSE`، `NOTICE`، `TRADEMARKS.md`،
  `FORKING.md`، سرصفحه‌های SPDX و بلاک provenance در صفحهٔ About. حذف یا
  تضعیف آن‌ها ممنوع است (قانون `AGENTS.md`).
- SilanVPN نام صادقانهٔ فورک است؛ در همهٔ UI، لانچر، اعلان، Quick Settings
  Tile، عنوان پنجره و نام فایل خروجی همین نام استفاده می‌شود و ارجاعات فنی
  و مجوزی WayOut باقی می‌ماند.

## ۲. امضای برنامه (Signing) — حیاتی

- فایل: `SilanVPN-release.keystore` — PKCS12، RSA 2048، اعتبار ۳۰ سال،
  ساخته‌شده 2026-12-26.
- `key alias`: `silanvpn` — گذرواژهٔ store و key یکسان است.
- اثر انگشت SHA-256 گواهی (برای پین کردن و راستی‌آزمایی):
  `D3:CA:89:83:49:E5:C6:52:FA:FD:45:9E:4E:43:26:25:41:B2:36:65:DA:D6:26:75:F1:44:8A:83:93:F3:D9:73`
- مکان‌های ذخیره:
  1. GitHub Actions secrets مخزن: `KEYSTORE_BASE64`، `KEYSTORE_PASSWORD`،
     `KEY_ALIAS`، `KEY_PASSWORD` — workflow هنگام build، keystore را از
     secret دیکد می‌کند و در `app/release.keystore` می‌نویسد.
  2. کپی محلی در sandbox: `/home/z/my-project/upload/SilanVPN-release.keystore`
     و `/home/z/my-project/secrets/SilanVPN-release.keystore` (هر دو یکسان،
     md5 `8e54897492dd92e03b0894dc0ec6a84c`).
  3. گذرواژه‌ها فقط در فایل محلی
     `/home/z/my-project/secrets/keystore_credentials.txt` (chmod 600).
- قانون: مقدار گذرواژه‌ها هرگز در مخزن، لاگ یا پاسخ چت نوشته نمی‌شود.
  گم شدن این keystore یعنی هیچ به‌روزرسانی دیگر روی نسخهٔ نصب‌شدهٔ فعلی
  قابل نصب نیست — بدون تأیید صریح کاربر هرگز حذف/تعویض نشود.
- نکتهٔ ساخت: بدون `app/release.keystore`، بیلد release عمداً unsigned
  می‌ماند و فقط هشدار می‌دهد (رفتار فعلی `app/build.gradle.kts`). برای بیلد
  محلی، keystore را از secrets به `app/release.keystore` کپی و سه متغیر
  محیطی `KEYSTORE_PASSWORD`، `KEY_ALIAS`، `KEY_PASSWORD` را ست کنید.

## ۳. توکن گیت‌هاب

- توکن فعال کاربر در sandbox ذخیره شده است:
  `/home/z/my-project/secrets/github_token.txt` (chmod 600) و همچنین در
  remote کلون محلی (`git remote get-url origin`).
- قانون امنیتی: توکن هرگز داخل مخزن commit نمی‌شود. GitHub توکن‌های leaked
  را خودکار لغو می‌کند و انتشار آن کنترل مخزن را به دیگران می‌دهد. این فایل
  فقط «محل» توکن و رویهٔ تعویض را مستند می‌کند.
- رویهٔ تعویض توکن (وقتی کاربر توکن جدید فرستاد):
  1. `printf 'TOKEN_NEW' > /home/z/my-project/secrets/github_token.txt && chmod 600 ...`
  2. `cd /home/z/my-project/silan-repo && git remote set-url origin "https://TOKEN_NEW@github.com/Ajalvip/SilanfastVPN.git"`
  3. راستی‌آزمایی: `python3 /home/z/my-project/scripts/check_gh_state.py`
- اسکریپت‌ها (`check_gh_state.py`، `set_signing_secrets.py`) همیشه توکن را
  از `secrets/github_token.txt` می‌خوانند، نه از متن خودشان.

## ۴. دارایی‌های اصلی و مسیرهای sandbox

| دارایی | منبع (upload/) | وضعیت در مخزن |
|---|---|---|
| لوگوی مرجع (جدیدترین) | `SilanvpnLogo.png` | داخل مخزن به‌صورت b64 در `app/icon/` (نسخهٔ قدیمی‌تر: `silanvpn-logo.png`) |
| اسپلش | `splashSilanvpn.png`، `silanvpn_splash.mp4` | `app/icon/splash_logo.png.b64.*` — دیکد به `res/drawable-nodpi/splash_logo.png` |
| فونت لاتین (Outfit) | `Outfit.zip` / `Outfit-extracted/*.ttf` | `app/font/outfit_bold.ttf.b64.*`، `outfit_semibold.ttf.b64.*` |
| فونت فارسی (Vazir) | `Vazir-Bold.ttf`، `Vazir-Medium.ttf`، `vazir-font-v16.1.0.zip` | `app/font/vazir_{bold,medium,regular}.ttf.b64.*` |
| پرچم‌ها | — | `app/flags/flags.zip.b64.*` (۲۵۱ WebP، yammadev/flag-icons، MIT) |

- جادهٔ باینری مخزن: فایل‌های باینری به‌صورت chunkهای base64 متنی در مخزن
  می‌روند (push متنی، محدودیت 65536 کاراکتر) و `app/build.gradle.kts` در
  زمان configuration آن‌ها را با **تطبیق دقیق sha256** دیکد می‌کند. برای
  تعویض هر دارایی باینری: chunkهای تازه بسازید، pins مربوطه را در
  `app/build.gradle.kts` به‌روز کنید؛ ابزارهای قبلی: `scripts/make_silan_icons.py`
  (sandbox) و `tools/` مخزن.

## ۵. ثابت‌های برندینگ (دقیقاً حفظ شود)

- متن پایین صفحهٔ اصلی (جایگزین متن قدیمی ایران‌محور):
  `Created by the Silan Studio Team 🦁`
- تنها لینک اجتماعی مجاز در کل برنامه: `https://t.me/SilanVPN`
  (سایر شبکه‌های اجتماعی حذف شده‌اند — اسکن 2026-12-29: هیچ لینک دیگری
  در app/src وجود ندارد).
- کیف‌پول‌های حمایت (حرف‌به‌حرف، بدون هیچ تغییری):
  - Ton 💎: `UQBYoH2jHbLQMeDHdlvaCOSK-RLcO7ISQ-1clNUgumebZuah`
  - Tron 🔥: `TCHSSg5uB7yxJr5fZW5QDNtoZPXRTpCjjM`
  - ETH ⭐: `0x86837B715a824c986Fbf7b4935CA401088D5ECf9`
- فونت‌ها به locale گره خورده‌اند: Outfit برای لاتین، Vazir برای فارسی
  (`L10n.kt` و `res/font/`).

## ۶. نسخه‌گذاری

- نسخهٔ فعلی: `0.9.22-beta` — `baseVersionCode = 44`.
- offset نسخهٔ per-ABI: `arm64-v8a` برابر base+1 و `armeabi-v7a` برابر
  base+2 (هیچ‌گاه یکسان نمی‌شوند).
- قانون bump: در انتشار بعدی، `baseVersionCode` باید از هر دو offset
  انتشار قبلی بالاتر برود (بعد از 44 → 45/46، مقدار بعدی ≥ 47).
- تگ انتشار: `vX.Y.Z-beta`؛ نام فایل‌های خروجی:
  `SilanVPN-v<ver>-<abi>.apk` (arm64-v8a و armeabi-v7a؛ universal و x86
  وجود ندارد — تصمیم کاربر 2026-12-19).
- اسکریپت‌های نگهبان: `scripts/check-version.sh` و `scripts/verify-apk.sh`.

## ۷. ساخت و انتشار

- `android.yml` — «Build SilanVPN»: روی هر push به `main` (مسیرهای اندروید)
  اجرا می‌شود؛ `workflow_dispatch` و `workflow_call(release, version)` هم دارد.
- `build.yml` — هماهنگ‌کنندهٔ انتشار: با `release=true` هر دو پلتفرم را در
  یک release واحد منتشر می‌کند.
- `windows.yml` — ساخت ویندوز، مستقل از اندروید.
- امضا: workflow سه secret گذرواژه را به محیط می‌دهد و `KEYSTORE_BASE64`
  را دیکد می‌کند؛ اگر secretها نباشند انتشار عمودی fail می‌شود (عمدی).
- لینک دانلود کاربر: صفحهٔ Releases مخزن
  (`https://github.com/Ajalvip/SilanfastVPN/releases`).

## ۸. قانون بالا (برای هر تغییر آینده)

- هیچ تغییر عملکردی، ساختاری، منطق اتصال، سرویس، پروتکل، Core، سرور،
  تنظیمات، پرمیشن Manifest، اعلان، قابلیت پس‌زمینه، لایبرری، رفتار دکمهٔ
  اتصال یا صفحهٔ اصلی مجاز نیست؛ فقط برندینگ/متن/دارایی‌ها.
- قبل از هر تغییر، ساختار فعلی بررسی و مستند شود؛ اگر تغییری ممکن است
  قابلیت موجود را آسیب بزند، اول گزارش و تأیید کاربر.
- جادهٔ اتصال برای کاربران ایران حساس است: entry، chain، TUN، heartbeat و
  probing فقط با مدرک و اثبات دستگاه تغییر می‌کنند، هرگز با حدس.
- R8/minify خاموش می‌ماند؛ بسته‌بندی JNI و legacy packaging دست نخورده.

## ۹. وضعیت ثبت‌شده (2026-12-29)

- انجام‌شده و تأییدشده در سورس: نام SilanVPN، footer استودیو، فقط
  Telegram، سه کیف‌پول، فونت‌ها، لوگو، اسپلش سینمایی، پنل Routing و DNS
  (پورت‌شده از upstream)، READMEها (`README.md`, `README.fa.md`,
  `README.ru.md`, `README.zh-CN.md`)، امضای release با keystore استودیو.
- آخرین انتشار: `v0.9.22-beta` — پورت به‌روزرسانی موتور upstream v0.9.20.2 (حالت WARP-only، چیپ پینگ، حذف DNS برای رفع گوگل، فهرست هرگز منتظر نمی‌ماند) با شخصی‌سازی SilanVPN؛ منتشرشده با دو APK امضاشده + SHA256SUMS.txt.
- آخرین دو اجرای «Build SilanVPN»: موفق (2026-12-28).
- باز: آخرین اجرای «Build Windows» failure بوده است (مستقل از اندروید؛
  نیاز به تصمیم کاربر برای رفع یا تعویق دارد).
- GitHub Actions secrets برقرار: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`,
  `KEY_ALIAS`, `KEY_PASSWORD`.

## ۱۰. بوت‌استرپ جلسهٔ بعد

1. `cd /home/z/my-project/silan-repo && git pull` (توکن در remote هست؛
   اگر شکست خورد، رویهٔ تعویض توکن در بخش ۳).
2. `python3 /home/z/my-project/scripts/check_gh_state.py` — وضعیت secrets
   و آخرین buildها.
3. این فایل + `AGENTS.md` + `docs/provenance.md` را بخوان، بعد هر تغییری
   بنplan و فقط مسیر متنی push کن.
4. برای دارایی باینری تازه، بخش ۴ همین فایل.
5. بعد از push به main، ساخت اندروید خودکار شروع می‌شود؛ لینک دانلود از
   Releases.

## ۱۱. آنچه کاربر لازم نیست دوباره بفرستد

همه چیز موجود است: keystore و گذرواژه‌ها، توکن، لوگو، فونت‌ها، اسپلش.
فقط اگر کاربر نسخهٔ تازه‌ای از لوگو یا تصاویر می‌فرستد، باید فایل واقعی
را در چت آپلود کند (متن و لینک کافی نیست). هیچ مورد گمشدهٔ دیگری وجود ندارد.
