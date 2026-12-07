package com.dossierdz.app.ads

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd

/**
 * D. APP OPEN ADS MANAGER
 * - Never shown on first launch.
 * - Shown only when returning to the app after an extended period away (>= 60s in background).
 * - Strict 4-hour frequency cap (1 App Open ad per 4 hours maximum).
 * - Never shown while performing critical tasks (PDF/Word export, dialing, etc.) or overlapping another ad.
 */
class AppOpenAdManager(private val application: Application) :
    Application.ActivityLifecycleCallbacks,
    DefaultLifecycleObserver {

    private var appOpenAd: AppOpenAd? = null
    private var isLoadingAd: Boolean = false
    private var loadTimeMs: Long = 0L
    private var currentActivity: Activity? = null
    private var lastMovedToBackgroundMs: Long = 0L

    private val prefs by lazy {
        application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun register() {
        application.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStop(owner: LifecycleOwner) {
        lastMovedToBackgroundMs = System.currentTimeMillis()
        // Mark first launch completed once user leaves the app for the first time
        if (!prefs.getBoolean(KEY_FIRST_LAUNCH_COMPLETED, false)) {
            prefs.edit().putBoolean(KEY_FIRST_LAUNCH_COMPLETED, true).apply()
        }
        loadAdIfNeeded()
    }

    override fun onStart(owner: LifecycleOwner) {
        val activity = currentActivity ?: return
        val now = System.currentTimeMillis()

        // 1. Never show during first launch
        val firstLaunchCompleted = prefs.getBoolean(KEY_FIRST_LAUNCH_COMPLETED, false)
        if (!firstLaunchCompleted || lastMovedToBackgroundMs == 0L) {
            loadAdIfNeeded()
            return
        }

        // 2. Only show after returning from an extended period away (not brief share/file dialogs)
        val awayDuration = now - lastMovedToBackgroundMs
        if (awayDuration < AdMobConfig.APP_OPEN_MIN_AWAY_DURATION_MS) {
            return
        }

        // 3. Enforce strict 4-hour frequency cap
        val lastShownMs = prefs.getLong(KEY_LAST_APP_OPEN_SHOWN_MS, 0L)
        if ((now - lastShownMs) < AdMobConfig.APP_OPEN_COOLDOWN_MS) {
            return
        }

        // 4. Never interrupt critical tasks or overlap another fullscreen ad
        if (AdMobManager.isPerformingCriticalTask || AdMobManager.isShowingFullscreenAd) {
            return
        }

        showAdIfAvailable(activity)
    }

    private fun isAdAvailable(): Boolean {
        if (appOpenAd == null) return false
        val notExpired = (System.currentTimeMillis() - loadTimeMs) < AdMobConfig.APP_OPEN_CACHE_EXPIRY_MS
        if (!notExpired) {
            appOpenAd = null
        }
        return notExpired
    }

    private fun loadAdIfNeeded() {
        if (!AdMobManager.canRequestAds.value || isLoadingAd || isAdAvailable()) return
        isLoadingAd = true

        AppOpenAd.load(
            application,
            AdMobConfig.APP_OPEN_AD_UNIT_ID,
            AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    loadTimeMs = System.currentTimeMillis()
                    isLoadingAd = false
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    appOpenAd = null
                    isLoadingAd = false
                }
            }
        )
    }

    private fun showAdIfAvailable(activity: Activity) {
        if (!isAdAvailable()) {
            loadAdIfNeeded()
            return
        }
        val ad = appOpenAd ?: return
        appOpenAd = null
        prefs.edit().putLong(KEY_LAST_APP_OPEN_SHOWN_MS, System.currentTimeMillis()).apply()

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                AdMobManager.isShowingFullscreenAd = true
            }

            override fun onAdDismissedFullScreenContent() {
                AdMobManager.isShowingFullscreenAd = false
                loadAdIfNeeded()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                AdMobManager.isShowingFullscreenAd = false
                loadAdIfNeeded()
            }
        }
        ad.show(activity)
    }

    override fun onActivityStarted(activity: Activity) {
        if (!AdMobManager.isShowingFullscreenAd) {
            currentActivity = activity
        }
    }

    override fun onActivityResumed(activity: Activity) {
        currentActivity = activity
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity === activity) {
            currentActivity = null
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    companion object {
        private const val PREFS_NAME = "dossier_dz_app_open_prefs"
        private const val KEY_FIRST_LAUNCH_COMPLETED = "first_launch_completed"
        private const val KEY_LAST_APP_OPEN_SHOWN_MS = "last_app_open_shown_ms"
    }
}
