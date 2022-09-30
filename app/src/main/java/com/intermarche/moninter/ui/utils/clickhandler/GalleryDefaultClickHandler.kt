package com.intermarche.moninter.ui.utils.clickhandler

import android.app.Activity
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.goTo

fun Activity.onGallerieSelected(
    homeShop: HomeShop,
    from: TagManager.GALLERIES_FROM_CALLED,
    tagManager: TagManager
) {
    tagManager.sendGallerieClickECom(homeShop, from)
    goTo(
        ShopActivity.createIntent(
            this,
            homeShop.shopId,
            homeShop.images.headerImageUrl
        )
    )
}
