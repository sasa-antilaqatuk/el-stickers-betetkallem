# قائمة تجهيز النشر — 1.6.0-rc1

## تم إنجازه
- [x] compileSdk وtargetSdk = 36 وminSdk = 23.
- [x] AGP 8.13.2 وGradle 8.13 وKotlin 2.3.20.
- [x] تحديث إعداد JVM إلى compilerOptions لـJVM 17.
- [x] Edge-to-edge وأيقونات Adaptive وملف متجر 512×512.
- [x] تعطيل Android Auto Backup.
- [x] تفعيل R8 وتقليل الموارد واستهداف ARM 32/64 فقط.
- [x] اختبارات Android Unit Tests نجحت في CI run #85.
- [x] بناء Debug APK وRelease APK وAAB بنجاح.
- [x] فحص وجود مكتبات ARM وعدم وجود مكتبات x86.
- [x] CI تحقق من توقيع APK وAAB.
- [x] توقيع AAB المرفق بمفتاح الرفع الجديد والتحقق من بصمة الشهادة.

## مطلوب قبل النشر العام
- [ ] اختبار تثبيت وترقية التطبيق على هاتف Android فعلي.
- [ ] اختبار إضافة حزمة وإرسال ملصق فعلي في WhatsApp وWhatsApp Business.
- [ ] تأكيد مفتاح الرفع في Play Console، خاصةً عند وجود تطبيق سابق بنفس package ID.
- [ ] تفعيل Play App Signing في Play Console.
- [ ] نشر سياسة الخصوصية على رابط عام ثابت وإضافة وسيلة تواصل رسمية.
- [ ] مراجعة Data Safety وتصنيف المحتوى العمري وStore Listing.
- [ ] إضافة صور شاشة حقيقية للتطبيق.
- [ ] رفع AAB الموقّع إلى مسار اختبار داخلي، ثم اختبار التثبيت من Play قبل النشر العام.

**الحالة:** Release Candidate جاهز تقنيًا للرفع إلى مسار اختبار Play بعد تأكيد إعداد Play App Signing والإفصاحات. لم يُنشر التطبيق على Google Play، ولم يكتمل اختبار WhatsApp على جهاز فعلي.
