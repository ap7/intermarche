package com.intermarche.moninter.ui.utils.clickhandler

import android.content.Context
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.retailmedia.RetailMediaAdFormat

fun RetailMediaAdFormat.handleDisplayRetailMediaClick(
    context: Context,
    tagManager: TagManager,
    shopId: String
) {
    tagManager.sendRetailMediaUrlTags(this.retailMediaAd.clickTrackers)
    context.handleShopRedirection(shopId)
}
