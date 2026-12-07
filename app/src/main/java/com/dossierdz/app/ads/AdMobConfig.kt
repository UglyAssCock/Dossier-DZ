package com.dossierdz.app.ads

/**
 * Centralized Google AdMob Configuration for DOSSIER DZ.
 *
 * CURRENT MODE: Official Google Test Ad Unit IDs (safe for development, testing, and CI builds).
 *
 * BEFORE PLAY STORE RELEASE:
 * 1. Replace `admob_app_id` in `app/src/main/res/values/strings.xml` with your real AdMob App ID:
 *    `ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY`
 * 2. Replace the 5 Ad Unit IDs below with your real AdMob Ad Unit IDs created in your AdMob console:
 *    `ca-app-pub-XXXXXXXXXXXXXXXX/ZZZZZZZZZZ`
 */
object AdMobConfig {

    // 1. Adaptive Banner Ad Unit ID (Home, Categories, Details, Wilaya Directory, Search, Templates, Favorites)
    const val BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"

    // 2. Native Advanced Ad Unit ID (Home sections, every ~7 dossier/search cards, Wilaya Directory sections)
    const val NATIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"

    // 3. Interstitial Ad Unit ID (Natural navigation moments only, max 1 every 5 minutes)
    const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    // 4. App Open Ad Unit ID (Returning after extended period away, never first launch, max 1 every 4 hours)
    const val APP_OPEN_AD_UNIT_ID = "ca-app-pub-3940256099942544/9257395921"

    // 5. Rewarded Ad Unit ID (100% voluntary bonus templates / extra customizable PDF & Word packs)
    const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    // Frequency Caps & UX Thresholds
    const val INTERSTITIAL_COOLDOWN_MS = 5L * 60L * 1000L          // 5 minutes between interstitials
    const val INTERSTITIAL_WARMUP_AFTER_LAUNCH_MS = 45L * 1000L    // Never immediately after launch
    const val INTERSTITIAL_MIN_DOSSIER_OPENS = 3                   // After opening >= 3 dossier pages

    const val APP_OPEN_COOLDOWN_MS = 4L * 60L * 60L * 1000L        // 4 hours between App Open ads
    const val APP_OPEN_MIN_AWAY_DURATION_MS = 60L * 1000L          // Only after returning from extended background
    const val APP_OPEN_CACHE_EXPIRY_MS = 4L * 60L * 60L * 1000L    // AdMob 4-hour cache validity

    const val REWARD_UNLOCK_DURATION_MS = 24L * 60L * 60L * 1000L  // 24h unlock for voluntary rewarded bonus
    const val NATIVE_AD_INTERVAL = 7                               // Display 1 native ad after every ~7 items
}
