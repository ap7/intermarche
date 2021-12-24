package com.intermarche.moninter.analytics.trackers.adjust

import com.adjust.sdk.Adjust
import com.adjust.sdk.AdjustEvent
import com.intermarche.moninter.analytics.TagDebug
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping

class AdjustTagManager(val onlinePreferences: OnlinePreferences, val isDebugMode: Boolean) {
    companion object {
        const val USER_ID_KEY = "user_id"

        private const val ADJUST_PROSPECTUS_EVENT_DEBUG = "hpt7ke"
        private const val ADJUST_FID_CREATION_EVENT_DEBUG = "966ylg"
        private const val ADJUST_FID_LINKING_EVENT_DEBUG = "8ysnua"
        private const val ADJUST_FIRST_ORDER_EVENT_DEBUG = "q1v5tq"
        private const val ADJUST_ORDER_RECAP_EVENT_DEBUG = "bj8gxy"
        private const val ADJUST_REVENUE_EVENT_DEBUG = "dicgac"
        private const val ADJUST_SIGN_UP_EVENT_DEBUG = "esf1ij"
        private const val ADJUST_SIGN_IN_EVENT_DEBUG = "75cbjq"
        private const val ADJUST_ADD_TO_CART_EVENT_DEBUG = "mqtddc"
        private const val ADJUST_ADD_TO_MKP_CART_EVENT_DEBUG = "riv1qd"
        private const val ADJUST_ORDER_RECAP_MKP_EVENT_DEBUG = "xgi0qz"

        private const val ADJUST_PROSPECTUS_EVENT_RELEASE = "z8g9jr"
        private const val ADJUST_FID_CREATION_EVENT_RELEASE = "d74idn"
        private const val ADJUST_FID_LINKING_EVENT_RELEASE = "f7d5c6"
        private const val ADJUST_FIRST_ORDER_EVENT_RELEASE = "nfp9z3"
        private const val ADJUST_ORDER_RECAP_EVENT_RELEASE = "op9k3a"
        private const val ADJUST_REVENUE_EVENT_RELEASE = "n8xs0u"
        private const val ADJUST_SIGN_UP_EVENT_RELEASE = "dyb474"
        private const val ADJUST_SIGN_IN_EVENT_RELEASE = "rrifgb"
        private const val ADJUST_ADD_TO_CART_EVENT_RELEASE = "coad3r"
        private const val ADJUST_ADD_TO_MKP_CART_EVENT_RELEASE = "reldao"
        private const val ADJUST_ORDER_RECAP_MKP_EVENT_RELEASE = "ai29er"
    }

    fun getDebugger() = tagDebug

    private val tagDebug = object : TagDebug<Pair<String, List<String>>>() {
        override val debugger = "ADJUST"
        override fun Pair<String, List<String>>.format(): Pair<String, List<String>> = this
    }

    var adjustProspectusTagAlreadySent = false

    fun orderRecap(amount: Double, orderId: String) {
        trackEvent(
            "Order",
            if (isDebugMode) ADJUST_ORDER_RECAP_EVENT_DEBUG else ADJUST_ORDER_RECAP_EVENT_RELEASE
        )

        val eventToken =
            if (isDebugMode) ADJUST_REVENUE_EVENT_DEBUG else ADJUST_REVENUE_EVENT_RELEASE
        val revenueEvent = AdjustEvent(eventToken)
        revenueEvent.setRevenue(amount, "EUR")
        revenueEvent.setOrderId(orderId)
        trackEvent(revenueEvent)
        tagDebug.addTag(
            "REVENUE_EVENT" to listOf(
                "Event token: $eventToken",
                "Amount: $amount EUR",
                "Order Id: $orderId"
            )
        )
    }

    fun signUpSuccess() {
        trackEvent(
            "Sign up",
            if (isDebugMode) ADJUST_SIGN_UP_EVENT_DEBUG else ADJUST_SIGN_UP_EVENT_RELEASE
        )
    }

    fun signInSuccess() {
        trackEvent(
            "Sign in",
            if (isDebugMode) ADJUST_SIGN_IN_EVENT_DEBUG else ADJUST_SIGN_IN_EVENT_RELEASE
        )
    }

    fun addToCart() {
        trackEvent(
            "Add to cart",
            if (isDebugMode) ADJUST_ADD_TO_CART_EVENT_DEBUG else ADJUST_ADD_TO_CART_EVENT_RELEASE
        )
    }

    fun addToMKPCart() {
        trackEvent(
            "Add to MKP cart",
            if (isDebugMode) ADJUST_ADD_TO_MKP_CART_EVENT_DEBUG else ADJUST_ADD_TO_MKP_CART_EVENT_RELEASE
        )
    }

    fun onMKPRecap() {
        trackEvent(
            "MKP Recap",
            if (isDebugMode) ADJUST_ORDER_RECAP_MKP_EVENT_DEBUG else ADJUST_ORDER_RECAP_MKP_EVENT_RELEASE
        )
    }

    fun adjustProspectusTag() {
        if (adjustProspectusTagAlreadySent) {
            return
        }
        adjustProspectusTagAlreadySent = true
        trackEvent(
            "Prospectus",
            if (isDebugMode) ADJUST_PROSPECTUS_EVENT_DEBUG else ADJUST_PROSPECTUS_EVENT_RELEASE
        )
    }

    fun adjustFidCreationTag() {
        trackEvent(
            "Fid creation",
            if (isDebugMode) ADJUST_FID_CREATION_EVENT_DEBUG else ADJUST_FID_CREATION_EVENT_RELEASE
        )
    }

    fun adjustFidLinkingTag() {
        trackEvent(
            "Fid linking",
            if (isDebugMode) ADJUST_FID_LINKING_EVENT_DEBUG else ADJUST_FID_LINKING_EVENT_RELEASE
        )
    }

    fun adjustFirstOrderTag() {
        trackEvent(
            "First order",
            if (isDebugMode) ADJUST_FIRST_ORDER_EVENT_DEBUG else ADJUST_FIRST_ORDER_EVENT_RELEASE
        )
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

    private fun trackEvent(eventName: String, eventToken: String) {
        tagDebug.addTag(eventName to listOf("Event Token: $eventToken"))
        trackEvent(AdjustEvent(eventToken))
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
