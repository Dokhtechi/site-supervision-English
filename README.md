# SiteEng — Resident & Site Supervision Engineer English Trainer (V.1.0)

**Creator / سازنده:** محمد عظیمی (Mohammad Azimi)  
**Version / نسخه:** V.1.0  
**Architecture / معماری:** 100% Offline-First Android App (Kotlin + Jetpack Compose + Material 3 + Room + DataStore + Optional Online Firebase AI Logic)

---

## معرفی برنامه (فارسی)

**SiteEng** یک اپلیکیشن تخصصی و کاملاً **آفلاین** برای مهندسان ناظر و مقیم عمرانی است که قصد فعالیت در پروژه‌های بین‌المللی را دارند. تمامی پایگاه‌های داده زیر به‌صورت کامل داخل اپلیکیشن ذخیره شده‌اند و بدون نیاز به اینترنت اجرا می‌شوند:

- **دوره کامل ۱ ساله (۱۲ ماه / ۴۸ درس):** بیش از ۳۰۰ لغت تخصصی با تلفظ، معنای فارسی، جملات ترکیبی + بیش از ۲۰۰ جمله کلیدی کارگاهی و فلش‌کارت.
- **۵۴ صورتجلسه کامل هفتگی (Weekly MoMs):** نمونه واقعی صورتجلسات ۵۴ هفته یک سال کامل کارگاه به زبان اصلی.
- **شبیه‌ساز مذاکره با پیمانکار (۸ سناریوی چندمرحله‌ای):** تمرین واکنش حرفه‌ای و قاطع در برابر فشار پیمانکار (بتن‌ریزی بدون تاییدیه، ادعای EOT، تعویض مصالح، ایمنی HSE، نواقص کیفی و ...).
- **آزمایشگاه رسیدگی به صورت‌وضعیت (IPC Audit Lab):** ۴ پرونده عملی بررسی BOQ و کسورات + ۲۴ عبارت قرمز مشاور (Consultant Red-Pen Phrases).
- **نامه‌ساز هوشمند کارگاهی (Smart Letter Builder):** ۶ قالب نامه رسمی (NCR، دستور کار SI، اخطار تاخیر، صورت‌وضعیت و ...) با ۳ سطح لحن (همکارانه، قاطع قراردادی، رسمی FIDIC).
- **دیکشنری تخصصی آفلاین (۲۸۰۰+ واژه):** انتخاب هر کلمه در کل برنامه و مشاهده ترجمه فوری فارسی، کپی و اشتراک‌گذاری بدون نیاز به اینترنت.
- **پخش صوتی آفلاین با صدای طبیعی مردانه (US/UK).**

---

## راهنمای گام‌به‌گام انتشار در GitHub و ساخت خودکار APK و AAB

این مخزن به **GitHub Actions** مجهز است. پس از پوش کردن کد روی گیت‌هاب، به‌صورت خودکار تست‌ها اجرا شده و فایل‌های امضاشده **APK** (برای نصب مستقیم روی گوشی) و **AAB** (برای انتشار در گوگل پلی) ساخته می‌شوند.

### گام ۱: آپلود (Push) پروژه روی GitHub

در ترمینال داخل پوشه پروژه دستورات زیر را اجرا کنید:

```bash
git init
git add .
git commit -m "Initial commit: SiteEng V.1.0 production release"
git branch -M main
git remote add origin https://github.com/<YOUR_USERNAME>/<YOUR_REPO>.git
git push -u origin main
```

### گام ۲: ساخت کلید امضای انتشار (Release Keystore)

> **مهم:** فایل `.jks` کلید اختصاصی اپلیکیشن شماست. هرگز آن را داخل مخزن GitHub آپلود نکنید (در `.gitignore` مسدود شده است) و یک نسخه پشتیبان امن از آن نزد خود نگه دارید.

در ترمینال (لینوکس، مک یا ویندوز) دستور زیر را اجرا کنید:

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -storetype PKCS12 \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -alias upload
```

سپس رمز Keystore و مشخصات خود را وارد کنید.

### گام ۳: تبدیل فایل Keystore به متن Base64

- **در Linux یا macOS:**
  ```bash
  base64 -w 0 my-upload-key.jks > keystore.base64.txt
  # در macOS اگر -w 0 خطا داد از دستور زیر استفاده کنید:
  base64 -i my-upload-key.jks | tr -d '\n' > keystore.base64.txt
  ```

- **در Windows (PowerShell):**
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks")) | Out-File -Encoding ascii keystore.base64.txt
  ```

محتوای فایل `keystore.base64.txt` را کپی کرده و سپس فایل موقت `keystore.base64.txt` را پاک کنید.

### گام ۴: ثبت کلیدها در GitHub Secrets

در صفحه مخزن خود در GitHub به مسیر زیر بروید:  
**Settings → Secrets and variables → Actions → New repository secret**

و ۴ کلید زیر را دقیقاً با همین نام‌ها تعریف کنید:

| Secret Name | مقدار (Value) |
|---|---|
| `SIGNING_KEYSTORE_BASE64` | کل متن Base64 که در گام ۳ کپی کردید |
| `KEYSTORE_PASSWORD` | رمز عبور Keystore که در گام ۲ انتخاب کردید |
| `KEY_ALIAS` | نام Alias کلید (پیش‌فرض: `upload`) |
| `KEY_PASSWORD` | رمز عبور کلید (معمولاً برابر با `KEYSTORE_PASSWORD`) |

> **نکته:** حتی اگر در اولین پوش هنوز Secrets را اضافه نکرده باشید، GitHub Actions با یک کلید موقت آزمایشی خروجی APK و AAB می‌سازد تا بتوانید برنامه را تست کنید؛ اما برای انتشار رسمی و آپدیت‌های بعدی حتماً ۴ Secret بالا را ثبت کنید.

### گام ۵: اجرای ساخت خودکار و دانلود APK / AAB

ساخت نسخه Release به ۳ روش اجرا می‌شود:
1. **پوش روی شاخه `main`:** هر بار کدی پوش کنید، بیلد خودکار اجرا می‌شود.
2. **اجرای دستی:** در گیت‌هاب به تب **Actions** بروید، گزینه **Android Release Build (APK & AAB)** را انتخاب کنید و دکمه **Run workflow** را بزنید.
3. **ساخت Release رسمی با Tag:** اگر تگ نسخه بسازید، علاوه بر Artifactها، یک صفحه **GitHub Release** خودکار همراه با فایل‌های APK و AAB منتشر می‌شود:
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```

### گام ۶: دانلود و نصب فایل خروجی

1. به تب **Actions** بروید و روی آخرین بیلد موفق کلیک کنید.
2. در بخش **Artifacts** فایل‌های زیر آماده دانلود هستند:
   - `SiteEng-release-apk` → فایل `SiteEng-release.apk` برای نصب مستقیم روی گوشی اندروید.
   - `SiteEng-release-aab` → فایل `SiteEng-release.aab` برای آپلود در Google Play Console.
   - `SiteEng-r8-mapping` → فایل `mapping.txt` جهت رمزگشایی گزارش‌های خطا در Google Play.

---

## English Guide — GitHub Actions Release CI/CD

### Overview
**SiteEng** is a 100% offline-first Android app built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, and optional online Firebase AI Logic tutoring. All 14 bundled JSON knowledge bases (`app/src/main/assets/`) are validated on every CI run via `OfflineAssetsValidationTest`, and Release builds are R8-minified and resource-shrunk.

### 1. Push Project to GitHub

```bash
git init
git add .
git commit -m "Initial commit: SiteEng V.1.0"
git branch -M main
git remote add origin https://github.com/<YOUR_USERNAME>/<YOUR_REPO>.git
git push -u origin main
```

### 2. Generate Your Android Release Keystore

Run the following command locally (never commit the `.jks` file to Git):

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -storetype PKCS12 \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -alias upload
```

Encode the keystore to a single-line Base64 string:

- **Linux:** `base64 -w 0 my-upload-key.jks`
- **macOS:** `base64 -i my-upload-key.jks | tr -d '\n'`
- **Windows (PowerShell):** `[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks"))`

### 3. Configure GitHub Repository Secrets

Go to **Repository → Settings → Secrets and variables → Actions → New repository secret** and add:

- `SIGNING_KEYSTORE_BASE64`: Base64-encoded contents of `my-upload-key.jks`
- `KEYSTORE_PASSWORD`: Your keystore password
- `KEY_ALIAS`: Your key alias (recommended: `upload`)
- `KEY_PASSWORD`: Your key password (same as `KEYSTORE_PASSWORD` for PKCS12)

*(No third-party API keys are required to build or run offline features. Online AI tutoring uses Firebase AI Logic + App Check if `app/google-services.json` is configured, and degrades cleanly to 100% Offline Mode otherwise.)*

### 4. Build, Sign & Publish

The workflow in `.github/workflows/android-release.yml` automatically:
1. Sets up **JDK 21** and caches Gradle dependencies.
2. Runs `./gradlew testDebugUnitTest` (validating all 14 offline JSON assets, TTS/selection helpers, and app resources).
3. Decodes your keystore from GitHub Secrets (or generates a temporary CI preview key if secrets are not yet set).
4. Builds R8-optimized signed Release **APK** (`assembleRelease`) and **AAB** (`bundleRelease`).
5. Uploads `SiteEng-release.apk`, `SiteEng-release.aab`, and `mapping.txt` as workflow artifacts.
6. Automatically publishes a **GitHub Release** with both binaries attached whenever you push a version tag (`git tag v1.0.0 && git push origin v1.0.0`).

### 5. Local Verification Commands

```bash
# Run unit tests (including all 14 offline JSON asset integrity checks)
./gradlew testDebugUnitTest

# Build Release APK and AAB locally (with signing env vars set)
KEYSTORE_PATH=./my-upload-key.jks STORE_PASSWORD=*** KEY_PASSWORD=*** ./gradlew assembleRelease bundleRelease
```
