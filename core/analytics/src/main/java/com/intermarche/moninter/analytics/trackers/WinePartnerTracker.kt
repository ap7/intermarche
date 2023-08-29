package com.intermarche.moninter.analytics.trackers

import com.intermarche.moninter.analytics.pdm.OrderPurchaseTagInfos

interface WinePartnerTracker {
    fun trackWineProposalImpression()

    fun trackPurchaseEnds(orderPurchaseTagInfos: OrderPurchaseTagInfos)
}
