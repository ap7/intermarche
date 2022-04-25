package com.intermarche.moninter.ui.shared.views

import android.app.Activity
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.goTo

fun Activity.onUniversesClicked(universes: ProductCategory) {
    universes.shopId?.let {
        goTo(ShopActivity.createIntent(this, it))
    } ?: kotlin.run {
        goTo(ProductShelvesActivity.createIntent(this, universes))
    }
}
