# كوتي توتي — تعليمات التحديث والتوقيع

## ١) مفتاح التوقيع (أهم حاجة)

- الملفات: `keystore.properties` + `keystore/koty-toty-release.jks`.
- احفظهم في مكان آمن (نسخة على جهازك + نسخة على فلاشة أو تخزين سحابي خاص).
- متحطّهمش على ريبو GitHub عام، ولا تشاركهم مع حد.
- كل نسخة جديدة لازم تتوقّع بنفس المفتاح. لو المفتاح ضاع، مش هتقدر تنزّل تحديث على النسخ المسطّبة، وهيتطلب إلغاء تسطيب.

## ٢) كل مرة تعمل نسخة جديدة

1. افتح `app/build.gradle.kts` وزوّد `versionCode` بمقدار ١ (٢ ← ٣ ← ٤…). `versionName` خليه بالشكل `1.2`, `1.3`…
2. ابنِ النسخة:
   ```bash
   ./gradlew assembleRelease
   ```
3. الملف بيتنشأ في `app/build/outputs/apk/release/app-release.apk`. غيّر اسمه لـ`koty-toty.apk`.
4. اعمل ملف `version.json` جمبه فيه:
   ```json
   { "versionCode": 3, "versionName": "1.2" }
   ```
   الـ`versionCode` لازم يطابق اللي في `build.gradle.kts`.
5. على GitHub: افتح الريبو `mokatroymonk-wq/koty-tooty` ← **Releases** ← **Draft a new release**.
6. اختار **Choose a tag** واكتب نفس رقم النسخة بالشكل `v1.2`، وبعدها **Create new tag**.
7. ارفع الملفين كـAssets: `koty-toty.apk` و`version.json`.
8. اكتب عنوان النسخة، وبعدها **Publish release**.
9. خلاص. أي حد عنده نسخة قديمة، أول ما يفتح التطبيق (أو يدوس «تحقق من التحديث» في الإعدادات) هيشوف رسالة النسخة الجديدة وينزّلها ويضغط «تحديث».

## ٣) ملاحظات

- التطبيق بيفحص `https://api.github.com/repos/mokatroymonk-wq/koty-tooty/releases/latest` مرة كل ٢٤ ساعة عند الفتح.
- الريبو العام: https://github.com/mokatroymonk-wq/koty-tooty (الفرع `main`).
- الفحص والتنزيل بس هما اللي بيستخدموا الإنترنت. كل الأذكار والأرقام شغالة أوفلاين.
- أندرويد هيسأل المستخدم يسمح بـ«تثبيت تطبيقات غير معروفة» لكوتي توتي أول مرة بس.
- تثبيت صامت من غير موافقة المستخدم ممنوع من أندرويد خارج Google Play، فشاشة التثبيت هتظهر والمستخدم يدوس «تحديث».
