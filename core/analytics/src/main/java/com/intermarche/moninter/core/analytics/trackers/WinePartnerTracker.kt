package com.intermarche.moninter.core.analytics.trackers

import com.intermarche.moninter.core.analytics.OrderPurchaseTagInfos

interface WinePartnerTracker {
    fun trackWineProposalImpression()

    fun trackPurchaseEnds(orderPurchaseTagInfos: OrderPurchaseTagInfos)
}
