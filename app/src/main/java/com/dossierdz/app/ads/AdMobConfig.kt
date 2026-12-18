package com.dossierdz.app.ads

import com.dossierdz.app.BuildConfig

/**
 * Centralized Google AdMob configuration for DOSSIER DZ.
 *
 * Release builds serve the production ad units below. Debug builds always use Google's official
 * test units, so developers never click live ads during testing (which can get an AdMob account
 * suspended for invalid traffic).
 *
 * The AdMob App ID lives in `admob_app_id` (res/values/strings.xml) and is referenced by the manifest.
 */
object AdMobConfig {

    private val useTestAds: Boolean = BuildConfig.DEBUG

    // Production ad units (AdMob console, app ca-app-pub-7333057565331280~4828964778)
    private const val PROD_BANNER = "ca-app-pub-7333057565331280/1025451137"
    private const val PROD_INTERSTITIAL = "ca-app-pub-7333057565331280/4389981077"
    private const val PROD_REWARDED = "ca-app-pub-7333057565331280/9353020377"
    private const val PROD_APP_OPEN = "ca-app-pub-7333057565331280/6824572725"

    // Google's official sample ad units, safe for development
    private const val TEST_BANNER = "ca-app-pub-3940256099942544/9214589741"
    private const val TEST_INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    private const val TEST_REWARDED = "ca-app-pub-3940256099942544/5224354917"
    private const val TEST_APP_OPEN = "ca-app-pub-3940256099942544/9257395921"

    // 1. Adaptive banner: bottom of tabs, details, wilaya directory, and inline in-feed slots
    val BANNER_AD_UNIT_ID: String = if (useTestAds) TEST_BANNER else PROD_BANNER

    // 2. Interstitial: natural navigation moments only, max 1 every 5 minutes
    val INTERSTITIAL_AD_UNIT_ID: String = if (useTestAds) TEST_INTERSTITIAL else PROD_INTERSTITIAL

    // 3. App open: returning after an extended period away, never first launch, max 1 every 4 hours
    val APP_OPEN_AD_UNIT_ID: String = if (useTestAds) TEST_APP_OPEN else PROD_APP_OPEN

    // 4. Rewarded: 100% voluntary bonus templates / extra PDF & Word packs
    val REWARDED_AD_UNIT_ID: String = if (useTestAds) TEST_REWARDED else PROD_REWARDED

    // 5. Native Advanced: no production unit exists yet, so in-feed slots render an inline
    //    medium-rectangle banner instead. Paste a native unit ID here to switch to native cards.
    val NATIVE_AD_UNIT_ID: String? = null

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
