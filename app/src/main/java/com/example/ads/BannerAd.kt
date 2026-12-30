package com.example.ads

import android.app.Activity
import android.util.Log
import android.view.ViewGroup
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError

/** Home-only banner. The container is absent until an ad loads and is removed on failure. */
@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = context as? Activity ?: return
    val adsAllowed by AdsManager.adsAllowed.collectAsState()
    val isPreview = LocalInspectionMode.current
    if (!adsAllowed || !FreeAdsAccess.shouldShowAds() || isPreview) return

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        contentAlignment = Alignment.Center
    ) {
        val widthDp = maxWidth.value.toInt().coerceAtLeast(1)
        val adSize = remember(activity, widthDp) {
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, widthDp)
        }
        val adView = remember(activity, adSize, AdsConfig.bannerUnitId) {
            AdView(activity)
        }
        var isLoaded by remember(adView) { mutableStateOf(false) }

        LaunchedEffect(adView) {
            val request = BannerAdRequest.Builder(AdsConfig.bannerUnitId, adSize).build()
            Log.i("ForgotAds", "Banner request started (unit=${AdsConfig.bannerUnitId}, size=${adSize.width}x${adSize.height})")
            adView.loadAd(request, object : AdLoadCallback<BannerAd> {
                override fun onAdLoaded(ad: BannerAd) {
                    val info = ad.getResponseInfo()
                    Log.i(
                        "ForgotAds",
                        "Banner loaded (responseId=${info?.responseId}, info=$info)"
                    )
                    isLoaded = true
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    val info = adError.responseInfo
                    Log.w(
                        "ForgotAds",
                        "Banner failed (code=${adError.code}, message=${adError.message}, " +
                            "responseId=${info?.responseId}, error=$adError, info=$info)"
                    )
                    isLoaded = false
                }
            })
        }

        DisposableEffect(adView) {
            onDispose {
                (adView.parent as? ViewGroup)?.removeView(adView)
                adView.destroy()
            }
        }

        AndroidView(
            factory = { adView },
            modifier = if (isLoaded) Modifier.wrapContentSize() else Modifier.size(0.dp),
            update = { }
        )
    }
}
