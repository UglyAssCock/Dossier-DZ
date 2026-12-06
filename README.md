# DOSSIER DZ — دليل الملفات الإدارية في الجزائر

**DOSSIER DZ** (`com.dossierdz.app`) is an offline-first, trilingual (**Arabic RTL**, **French**, **English**) Android guide for preparing Algerian administrative dossiers with interactive document checklists.

> **Disclaimer / إخلاء مسؤولية / Avertissement**
> DOSSIER DZ is an independent citizen guide and is **not affiliated with, endorsed by, or representative of the Algerian government**. Always verify requirements on official `.dz` / `.gov.dz` portals.

## Key Features
- **10 Offline Starter Dossiers** (`app/src/main/assets/dossiers.json`):
  1. Biometric Passport (`جواز السفر البيومتري`)
  2. CNIBE Biometric National ID (`بطاقة التعريف الوطنية البيومترية`)
  3. Biometric Driving License (`رخصة السياقة البيومترية`)
  4. Special Birth Certificate 12S (`شهادة الميلاد الخاصة 12خ`)
  5. Civil Marriage Dossier (`ملف عقد الزواج المدني`)
  6. Criminal Record / Casier Judiciaire n°3 (`صحيفة السوابق العدلية رقم 3`)
  7. T@SDIK Foreign Affairs Legalization (`التصديق بوزارة الشؤون الخارجية T@SDIK`)
  8. Residence Certificate (`بطاقة الإقامة`)
  9. University Enrollment PROGRES (`التسجيل الجامعي PROGRES`)
  10. CNAS Chifa Health Card (`بطاقة الشفاء CNAS`)
- **Interactive Document Checklists** persisted locally via Jetpack DataStore Preferences.
- **Instant Search** matching Arabic, French, and English keywords with accent/hamza normalization.
- **Trilingual UI with Automatic RTL**: Defaults to Arabic (`LayoutDirection.Rtl`) with instant in-app switching between Arabic, French, and English.
- **High-Contrast Dark Theme** with thumb-friendly vertical scrolling and full Android 16 (`compileSdk = 36`, `targetSdk = 36`) edge-to-edge WindowInsets support.
- **Verified Official Portals**: Direct external browser links to `https://dzds.dz`, `https://services.interieur.gov.dz`, `https://www.mfa.gov.dz`, and sectoral portals.

## Build Instructions

Requires **JDK 17** and **Android SDK Platform 36**:

```bash
./gradlew assembleDebug
```

Output APK: `app/build/outputs/apk/debug/app-debug.apk`