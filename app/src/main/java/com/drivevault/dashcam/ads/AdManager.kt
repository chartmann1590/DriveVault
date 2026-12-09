package com.drivevault.dashcam.ads

import android.app.Activity
import android.content.Context
import android.view.ViewGroup
import com.drivevault.dashcam.recording.RecordingService
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

object AdManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var bannerAdView: AdView? = null
    private var isInitialized = false
    private val _ready = kotlinx.coroutines.flow.MutableStateFlow(false)
    /** True once consent allows ads and the SDK has been initialized. */
    val ready: StateFlow<Boolean> = _ready

    val adsSuppressed: StateFlow<Boolean> = RecordingService.recordingState
        .map { it.isRecording }
        .stateIn(scope, SharingStarted.WhileSubscribed(), false)

    fun initialize(context: Context) {
        if (isInitialized) return
        isInitialized = true
        MobileAds.initialize(context.applicationContext) {}
        _ready.value = true
    }

    fun createBannerView(activity: Activity, bannerUnitId: String): AdView {
        bannerAdView?.let { return it }

        val adView = AdView(activity).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = bannerUnitId
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        bannerAdView = adView
        loadBanner()
        return adView
    }

    fun loadBanner() {
        val adView = bannerAdView ?: return
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)
    }

    fun showBanner() {
        bannerAdView?.visibility = android.view.View.VISIBLE
    }

    fun hideBanner() {
        bannerAdView?.visibility = android.view.View.GONE
    }

    fun resume() {
        bannerAdView?.resume()
    }

    fun pause() {
        bannerAdView?.pause()
    }

    fun destroy() {
        bannerAdView?.destroy()
        bannerAdView = null
    }
}
