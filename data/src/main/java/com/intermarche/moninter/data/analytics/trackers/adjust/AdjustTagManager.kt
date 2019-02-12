package com.intermarche.moninter.data.analytics.trackers.adjust

import com.adjust.sdk.AdjustEvent
import com.adjust.sdk.Adjust



class AdjustTagManager {

    fun orderRecap(amount: Double, orderId: String) {
        val orderRecapEvent = AdjustEvent("bj8gxy")
        Adjust.trackEvent(orderRecapEvent)

        val revenueEvent = AdjustEvent("dicgac")
        revenueEvent.setRevenue(amount, "EUR")
        revenueEvent.setOrderId(orderId)
        Adjust.trackEvent(revenueEvent)
    }

    fun signUpSuccess() {
        val event = AdjustEvent("esf1ij")
        Adjust.trackEvent(event)
    }

    fun signInSuccess() {
        val event = AdjustEvent("75cbjq")
        Adjust.trackEvent(event)
    }

    fun addToCart() {
        val event = AdjustEvent("mqtddc")
        Adjust.trackEvent(event)
    }
}
