package com.drivevault.dashcam.ads

import android.app.Activity
import android.content.Context
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Google UMP consent gate. Ads are initialized only after the consent flow
 * finishes and [ConsentInformation.canRequestAds] is true.
 */
object AdConsent {
    private val started = AtomicBoolean(false)

    fun gather(activity: Activity, onCanRequestAds: () -> Unit) {
        val info = UserMessagingPlatform.getConsentInformation(activity)
        val params = ConsentRequestParameters.Builder().build()
        info.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { _ ->
                    if (info.canRequestAds()) start(onCanRequestAds)
                }
            },
            { _ ->
                if (info.canRequestAds()) start(onCanRequestAds)
            }
        )
        // Consent from a previous session is enough to start right away.
        if (info.canRequestAds()) start(onCanRequestAds)
    }

    fun isPrivacyOptionsRequired(context: Context): Boolean =
        UserMessagingPlatform.getConsentInformation(context).privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { _ -> }
    }

    private fun start(block: () -> Unit) {
        if (started.compareAndSet(false, true)) block()
    }
}
