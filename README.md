# الاستيكرز بتتكلم — Android 1.6.0-rc1

تطبيق Android أصلي مبني بـ Kotlin وJetpack Compose. معرّف التطبيق: `com.sasa.stickersbetetkallem`.

## آخر إصدار بناء
- الإصدار: **1.6.0-rc1** (versionCode 11).
- اختبارات Android Unit Tests وبناء APK وAAB وفحوص المعماريات والتوقيع نجحت في [GitHub Actions run #85](https://github.com/sasa-antilaqatuk/el-stickers-betetkallem/actions/runs/50414610183).
- compileSdk وtargetSdk = 36، وminSdk = 23.
- نسخة ARM 32-bit و64-bit مع R8 وتقليل الموارد.

## المزايا الحالية
- مكتبة إفيهات مصرية ومفضلة وبحث.
- إنشاء ملصقات WebP ثابتة وتجميعها في حزم.
- إزالة خلفية الأشخاص تلقائيًا على الجهاز، دون رفع الصور.
- ممحاة يدوية، معاينة شفافية، حساسية حواف، تراجع وإطار أبيض.
- إدارة الحزم وتجهيزها للإضافة إلى WhatsApp وWhatsApp Business.

**القيود:** العزل الذكي مخصص للأشخاص وليس لكل الأشياء والحيوانات. الإصدار الحالي يدعم الملصقات الثابتة فقط، ولا يشمل الصوت أو الملصقات المتحركة أو المزامنة السحابية.

## ملفات مهمة
- [سياسة الخصوصية العربية](PRIVACY_POLICY_AR.md)
- [Privacy Policy (English)](PRIVACY_POLICY_EN.md)
- [إرشاد Data Safety](PLAY_CONSOLE_DATA_SAFETY_AR.md)
- [مسودة صفحة المتجر](PLAY_STORE_LISTING_AR.md)
- [قائمة تجهيز النشر](RELEASE_CHECKLIST_AR.md)

## البناء
يتطلب JDK 17 وAndroid SDK Platform 36 وBuild Tools 36.0.0 وGradle 8.13.
من مجلد المشروع:
```bash
gradle --no-daemon testDebugUnitTest
gradle --no-daemon assembleDebug assembleRelease bundleRelease
```

حزمة التسليم تحتوي AAB أُعيد توقيعه بمفتاح الرفع `sasa-upload` خارج CI. مفتاح الرفع وكلمة مروره لا يُحفظان داخل المستودع. يجب تأكيد المفتاح في Play Console واستخدام Play App Signing قبل النشر. لا يعني نجاح CI أن التطبيق تم نشره أو اختباره على هاتف حقيقي.
