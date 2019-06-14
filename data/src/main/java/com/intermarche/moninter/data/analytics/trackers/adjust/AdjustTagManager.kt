package com.intermarche.moninter.data.analytics.trackers.adjust

import com.adjust.sdk.AdjustEvent
import com.adjust.sdk.Adjust


class AdjustTagManager(val configuration: AdjustTagManagerConfig) {


    fun orderRecap(amount: Double, orderId: String) {
        val orderRecapEvent = AdjustEvent(configuration.orderRecapEventValue)
        Adjust.trackEvent(orderRecapEvent)

        val revenueEvent = AdjustEvent(configuration.revenueEventValue)
        revenueEvent.setRevenue(amount, "EUR")
        revenueEvent.setOrderId(orderId)
        Adjust.trackEvent(revenueEvent)
    }

    fun signUpSuccess() {
        val event = AdjustEvent(configuration.signUpEventValue)
        Adjust.trackEvent(event)
    }

    fun signInSuccess() {
        val event = AdjustEvent(configuration.signInEventValue)
        Adjust.trackEvent(event)
    }

    fun addToCart() {
        val event = AdjustEvent(configuration.addToCartEventValue)
        Adjust.trackEvent(event)
    }
}

data class AdjustTagManagerConfig(val orderRecapEventValue: String, val revenueEventValue: String, val signUpEventValue: String, val signInEventValue: String, val addToCartEventValue: String)
