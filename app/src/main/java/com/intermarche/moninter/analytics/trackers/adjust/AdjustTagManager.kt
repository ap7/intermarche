package com.intermarche.moninter.analytics.trackers.adjust

import com.adjust.sdk.Adjust
import com.adjust.sdk.AdjustEvent
import com.intermarche.moninter.BuildConfig.ADJUST_ADD_TO_CART_EVENT
import com.intermarche.moninter.BuildConfig.ADJUST_ORDER_RECAP_EVENT
import com.intermarche.moninter.BuildConfig.ADJUST_REVENUE_EVENT
import com.intermarche.moninter.BuildConfig.ADJUST_SIGN_IN_EVENT
import com.intermarche.moninter.BuildConfig.ADJUST_SIGN_UP_EVENT
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.tools.featureflipping.DidomiFeatureFlipping


class AdjustTagManager(val onlinePreferences: OnlinePreferences, val isDebugMode: Boolean) {
    companion object {
        const val USER_ID_KEY = "user_id"

        private const val ADJUST_PROSPECTUS_EVENT_DEBUG = "hpt7ke"
        private const val ADJUST_FID_CREATION_EVENT_DEBUG = "966ylg"
        private const val ADJUST_FID_LINKING_EVENT_DEBUG = "8ysnua"
        private const val ADJUST_FIRST_ORDER_EVENT_DEBUG = "q1v5tq"

        private const val ADJUST_PROSPECTUS_EVENT_RELEASE = "z8g9jr"
        private const val ADJUST_FID_CREATION_EVENT_RELEASE = "d74idn"
        private const val ADJUST_FID_LINKING_EVENT_RELEASE = "f7d5c6"
        private const val ADJUST_FIRST_ORDER_EVENT_RELEASE = "nfp9z3"
    }

    var adjustProspectusTagAlreadySent = false

    fun orderRecap(amount: Double, orderId: String) {
        val orderRecapEvent = AdjustEvent(ADJUST_ORDER_RECAP_EVENT)
        Adjust.trackEvent(orderRecapEvent)

        val revenueEvent = AdjustEvent(ADJUST_REVENUE_EVENT)
        revenueEvent.setRevenue(amount, "EUR")
        revenueEvent.setOrderId(orderId)
        trackEvent(revenueEvent)

    }

    fun signUpSuccess() {
        val event = AdjustEvent(ADJUST_SIGN_UP_EVENT)
        trackEvent(event)

    }

    fun signInSuccess() {
        val event = AdjustEvent(ADJUST_SIGN_IN_EVENT)
        trackEvent(event)
    }

    fun addToCart() {
        val event = AdjustEvent(ADJUST_ADD_TO_CART_EVENT)
        trackEvent(event)
    }

    fun adjustProspectusTag() {
        if (adjustProspectusTagAlreadySent) {
            return
        }
        adjustProspectusTagAlreadySent = true
        val event = AdjustEvent(if (isDebugMode) ADJUST_PROSPECTUS_EVENT_DEBUG else ADJUST_PROSPECTUS_EVENT_RELEASE)
        trackEvent(event)
    }

    fun adjustFidCreationTag() {
        val event = AdjustEvent(if (isDebugMode) ADJUST_FID_CREATION_EVENT_DEBUG else ADJUST_FID_CREATION_EVENT_RELEASE)
        trackEvent(event)
    }

    fun adjustFidLinkingTag() {
        val event = AdjustEvent(if (isDebugMode) ADJUST_FID_LINKING_EVENT_DEBUG else ADJUST_FID_LINKING_EVENT_RELEASE)
        trackEvent(event)
    }

    fun adjustFirstOrderTag() {
        val event = AdjustEvent(if (isDebugMode) ADJUST_FIRST_ORDER_EVENT_DEBUG else ADJUST_FIRST_ORDER_EVENT_RELEASE)
        trackEvent(event)
    }

    init {
        DidomiFeatureFlipping.adjustEnabledListener = {
            if (it) {
                queueEvents.forEach {
                    Adjust.trackEvent(it)
                }
                queueEvents.clear()
            }
        }
    }

    private fun trackEvent(event: AdjustEvent) {
        onlinePreferences.getAuthProfile()?.accountId?.let {
            event.addCallbackParameter(USER_ID_KEY, it)
        }
        if (DidomiFeatureFlipping.adjustEnabled) {
            Adjust.trackEvent(event)
        } else {
            queueEvents.add(event)
        }
    }

    private val queueEvents = ArrayList<AdjustEvent>()
}