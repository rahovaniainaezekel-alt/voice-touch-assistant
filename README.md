# Voice Touch Assistant (Android Kotlin)

Fampiharana Android teratany (Native Kotlin) afaka mikitika ny écran, manatanteraka baiko (scripts/macros), ary mandray feo (Voice Access).

## Fitaovana ampiasaina:
- **Kotlin & Android SDK 34** (Target SDK 34, Min SDK 26)
- **AccessibilityService**: Mikitika écran amin'ny toerana (X, Y) na mikaroka soratra (Text)
- **Overlay WindowManager**: Bokotra kely mitsinkafona eo ambonin'ny fampiharana hafa
- **SpeechRecognizer**: Fandraisana baiko amin'ny feo
- **GitHub Actions**: Famokarana APK ho azy (Cloud CI/CD)

## Ahoana ny fandraisana (téléchargement) ny APK amin'ny finday:
1. Sokafy ity pejy ity amin'ny navigateur finday na fampiharana GitHub.
2. Tsindrio ny tabilao **Actions** eo ambony.
3. Tsindrio ilay workflow farany mitondra ny lohateny hoe **"Build Android APK"**.
4. Eo ambanin'ny fizarana **Artifacts**, tsindrio ny **VoiceTouchAssistant-Debug-APK**.
5. Rehefa tafidina ny rakitra zip dia sokafy ary apetraho (installer) ny `app-debug.apk` ao amin'ny findainao.

## Fampiasana azy rehefa vita install:
1. Sokafy ny fampiharana.
2. Omeo alalana ny **Accessibility** (Paramètres > Accessibilité > Voice Touch Assistant).
3. Omeo alalana ny **Overlay** (Afero eo ambonin'ny fampiharana hafa).
4. Tsindrio ny **"Ampodio ny Bokotra Mitsinkafona"** mba hisehoan'ilay fitaovana kely mitsingevana.
