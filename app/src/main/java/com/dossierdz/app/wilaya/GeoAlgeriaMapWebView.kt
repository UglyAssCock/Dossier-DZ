package com.dossierdz.app.wilaya

import com.dossierdz.app.ui.motion.pressScale
import android.annotation.SuppressLint
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dossierdz.app.ui.components.openExternalUrl
import com.dossierdz.app.ui.theme.DzForestGreen

const val GEO_ALGERIA_URL = "https://geoalgeria.com/ar"

@Composable
fun GeoAlgeriaInteractiveMapCard(
    selectedWilayaCode: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showFullScreenMap by remember { mutableStateOf(false) }
    val targetUrl = if (!selectedWilayaCode.isNullOrBlank()) {
        "$GEO_ALGERIA_URL/wilaya"
    } else {
        GEO_ALGERIA_URL
    }

    if (showFullScreenMap) {
        Dialog(
            onDismissRequest = { showFullScreenMap = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Surface(color = DzForestGreen, contentColor = Color.White) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "خريطة الجزائر التفاعلية (69 ولاية - GeoAlgeria)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            IconButton(onClick = { showFullScreenMap = false }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "إغلاق",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                    GeoAlgeriaWebViewViewport(
                        url = GEO_ALGERIA_URL,
                        height = null,
                        allowParentScrollIntercept = false,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(1.dp, DzForestGreen.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الخريطة التفاعلية للولايات الـ 69 (GeoAlgeria)",
                    style = MaterialTheme.typography.titleSmall,
                    color = DzForestGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = { showFullScreenMap = true }) {
                    Icon(
                        imageVector = Icons.Outlined.Fullscreen,
                        contentDescription = "تكبير الخريطة",
                        tint = DzForestGreen
                    )
                }
            }

            GeoAlgeriaWebViewViewport(
                url = targetUrl,
                height = 320.dp,
                allowParentScrollIntercept = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { showFullScreenMap = true },
                    modifier = Modifier.weight(1f).pressScale(),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(imageVector = Icons.Outlined.Fullscreen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("شاشة كاملة")
                }

                OutlinedButton(
                    onClick = {
                        openExternalUrl(context, GEO_ALGERIA_URL, "تعذّر فتح الخريطة التفاعلية")
                    },
                    modifier = Modifier.weight(1f).pressScale(),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("GeoAlgeria.com")
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
private fun GeoAlgeriaWebViewViewport(
    url: String,
    height: Dp?,
    allowParentScrollIntercept: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isLoading by remember(url) { mutableStateOf(true) }
    var hasNetworkError by remember(url) { mutableStateOf(false) }

    val webView = remember(context) {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                loadWithOverviewMode = true
                useWideViewPort = true
                builtInZoomControls = true
                displayZoomControls = false
                cacheMode = WebSettings.LOAD_DEFAULT
            }
            if (allowParentScrollIntercept) {
                setOnTouchListener { v, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                            v.parent?.requestDisallowInterceptTouchEvent(true)
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                            v.parent?.requestDisallowInterceptTouchEvent(false)
                    }
                    false
                }
            }
        }
    }

    DisposableEffect(webView, url) {
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                isLoading = false
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    isLoading = false
                    hasNetworkError = true
                }
            }
        }
        hasNetworkError = false
        isLoading = true
        webView.loadUrl(url)

        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    val boxModifier = if (height != null) modifier.height(height) else modifier

    Box(modifier = boxModifier, contentAlignment = Alignment.Center) {
        if (!hasNetworkError) {
            AndroidView(
                factory = {
                    (webView.parent as? ViewGroup)?.removeView(webView)
                    webView
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.WifiOff,
                    contentDescription = null,
                    tint = DzForestGreen,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = "يتطلب عرض خريطة GeoAlgeria التفاعلية اتصالاً بالإنترنت",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                FilledTonalButton(
                    onClick = {
                        hasNetworkError = false
                        isLoading = true
                        webView.reload()
                    },
                    modifier = Modifier.pressScale(),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(imageVector = Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إعادة المحاولة")
                }
            }
        }

        if (isLoading && !hasNetworkError) {
            CircularProgressIndicator(color = DzForestGreen)
        }
    }
}
