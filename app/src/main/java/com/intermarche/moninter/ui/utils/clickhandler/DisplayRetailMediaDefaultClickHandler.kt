package com.intermarche.moninter.ui.utils.clickhandler

import android.content.Context
import com.intermarche.moninter.core.analytics.RetailMediaFromCalled
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.retailmedia.RetailMediaAdFormat

fun RetailMediaAdFormat.handleDisplayRetailMediaClick(
    context: Context,
    tagManager: TagManager,
    shopId: String,
    fromCalled: RetailMediaFromCalled,
    auctionId: String?,
) {
    tagManager.sendRetailMediaClick(
        retailMediaAd = this.retailMediaAd,
        from = fromCalled,
    )
    context.handleShopRedirection(shopId, auctionId)
}
