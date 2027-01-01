# CalcStudio

آلة حاسبة لأندرويد (7.0 وما فوق) بتصميم مستوحى من iOS، مع مساعد رياضيات.

## الأوضاع
أساسي، علمي، متقدم (إحصاء وأعداد)، تحويل وحدات، ومبرمج، مع سجل للعمليات.

## الذكاء
- **ذكاء محلي:** حلّال مدمج، ونماذج تُنزَّل وتعمل على الهاتف (`app/src/main/assets/models.json`).
- **ذكاء الإنترنت:** Groq أو Gemini أو OpenRouter أو رابط مخصص (HTTPS فقط). يحتاج مفتاح API، ويُخزَّن مشفّراً بـ Android Keystore.

## البناء
JDK 17 وAndroid SDK 36 وGradle 8.9:

    ./gradlew assembleRelease

أو عبر GitHub Actions (`.github/workflows/build.yml`).

## التوقيع
يُقرأ من `keystore.properties` أو من متغيرات البيئة `SIGNING_*`.
لا ترفع مفتاح التوقيع أو كلمات سره إلى مستودع عام.

## الهيكل
- `app/src/main/java/com/calc/app`: الواجهات ومحرك الحساب
- `app/src/main/java/com/calc/app/solver`: الحلّال الرياضي خطوة بخطوة
