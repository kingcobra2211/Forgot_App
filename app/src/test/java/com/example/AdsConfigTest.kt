package com.example

import com.example.ads.AdsConfig
import com.example.ads.FreeAdsAccess
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdsConfigTest {

    @Test
    fun adsConfig_isConfiguredForDebugVariant() {
        assertTrue(AdsConfig.applicationId.isNotBlank())
        assertTrue(AdsConfig.bannerUnitId.isNotBlank())
        assertEquals(AdsConfig.isConfigured, FreeAdsAccess.shouldShowAds())
    }
}
