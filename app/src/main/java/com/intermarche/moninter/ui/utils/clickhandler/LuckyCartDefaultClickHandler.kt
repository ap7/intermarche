package com.intermarche.moninter.ui.utils.clickhandler

import android.app.Activity
import android.content.Context
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.TYPE_ACTION_BOUTIQUES
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.goTo

@Suppress("NestedBlockDepth")
fun Activity.handleLuckyCartClick(luckyCartAd: LuckyCartAd) {
    luckyCartAd.action?.let { action ->
        action.type?.let { type ->
            when (type) {
                TYPE_ACTION_BOUTIQUES -> {
                    action.ref?.let { shopId ->
                        this.goTo(ShopActivity.createIntent(this, shopId, luckyCartAd.imageUrl))
                    }
                }
                else -> {
                }
            }
        }
    }
}

fun Context.handleShopRedirection(shopId: String, auctionId: String?) {
    startActivity(ShopActivity.createIntent(this, shopId, auctionId = auctionId))
}
