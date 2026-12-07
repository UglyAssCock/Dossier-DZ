package com.dossierdz.app

import android.app.Application
import com.dossierdz.app.ads.AdMobManager
import com.dossierdz.app.ads.AppOpenAdManager

class DossierDzApplication : Application() {

    private lateinit var appOpenAdManager: AppOpenAdManager

    override fun onCreate() {
        super.onCreate()
        AdMobManager.attachApplicationContext(this)
        appOpenAdManager = AppOpenAdManager(this).also { it.register() }
    }
}
