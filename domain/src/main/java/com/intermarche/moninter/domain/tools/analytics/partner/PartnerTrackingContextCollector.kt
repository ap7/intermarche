package com.intermarche.moninter.domain.tools.analytics.partner

import androidx.annotation.WorkerThread

interface PartnerTrackingContextCollector {

    companion object {
        lateinit var defaultTrackingProvider: PartnerTrackingContextCollector
    }

    @WorkerThread
    fun generateTrackingData(originType: OriginType? = null, sponsorShipTag: String? = null)

    @WorkerThread
    fun retrieveTrackingValues(): Map<String, String>

    @WorkerThread
    fun recycle()
}

sealed class OriginType(val key: String) {
    object Search : OriginType(key = "SEARCH")
    object ListProduct : OriginType(key = "LIST_PRODUCT")
    object Product : OriginType(key = "PRODUCT")
    object AddToBasket : OriginType(key = "ADD_TO_BASKET")
    object Purchase : OriginType(key = "PURCHASE")
}
