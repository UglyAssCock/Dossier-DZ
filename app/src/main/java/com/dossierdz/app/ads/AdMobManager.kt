package com.dossierdz.app.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

object AdMobManager {

    private const val PREFS_NAME = "dossier_dz_admob_prefs"
    private const val KEY_LAST_INTERSTITIAL_MS = "last_interstitial_ms"
    private const val KEY_REWARD_UNLOCKED_UNTIL_MS = "reward_unlocked_until_ms"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val isSdkInitialized = AtomicBoolean(false)
    private val isInitializing = AtomicBoolean(false)

    private var appLaunchTimestampMs: Long = System.currentTimeMillis()
    private var appContextRef: Context? = null

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _isBonusTemplatesUnlocked = MutableStateFlow(false)
    val isBonusTemplatesUnlocked: StateFlow<Boolean> = _isBonusTemplatesUnlocked.asStateFlow()

    private val _isRewardedAdReady = MutableStateFlow(false)
    val isRewardedAdReady: StateFlow<Boolean> = _isRewardedAdReady.asStateFlow()

    // Guards preventing overlapping ads or interrupting PDF/Word generation & critical actions
    @Volatile
    var isShowingFullscreenAd: Boolean = false

    @Volatile
    var isPerformingCriticalTask: Boolean = false

    // Interstitial state
    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial: Boolean = false
    private var dossierPagesOpenedCount: Int = 0

    // Rewarded state
    private var rewardedAd: RewardedAd? = null
    private var isLoadingRewarded: Boolean = false

    fun attachApplicationContext(context: Context) {
        val appCtx = context.applicationContext
        appContextRef = appCtx
        appLaunchTimestampMs = System.currentTimeMillis()
        refreshRewardUnlockStatus(appCtx)
    }

    /**
     * Checks Google UMP privacy consent and initializes Google Mobile Ads SDK asynchronously
     * without blocking app startup.
     */
    fun gatherConsentAndInitializeAds(activity: Activity) {
        val appCtx = activity.applicationContext
        appContextRef = appCtx
        refreshRewardUnlockStatus(appCtx)

        val params = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)
            .build()

        val consentInformation = UserMessagingPlatform.getConsentInformation(activity)
        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    if (consentInformation.canRequestAds()) {
                        initializeMobileAdsOnce(appCtx)
                    }
                }
            },
            {
                // On network/consent update failure, still initialize if previously permitted or outside EEA
                if (consentInformation.canRequestAds() || !isSdkInitialized.get()) {
                    initializeMobileAdsOnce(appCtx)
                }
            }
        )

        if (consentInformation.canRequestAds()) {
            initializeMobileAdsOnce(appCtx)
        }
    }

    private fun initializeMobileAdsOnce(appContext: Context) {
        if (isSdkInitialized.get()) {
            _canRequestAds.value = true
            preloadInterstitial(appContext)
            preloadRewarded(appContext)
            return
        }
        if (!isInitializing.compareAndSet(false, true)) return

        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                MobileAds.initialize(appContext) {
                    isSdkInitialized.set(true)
                    isInitializing.set(false)
                    _canRequestAds.value = true
                    scope.launch {
                        preloadInterstitial(appContext)
                        preloadRewarded(appContext)
                    }
                }
            }.onFailure {
                isInitializing.set(false)
            }
        }
    }

    // =========================================================================
    // C. INTERSTITIAL ADS (Natural navigation moments only + 5-min frequency cap)
    // =========================================================================

    fun recordDossierDetailOpened() {
        dossierPagesOpenedCount += 1
        appContextRef?.let { preloadInterstitial(it) }
    }

    fun preloadInterstitial(context: Context) {
        if (!_canRequestAds.value || interstitialAd != null || isLoadingInterstitial) return
        isLoadingInterstitial = true
        val appCtx = context.applicationContext

        InterstitialAd.load(
            appCtx,
            AdMobConfig.INTERSTITIAL_AD_UNIT_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    isLoadingInterstitial = false
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoadingInterstitial = false
                    interstitialAd = null
                }
            }
        )
    }

    /**
     * Shows an interstitial ONLY during natural navigation moments (e.g., returning from detail to list/home),
     * NEVER immediately after launch, NEVER during PDF/Word downloads, and max once every 5 minutes.
     */
    fun maybeShowNaturalNavigationInterstitial(
        activity: Activity?,
        onContinueNavigation: () -> Unit
    ) {
        val act = activity
        val ad = interstitialAd
        if (act == null || ad == null || isShowingFullscreenAd || isPerformingCriticalTask) {
            onContinueNavigation()
            return
        }

        val now = System.currentTimeMillis()
        val prefs = act.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastShownMs = prefs.getLong(KEY_LAST_INTERSTITIAL_MS, 0L)

        val passedLaunchWarmup = (now - appLaunchTimestampMs) >= AdMobConfig.INTERSTITIAL_WARMUP_AFTER_LAUNCH_MS
        val passedCooldown = (now - lastShownMs) >= AdMobConfig.INTERSTITIAL_COOLDOWN_MS
        val openedEnoughDossiers = dossierPagesOpenedCount >= AdMobConfig.INTERSTITIAL_MIN_DOSSIER_OPENS

        if (!passedLaunchWarmup || !passedCooldown || !openedEnoughDossiers) {
            onContinueNavigation()
            return
        }

        // Perform navigation cleanly and show transition ad with proper lifecycle callbacks
        interstitialAd = null
        dossierPagesOpenedCount = 0
        prefs.edit().putLong(KEY_LAST_INTERSTITIAL_MS, now).apply()

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                isShowingFullscreenAd = true
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullscreenAd = false
                onContinueNavigation()
                preloadInterstitial(act.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullscreenAd = false
                onContinueNavigation()
                preloadInterstitial(act.applicationContext)
            }
        }
        ad.show(act)
    }

    // =========================================================================
    // E. REWARDED ADS (100% voluntary unlock for bonus letter templates / copies)
    // =========================================================================

    fun preloadRewarded(context: Context) {
        if (!_canRequestAds.value || rewardedAd != null || isLoadingRewarded) return
        isLoadingRewarded = true
        val appCtx = context.applicationContext

        RewardedAd.load(
            appCtx,
            AdMobConfig.REWARDED_AD_UNIT_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    isLoadingRewarded = false
                    rewardedAd = ad
                    _isRewardedAdReady.value = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoadingRewarded = false
                    rewardedAd = null
                    _isRewardedAdReady.value = false
                }
            }
        )
    }

    fun showOptionalRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onAdUnavailable: () -> Unit
    ) {
        val act = activity
        val ad = rewardedAd
        if (act == null || ad == null || isShowingFullscreenAd) {
            act?.applicationContext?.let { preloadRewarded(it) }
            onAdUnavailable()
            return
        }

        rewardedAd = null
        _isRewardedAdReady.value = false
        var rewardGranted = false

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                isShowingFullscreenAd = true
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullscreenAd = false
                if (rewardGranted) {
                    onRewardEarned()
                }
                preloadRewarded(act.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullscreenAd = false
                preloadRewarded(act.applicationContext)
                onAdUnavailable()
            }
        }

        // Reward is granted ONLY after the ad is successfully completed!
        ad.show(act) {
            rewardGranted = true
            grantBonusTemplatesUnlock(act.applicationContext)
        }
    }

    private fun grantBonusTemplatesUnlock(context: Context) {
        val unlockUntil = System.currentTimeMillis() + AdMobConfig.REWARD_UNLOCK_DURATION_MS
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_REWARD_UNLOCKED_UNTIL_MS, unlockUntil)
            .apply()
        _isBonusTemplatesUnlocked.value = true
    }

    fun refreshRewardUnlockStatus(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val unlockUntil = prefs.getLong(KEY_REWARD_UNLOCKED_UNTIL_MS, 0L)
        _isBonusTemplatesUnlocked.value = System.currentTimeMillis() < unlockUntil
    }
}
