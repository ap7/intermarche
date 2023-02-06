package com.intermarche.moninter.ui.wine

import com.intermarche.moninter.analytics.OrderPurchaseTag

interface WinePartnerProvider {

    fun showWineProposal(
        idCategory: String? = null,
        idFamille: String? = null,
        idShop: String? = null
    ): Boolean

    fun trackPurchaseEnds(orderPurchaseTag: OrderPurchaseTag)
}
