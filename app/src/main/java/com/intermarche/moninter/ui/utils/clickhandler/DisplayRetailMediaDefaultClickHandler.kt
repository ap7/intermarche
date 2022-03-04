package com.intermarche.moninter.ui.utils.clickhandler

import android.content.Context
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.retailmedia.RetailMediaAdFormat

fun RetailMediaAdFormat.handleDisplayRetailMediaClick(
    context: Context,
    tagManager: TagManager,
    shopId: String,
    fromCalled: TagManager.RetailMediaFromCalled
) {
    tagManager.sendRetailMediaClick(
        context = context,
        retailMediaAd = this.retailMediaAd,
        from = fromCalled
    )
    context.handleShopRedirection(shopId)
}
