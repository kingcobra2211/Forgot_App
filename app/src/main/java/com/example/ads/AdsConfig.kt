package com.example.ads

import com.example.BuildConfig

/** Ad identifiers are build-variant configuration; never pass user or memory data here. */
object AdsConfig {
    val applicationId: String = BuildConfig.ADMOB_APP_ID
    val bannerUnitId: String = BuildConfig.ADMOB_BANNER_AD_UNIT_ID

    val isConfigured: Boolean
        get() = applicationId.isNotBlank() && bannerUnitId.isNotBlank()
}

/** A small access seam for a future ad-free entitlement. No billing or feature gates are present. */
fun interface AdsAccess {
    fun shouldShowAds(): Boolean
}

object FreeAdsAccess : AdsAccess {
    override fun shouldShowAds(): Boolean = AdsConfig.isConfigured
}
