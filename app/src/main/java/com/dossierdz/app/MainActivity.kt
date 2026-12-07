package com.dossierdz.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dossierdz.app.ads.AdMobManager
import com.dossierdz.app.ui.DossierDzRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Mandatory Android 16 (API 36) edge-to-edge support
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            )
        )
        super.onCreate(savedInstanceState)

        // Request UMP privacy consent if required and initialize Google Mobile Ads asynchronously
        AdMobManager.gatherConsentAndInitializeAds(this)

        setContent {
            DossierDzRoot()
        }
    }
}
