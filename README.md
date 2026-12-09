# Lost Kingdoms - Android (Kotlin + libGDX)

## المتطلبات

يتطلب المشروع Android Studio حديثاً مع JDK 17 وAndroid SDK يحتوي على API 34. يحتاج أول بناء إلى اتصال بالإنترنت لتحميل Gradle وlibGDX.

## Gradle Wrapper والاختبارات

ملفات `gradlew` و`gradle/wrapper/gradle-wrapper.jar` موجودة في المشروع. لتشغيل اختبارات المنطق استخدم:

```bash
./gradlew :core:test
```

تم تشغيل `GeometryTest` و`SaveFormatTest` و`SaveStateTest` بنجاح في مراجعة 2026-12-09. لم يُنفذ بناء APK في بيئة المراجعة لأنها لا تحتوي Android SDK.

## البناء على GitHub Actions

يوجد Workflow في `.github/workflows/build-apk.yml`. بعد رفع المشروع إلى GitHub، شغّله من تبويب **Actions** عبر **Build Lost Kingdoms APK** ثم **Run workflow**. يعمل أيضاً تلقائياً عند الدفع إلى فرعي `main` أو `master`.

يشغّل Workflow اختبارات `core`، يثبت Android SDK API 34، ويبني `android-debug.apk`. إذا كان المستودع يحتوي ملف ZIP بدلاً من مجلد المشروع، يفك Workflow ملفات `LostKingdomsAndroid-review*.zip` تلقائياً. بعد النجاح نزّل APK من قسم **Artifacts** تحت الاسم `lost-kingdoms-debug-apk`.

## البناء

اضبط `ANDROID_HOME` أو `ANDROID_SDK_ROOT` على مسار Android SDK، ثم شغّل:

```bash
./gradlew :android:assembleDebug
```

ينتج الملف في `android/build/outputs/apk/debug/android-debug.apk`.

## توقيع Release

لا تُضمّن كلمات مرور التوقيع أو ملف keystore في المستودع. يمنع `.gitignore` ملفات `keystore.properties` و`*.jks` وملفات البناء من الإضافة إلى Git.

احتفظ بملف الخصائص والـkeystore في مسار خاص خارج المشروع، ثم عرّف مسار الخصائص قبل بناء Release:

```bash
export LOST_KINGDOMS_KEYSTORE_PROPERTIES=/secure/path/keystore.properties
./gradlew :android:assembleRelease
```

يفحص البناء ملف الخصائص، ووجود ملف keystore، ونوعه، وبياناته المطلوبة قبل مهام `assembleRelease` و`packageRelease` و`bundleRelease`. يفشل البناء برسالة واضحة إذا كان التوقيع مفقوداً أو غير صالح. لا يستخدم إعداد Release مفتاح Debug ولا يسمح بإنشاء Release أو AAB غير موقع بصمت. حافظ على ملف keystore نفسه إذا استُخدم في إصدار منشور؛ لا تنشئ مفتاحاً جديداً لأن ذلك يمنع تحديث التطبيق المنشور.

## حالة اللعبة

تستخدم اللعبة نفس العالم والشخصيات والموارد والحركة والمهام. تم توحيد تخطيط زرَي التفاعل والقفز بين الرسم وفحص اللمس، مع تحويل إحداثيات Android من أعلى الشاشة إلى إحداثيات HUD من أسفلها. يتغير حجم موضع الزرين ضمن نطاق محدود ليتطابقا على أحجام الشاشات المختلفة.

يتحقق نظام الحفظ من الإصدار والموقع والمخزون والموارد والمهام قبل تطبيق الحالة. صيغة الحفظ الجديدة هي الإصدار 3 وتلزمها بصمة SHA-256. تبقى صيغة الإصدار 2 القديمة قابلة للقراءة، سواء احتوت بصمة أو لم تحتوها. لذلك لا يؤدي حذف البصمة من حفظ الإصدار 3 إلى قبوله كحفظ قديم. SHA-256 هنا checksum لكشف التلف غير المقصود، وليست توقيعاً أو حماية تشفيرية من تعديل متعمد؛ لا يُخزّن النظام سراً للتحقق من مصدر الحفظ.

إذا لم يوجد `Cairo-Bold.ttf` في `android/src/main/assets/fonts/`، يستخدم التطبيق خط النظام العربي عبر `StaticLayout` لتشكيل الحروف ودعم الاتجاه من اليمين إلى اليسار.

## الاختبار اليدوي المطلوب

بعد بناء APK وتثبيته، اختبر القفز والتفاعل مع عصا الحركة وتدوير الكاميرا في الوقت نفسه. تحقق من اصطدام كايل بالأشجار والصخور والبيوت وليرا ومن حدود الماء والجسر. اجمع مورداً، أغلق اللعبة، ثم افتحها وتحقق من الموقع والمخزون وضربات المورد وتقدم المهمة. اختبر أيضاً النص العربي المختلط بالأرقام.
