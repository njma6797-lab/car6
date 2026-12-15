# Callix — Call. Video. Protect.

تطبيق مراسلة ومكالمات مشفرة (Android Kotlin + Jetpack Compose) مع نسخة ويب كاملة جاهزة للرفع على **GitHub Pages** (`/web`) ومربوطة بنفس الحساب عبر **Firebase Authentication & Firestore**.

## 1. بناء وتثبيت ملف APK مباشرة من GitHub (بدون Google Play)
1. ارفع المشروع على مستودع GitHub.
2. سيعمل مسار **GitHub Actions** (`.github/workflows/build-apk.yml`) تلقائياً باستخدام أحدث حزم Node 24 (`checkout@v6`, `setup-java@v5`, `setup-gradle@v6`, `upload-artifact@v7`) وأمر `gradle :app:assembleDebug`.
3. لتحميل الـ APK وتثبيته على هاتفك مباشرة:
   - افتح تبويب **Releases** في المستودع وحمّل `Callix-callix-build-*.apk` مباشرة.
   - أو من تبويب **Actions** > **Artifacts** > `callix-debug-apk`.
4. إذا رفعت الكود بدون `app/google-services.json` فسيعمل البناء والتطبيق محلياً بدون أي أخطاء أو تعطل.

## 2. رفع نسخة الويب على GitHub Pages تلقائياً
1. ادخل إلى إعدادات المستودع على GitHub: **Settings > Pages**.
2. تحت **Build and deployment > Source** اختر **GitHub Actions** (تم تجهيز `.github/workflows/deploy-pages.yml` لنشر مجلد `/web` تلقائياً عند كل رفع).
3. عدّل ملف `web/js/config.js` وأضف `apiKey` و `appId` و `vapidKey` الخاصة بتطبيق الويب من Firebase Console.

## 3. تفعيل Google Sign-In و FCM في Firebase Console
1. افتح [Firebase Console](https://console.firebase.google.com) واختر المشروع `gen-lang-client-0934641047`.
2. من **Authentication > Sign-in method**: فعّل **Google** (أضف نطاق موقعك على GitHub Pages في **Authorized domains**)، ويمكنك أيضاً تفعيل **Phone** و **Email/Password**.
3. من **Project Settings > General > Your apps**: أضف **Web App** وانسخ القيم إلى `web/js/config.js`.
4. من **Project Settings > Cloud Messaging > Web configuration**: أنشئ **Web Push certificate (VAPID key)** وضعه في `FIREBASE_CONFIG.vapidKey`.
5. انسخ `firestore.rules` أو انشرها عبر Firebase CLI لربط المزامنة اللحظية بين الأندرويد والويب.
