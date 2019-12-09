package com.intermarche.moninter.analytics.trackers.adjust

import com.adjust.sdk.Adjust
import com.adjust.sdk.AdjustEvent
import com.intermarche.moninter.data.analytics.trackers.DidomiFeatureFlipping


class AdjustTagManager(private val configuration: AdjustTagManagerConfig) {


    fun orderRecap(amount: Double, orderId: String) {
        val orderRecapEvent = AdjustEvent(configuration.orderRecapEventValue)
        Adjust.trackEvent(orderRecapEvent)

        val revenueEvent = AdjustEvent(configuration.revenueEventValue)
        revenueEvent.setRevenue(amount, "EUR")
        revenueEvent.setOrderId(orderId)
        if (DidomiFeatureFlipping.adjustEnabled) {
            Adjust.trackEvent(revenueEvent)
        } else {
            queueEvents.add(revenueEvent)
        }
    }

    fun signUpSuccess() {
        val event = AdjustEvent(configuration.signUpEventValue)
        if (DidomiFeatureFlipping.adjustEnabled) {
            Adjust.trackEvent(event)
        } else {
            queueEvents.add(event)
        }
    }

    fun signInSuccess() {
        val event = AdjustEvent(configuration.signInEventValue)
        if (DidomiFeatureFlipping.adjustEnabled) {
            Adjust.trackEvent(event)
        } else {
            queueEvents.add(event)
        }
    }

    fun addToCart() {
        val event = AdjustEvent(configuration.addToCartEventValue)
        if (DidomiFeatureFlipping.adjustEnabled) {
            Adjust.trackEvent(event)
        } else {
            queueEvents.add(event)
        }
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

    private val queueEvents = ArrayList<AdjustEvent>()
}

data class AdjustTagManagerConfig(val orderRecapEventValue: String, val revenueEventValue: String, val signUpEventValue: String, val signInEventValue: String, val addToCartEventValue: String)
