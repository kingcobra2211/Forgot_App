package com.example.ads

import android.app.Activity
import android.util.Log
import com.example.BuildConfig
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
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

/** Owns consent and SDK lifecycle. It has no access to app records or attachments. */
object AdsManager {
    private const val TAG = "ForgotAds"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initializationStarted = AtomicBoolean(false)
    private val consentRequestActive = AtomicBoolean(false)
    private val consentRequestedThisProcess = AtomicBoolean(false)
    private val sdkInitialized = AtomicBoolean(false)
    private var consentInformation: ConsentInformation? = null

    private val _adsAllowed = MutableStateFlow(false)
    val adsAllowed: StateFlow<Boolean> = _adsAllowed.asStateFlow()

    private val _privacyOptionsRequired = MutableStateFlow(false)
    val privacyOptionsRequired: StateFlow<Boolean> = _privacyOptionsRequired.asStateFlow()

    /** Refresh consent on launch; initialize the ads SDK only after UMP permits requests. */
    fun start(activity: Activity) {
        if (!AdsConfig.isConfigured ||
            !consentRequestedThisProcess.compareAndSet(false, true) ||
            !consentRequestActive.compareAndSet(false, true)
        ) return

        val info = UserMessagingPlatform.getConsentInformation(activity)
        consentInformation = info
        val parametersBuilder = ConsentRequestParameters.Builder()
        if (BuildConfig.DEBUG) {
            val debugSettings = ConsentDebugSettings.Builder(activity)
                .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
                .build()
            parametersBuilder.setConsentDebugSettings(debugSettings)
        }
        val parameters = parametersBuilder.build()
        info.requestConsentInfoUpdate(
            activity,
            parameters,
            {
                updatePrivacyOptionsState(info)
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) Log.i(TAG, "Consent form unavailable: ${formError.message}")
                    consentRequestActive.set(false)
                    allowRequestsIfPermitted(activity, info)
                }
            },
            { requestError ->
                Log.i(TAG, "Consent information unavailable: ${requestError.message}")
                updatePrivacyOptionsState(info)
                consentRequestActive.set(false)
                allowRequestsIfPermitted(activity, info)
            }
        )
    }

    fun showPrivacyOptions(activity: Activity) {
        val info = consentInformation ?: UserMessagingPlatform.getConsentInformation(activity)
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
            if (formError != null) Log.i(TAG, "Privacy options unavailable: ${formError.message}")
            updatePrivacyOptionsState(info)
            _adsAllowed.value = info.canRequestAds() && sdkInitialized.get()
        }
    }

    private fun allowRequestsIfPermitted(activity: Activity, info: ConsentInformation) {
        if (!info.canRequestAds()) {
            _adsAllowed.value = false
            return
        }
        if (!initializationStarted.compareAndSet(false, true)) {
            _adsAllowed.value = true
            return
        }

        scope.launch {
            runCatching {
                MobileAds.initialize(
                    activity.applicationContext,
                    InitializationConfig.Builder(AdsConfig.applicationId).build()
                ) {
                    sdkInitialized.set(true)
                    _adsAllowed.value = info.canRequestAds()
                }
            }.onFailure { error ->
                initializationStarted.set(false)
                sdkInitialized.set(false)
                _adsAllowed.value = false
                Log.w(TAG, "Ads SDK initialization failed", error)
            }
        }
    }

    private fun updatePrivacyOptionsState(info: ConsentInformation) {
        _privacyOptionsRequired.value =
            info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
    }
}
