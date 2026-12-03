# معماری فنی — شکاف نور

## لایهها

| لایه | فایل | مسئولیت |
|---|---|---|
| ورودی | `MainActivity.java` | Activity تمامصفحه، چرخهٔ حیات صدا، دکمهٔ بازگشت |
| هسته | `core/Direction.java` | جهتها و جدول بازتاب آینه |
| هسته | `core/Level.java` | مدل مرحله: نقشهٔ متنی، دیوارها، قطعات، مشخصات قابلگسترش |
| هسته | `core/Levels.java` | ۲۰ مرحلهٔ فصل اول بهعنوان داده (شامل دروازه و آینهٔ متحرک) |
| هسته | `core/BeamTracer.java` | ردیابی پرتو، تقسیم، جلوگیری از حلقه |
| هسته | `core/Session.java` | وضعیت زندهٔ مرحله: زاویهها، جابهجایی، حرکتها، برد |
| ذخیره | `core/ProgressStore.java` | SharedPreferences: پیشرفت، ستارهها، تنظیمات |
| صدا | `audio/SoundManager.java` | PCM تولیدی با AudioTrack، لرزش |
| رابط | `ui/GameView.java` | تمام صفحات، رندر Canvas، لمس، انیمیشن پیروزی |

جریان داده: `Levels → Session → BeamTracer → Session.trace → GameView.onDraw`. رابط هیچگاه مسیر نور را شبیهسازی نمیکند؛ فقط همان پارهخطهای محاسبهشده را رسم میکند (در انیمیشن نهایی نیز از همان لیست استفاده میشود).

## ساخت بدون SDK کامل

محیط توسعه فاقد `android.jar` است؛ `framework.jar` فقط شامل DEX است. بنابراین:

1. کلاسها در برابر استابهای حداقلی در `app/stub/` کامپایل میشوند.
2. `d8` با `--lib /system/framework/framework.jar` آنها را به DEX تبدیل میکند.
3. تنها `build/classes/com/**` وارد DEX میشود؛ استابها وارد APK نمیشوند.
4. منابع توسط `aapt2` با `-I /system/framework/framework-res.apk` لینک میشوند.
5. `apksigner` با کلیدی که **هرگز وارد Git نمیشود** امضا میکند.

**قاعدهٔ بحرانی:** امضای متدهای استابها باید دقیقاً با فریمورک واقعی مطابقت داشته باشد. سه اشتباه امضا (`Canvas.save`, `Paint.setShader`, `AudioTrack.setLoopPoints`) باعث `NoSuchMethodError` و بسته شدن نسخهٔ ۱.۰.۰ شده بود. ابزار `tools/check_dex_refs.py` تمام متدها و فیلدهای اندروید مرجعشده در DEX را با فریمورک دستگاه مقایسه میکند و باید قبل از هر انتشار `missing: 0` بدهد.

## تست

- `tools/test.sh` — موتور و مراحل را بدون اندروید اجرا میکند (جستجوی کامل ترکیبها برای تأیید قابلیت حل).
- `tools/preview.sh` — همان `GameView` را با شیم Java2D (`preview/shim/`) اجرا میکند، لمس/کشیدن/ذخیره/انیمیشن را تست میکند و تصاویر واقعی رندر میسازد.
- `tools/check_dex_refs.py` — سازگاری DEX با فریمورک.

## گسترش مراحل آینده

برای مرحلهٔ جدید فقط یک `Level.builder(...)` به `Levels.java` اضافه میشود (اکنون ۲۰ مرحله در ۵ فصل). فیلدهای اختیاری `chapter`، `difficulty`، `mapPosition`، `verifiedMinMoves`، `verifiedSolution` و `tutorial` از قبل در مدل وجود دارند. موتور، ذخیره و رابط نیازی به تغییر ندارند. نقشهٔ راه مکانیکهای آینده در `docs/LEVEL_DESIGN.md` ثبت شده و فعلاً پیادهسازی نشدهاند.
