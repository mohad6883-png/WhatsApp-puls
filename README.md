# WhatsApp Plus

مشروع تطبيق مراسلة مستقل لأندرويد، وليس تطبيقاً رسمياً تابعاً لـ WhatsApp أو Meta.

## ما تم تجهيزه
- إضافة Firebase Authentication وCloud Firestore وStorage وCloud Messaging للمشروع.
- شاشة تسجيل دخول برقم الهاتف ورمز SMS باستخدام Firebase Phone Auth.
- حفظ ملف المستخدم الأساسي في Firestore بعد نجاح تسجيل الدخول.
- إظهار شارة المدير عند وجود Firebase custom claim باسم `admin=true`.
- قواعد أولية لحماية ملفات المستخدمين والمحادثات والوسائط والبلاغات.

## إعداد Firebase المطلوب
1. افتح Firebase Console وأنشئ مشروعاً أو اختر مشروعك.
2. سجّل تطبيق Android بالمعرّف `com.whatsappplus`.
3. نزّل `google-services.json` وضعه داخل مجلد `app/` في المستودع.
4. من Authentication فعّل Phone sign-in واضبط سياسة الدول والأرقام التجريبية.
5. أنشئ Firestore Database وانشر قواعد `firestore.rules`.
6. فعّل Storage وانشر قواعد `storage.rules`.
7. فعّل Firebase Cloud Messaging.
8. بعد إضافة ملف Firebase، شغّل GitHub Actions لبناء APK.

## صلاحيات المدير والخصوصية
تُمنح صلاحية المدير من خادم موثوق باستخدام Firebase Admin SDK وCustom Claims فقط، ولا يمكن للتطبيق منح نفسه هذه الصلاحية. المدير يستطيع إدارة الحسابات والبلاغات وفق صلاحيات الخادم، ولا يحصل على صلاحية قراءة الرسائل الخاصة سراً.

## التواصل مع مستخدمي WhatsApp
يمكن للتطبيق مراسلة مستخدميه المسجلين. مراسلة أرقام خارج التطبيق تتطلب تكاملاً منفصلاً مع WhatsApp Business Platform الرسمي وموافقة Meta والتزام قواعد الموافقة والقوالب؛ ولا تتيح قراءة محادثات واتساب الشخصية.
