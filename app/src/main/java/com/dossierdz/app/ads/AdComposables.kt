package com.dossierdz.app.ads

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import com.dossierdz.app.ui.motion.DzMotion
import com.dossierdz.app.ui.theme.DzShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dossierdz.app.ui.theme.DzForestGreen
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

fun Context.findActivity(): ComponentActivity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is ComponentActivity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/**
 * A. ADAPTIVE BANNER AD BAR
 * - Uses official Google Anchored Adaptive Banner sizing.
 * - Placed in dedicated non-overlapping bottom/footer containers so it never covers buttons or content.
 * - Collapses cleanly if offline or failed to load, and manages pause/resume/destroy lifecycle properly.
 */
@Composable
fun AdaptiveBannerAdBar(
    placementTag: String,
    modifier: Modifier = Modifier
) {
    val canRequestAds by AdMobManager.canRequestAds.collectAsStateWithLifecycle()
    if (!canRequestAds) return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp.coerceAtLeast(320)

    var adLoaded by remember(placementTag) { mutableStateOf(false) }

    val adView = remember(context, screenWidthDp, placementTag) {
        AdView(context).apply {
            adUnitId = AdMobConfig.BANNER_AD_UNIT_ID
            setAdSize(
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, screenWidthDp)
            )
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    adLoaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    adLoaded = false
                }
            }
            loadAd(AdRequest.Builder().build())
        }
    }

    DisposableEffect(lifecycleOwner, adView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> adView.resume()
                Lifecycle.Event.ON_PAUSE -> adView.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            adView.destroy()
        }
    }

    // Fade the creative in once it has filled instead of letting it pop into place.
    val bannerAlpha by animateFloatAsState(
        targetValue = if (adLoaded) 1f else 0f,
        animationSpec = tween(DzMotion.DurationMedium, easing = DzMotion.EaseOut),
        label = "bannerAlpha"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = bannerAlpha },
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (adLoaded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
            AndroidView(
                factory = {
                    (adView.parent as? ViewGroup)?.removeView(adView)
                    adView
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * B. NATIVE AD CARD
 * - Matches Dossier DZ card geometry while remaining visually distinguishable from administrative content.
 * - Clearly labeled "إعلان" in a dedicated amber badge per Google AdMob & Google Play policies.
 * - Gracefully hidden if offline or no fill, and destroys NativeAd on dispose.
 */
@Composable
fun DossierNativeAdCard(
    placementKey: String,
    modifier: Modifier = Modifier
) {
    val canRequestAds by AdMobManager.canRequestAds.collectAsStateWithLifecycle()
    if (!canRequestAds) return

    val nativeUnitId = AdMobConfig.NATIVE_AD_UNIT_ID
    if (nativeUnitId == null) {
        InlineBannerAdCard(placementKey = placementKey, modifier = modifier)
        return
    }

    val context = LocalContext.current
    var loadedNativeAd by remember(placementKey) { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(context, placementKey, canRequestAds) {
        var activeAd: NativeAd? = null
        var disposed = false

        val adLoader = AdLoader.Builder(context, nativeUnitId)
            .forNativeAd { nativeAd ->
                if (disposed) {
                    nativeAd.destroy()
                } else {
                    activeAd?.destroy()
                    activeAd = nativeAd
                    loadedNativeAd = nativeAd
                }
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    if (!disposed) {
                        loadedNativeAd = null
                    }
                }
            })
            .withNativeAdOptions(NativeAdOptions.Builder().build())
            .build()

        adLoader.loadAd(AdRequest.Builder().build())

        onDispose {
            disposed = true
            loadedNativeAd = null
            activeAd?.destroy()
        }
    }

    val nativeAd = loadedNativeAd ?: return
    val textPrimaryArgb = MaterialTheme.colorScheme.onSurface.toArgb()
    val textSecondaryArgb = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val ctaGreenArgb = DzForestGreen.toArgb()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f)
        ),
        border = BorderStroke(1.5.dp, Color(0xFFD97706).copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Mandatory prominent "إعلان" label distinguishing advertisement from app content
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFD97706)
                ) {
                    Text(
                        text = "إعلان",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "محتوى إعلاني ممول",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    factory = { ctx -> buildProgrammaticNativeAdView(ctx, ctaGreenArgb) },
                    update = { adView ->
                        bindNativeAdView(adView, nativeAd, textPrimaryArgb, textSecondaryArgb)
                    }
                )
            }
        }
    }
}

/**
 * In-feed inline banner (300x250 medium rectangle) used where a native slot exists but no
 * native ad unit is configured. Reuses the banner unit, stays collapsed until it fills,
 * and is labeled as an advertisement so it never reads as administrative content.
 */
@Composable
private fun InlineBannerAdCard(
    placementKey: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var adLoaded by remember(placementKey) { mutableStateOf(false) }

    val adView = remember(context, placementKey) {
        AdView(context).apply {
            adUnitId = AdMobConfig.BANNER_AD_UNIT_ID
            setAdSize(AdSize.MEDIUM_RECTANGLE)
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    adLoaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    adLoaded = false
                }
            }
            loadAd(AdRequest.Builder().build())
        }
    }

    DisposableEffect(lifecycleOwner, adView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> adView.resume()
                Lifecycle.Event.ON_PAUSE -> adView.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            adView.destroy()
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (adLoaded) 1f else 0f,
        animationSpec = tween(DzMotion.DurationMedium, easing = DzMotion.EaseOut),
        label = "inlineAdAlpha"
    )

    // Keep the AdView attached (it must be in the hierarchy to load) but take no space until filled.
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (adLoaded) Modifier else Modifier.height(0.dp))
            .graphicsLayer { this.alpha = alpha },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "إعلان",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DzShape.CardRadius))
                .background(MaterialTheme.colorScheme.surfaceContainer),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = {
                    (adView.parent as? ViewGroup)?.removeView(adView)
                    adView
                }
            )
        }
    }
}

private object NativeViewTags {
    const val ICON = "native_icon"
    const val HEADLINE = "native_headline"
    const val ADVERTISER = "native_advertiser"
    const val BODY = "native_body"
    const val CTA = "native_cta"
}

private fun Context.dpToPx(dp: Int): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp.toFloat(), resources.displayMetrics).toInt()

private fun buildProgrammaticNativeAdView(context: Context, ctaGreenArgb: Int): NativeAdView {
    val nativeAdView = NativeAdView(context)

    val root = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    val headerRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    val iconView = ImageView(context).apply {
        tag = NativeViewTags.ICON
        layoutParams = LinearLayout.LayoutParams(context.dpToPx(46), context.dpToPx(46)).apply {
            marginEnd = context.dpToPx(10)
        }
        scaleType = ImageView.ScaleType.FIT_CENTER
    }

    val titleCol = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }

    val headlineView = TextView(context).apply {
        tag = NativeViewTags.HEADLINE
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f)
        setTypeface(typeface, Typeface.BOLD)
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
    }

    val advertiserView = TextView(context).apply {
        tag = NativeViewTags.ADVERTISER
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }

    titleCol.addView(headlineView)
    titleCol.addView(advertiserView)
    headerRow.addView(iconView)
    headerRow.addView(titleCol)

    val bodyView = TextView(context).apply {
        tag = NativeViewTags.BODY
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = context.dpToPx(6)
            bottomMargin = context.dpToPx(8)
        }
    }

    val ctaButton = Button(context).apply {
        tag = NativeViewTags.CTA
        isAllCaps = false
        setTextColor(android.graphics.Color.WHITE)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
        setTypeface(typeface, Typeface.BOLD)
        background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = context.dpToPx(24).toFloat()
            setColor(ctaGreenArgb)
        }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            context.dpToPx(40)
        )
    }

    root.addView(headerRow)
    root.addView(bodyView)
    root.addView(ctaButton)
    nativeAdView.addView(root)

    nativeAdView.iconView = iconView
    nativeAdView.headlineView = headlineView
    nativeAdView.advertiserView = advertiserView
    nativeAdView.bodyView = bodyView
    nativeAdView.callToActionView = ctaButton

    return nativeAdView
}

private fun bindNativeAdView(
    adView: NativeAdView,
    ad: NativeAd,
    textPrimaryArgb: Int,
    textSecondaryArgb: Int
) {
    (adView.headlineView as? TextView)?.apply {
        text = ad.headline
        setTextColor(textPrimaryArgb)
    }

    (adView.bodyView as? TextView)?.apply {
        if (ad.body.isNullOrBlank()) {
            visibility = View.GONE
        } else {
            visibility = View.VISIBLE
            text = ad.body
            setTextColor(textSecondaryArgb)
        }
    }

    (adView.advertiserView as? TextView)?.apply {
        if (ad.advertiser.isNullOrBlank()) {
            visibility = View.GONE
        } else {
            visibility = View.VISIBLE
            text = ad.advertiser
            setTextColor(textSecondaryArgb)
        }
    }

    (adView.iconView as? ImageView)?.apply {
        val iconDrawable = ad.icon?.drawable
        if (iconDrawable == null) {
            visibility = View.GONE
        } else {
            visibility = View.VISIBLE
            setImageDrawable(iconDrawable)
        }
    }

    (adView.callToActionView as? Button)?.apply {
        if (ad.callToAction.isNullOrBlank()) {
            visibility = View.GONE
        } else {
            visibility = View.VISIBLE
            text = ad.callToAction
        }
    }

    adView.setNativeAd(ad)
}
