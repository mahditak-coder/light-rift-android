# ساخت و اجرای مجدد — شکاف نور

## پیشنیازهای موجود در محیط

`javac`/`java` 21، `aapt2` 2.20، `d8` 9.2.4، `apksigner`، `keytool`، `zip`، `python3`.
فریمورک اندروید دستگاه: `/system/framework/framework-res.apk` (منابع) و `/system/framework/framework.jar` (کلاسها). نیازی به Gradle، SDK کامل یا اینترنت نیست.

## ساخت APK

```bash
cd "/data/data/com.termux/files/home/AI-Factory/projects/شکاف نور"
python3 tools/make_icon.py   # اختیاری: نمادها قبلاً ساخته شدهاند
bash app/build.sh
```

مراحل داخل `app/build.sh`:

1. `aapt2 compile --dir app/res` → منابع باینری
2. `aapt2 link` با `-I /system/framework/framework-res.apk` → مانیفست باینری و `R.java`
3. `javac` با استابهای سبک موجود در `app/stub` (فقط برای کامپایل؛ وارد APK نمیشوند)
4. `d8` با `--lib /system/framework/framework.jar` → `classes.dex`
5. `zip` کردن `classes.dex` در APK
6. `apksigner sign` با کلید ذخیرهشده در `app/keystore/lightrift.jks`
7. `apksigner verify`، `aapt2 dump badging` و کپی به `output/` و `/sdcard/Download/`

نسخهٔ بعدی: `android:versionCode` و `android:versionName` را در `app/AndroidManifest.xml` افزایش دهید، سپس `VERSION` در `app/build.sh` را بروزرسانی کنید.

## تستها

```bash
bash tools/test.sh      # ۲۸ تست موتور و مراحل
bash tools/preview.sh   # ۸ تست لمس/ذخیره + ۱۰ تصویر رندر
```

## نصب

APK امضاشده در مسیرهای زیر است:

- `output/LightRift-v1.1.0.apk`
- `/sdcard/Download/شکاف-نور-v1.1.0.apk`

بررسی حیاتی پس از هر ساخت (باید ۰ خطا بدهد):

```bash
python3 tools/check_dex_refs.py output/LightRift-v1.1.0.apk
```

این ابزار تمام متدها و فیلدهای اندروید مورد اشارهٔ DEX را با فریمورک واقعی دستگاه مقایسه میکند و از تکرار خطای `NoSuchMethodError` جلوگیری میکند.

از طریق File Manager گوشی نصب کنید (-Agent اجازهٔ `pm install` ندارد). حداقل اندروید ۵.۰ (API 21).

## نکتهٔ معماری

چون SDK اندروید کامل در محیط موجود نبود، کلاسها در برابر استابهای حداقلی کامپایل میشوند و سپس `d8` آنها را با فریمورک واقعی پیوند میدهد. به همین دلیل استابها نباید وارد DEX شوند؛ `build.sh` فقط `build/classes/com/**` را dex میکند و این موضوع در تستها بررسی شده است.
