package com.intermarche.moninter.analytics.trackers.adjust

import com.adjust.sdk.Adjust
import com.adjust.sdk.AdjustEvent
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.tools.featureflipping.DidomiFeatureFlipping


class AdjustTagManager(private val configuration: AdjustTagManagerConfig, val onlinePreferences: OnlinePreferences) {
    companion object {
        const val USER_ID_KEY = "user_id"
    }

    fun orderRecap(amount: Double, orderId: String) {
        val orderRecapEvent = AdjustEvent(configuration.orderRecapEventValue)
        Adjust.trackEvent(orderRecapEvent)

        val revenueEvent = AdjustEvent(configuration.revenueEventValue)
        revenueEvent.setRevenue(amount, "EUR")
        revenueEvent.setOrderId(orderId)
        trackEvent(revenueEvent)

    }

    fun signUpSuccess() {
        val event = AdjustEvent(configuration.signUpEventValue)
        trackEvent(event)

    }

    fun signInSuccess() {
        val event = AdjustEvent(configuration.signInEventValue)
        trackEvent(event)
    }

    fun addToCart() {
        val event = AdjustEvent(configuration.addToCartEventValue)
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

data class AdjustTagManagerConfig(val orderRecapEventValue: String, val revenueEventValue: String, val signUpEventValue: String, val signInEventValue: String, val addToCartEventValue: String)
