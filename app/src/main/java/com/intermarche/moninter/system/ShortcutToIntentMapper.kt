package com.intermarche.moninter.system

import android.app.Activity
import android.content.Intent
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import timber.log.Timber

class ShortcutToIntentMapper(val activity: Activity, val shortcut: String?) {
    companion object {
        const val SHORTCUT_ACTION_LOYALTY = "shortcut.action.loyalty"
        const val SHORTCUT_ACTION_SHELF = "shortcut.action.shelf"
        const val SHORTCUT_ACTION_PROMO = "shortcut.action.promo"
        const val SHORTCUT_ACTION_SEARCH = "shortcut.action.search"
        const val SHORTCUT_ACTION_BASKET = "shortcut.action.basket"
    }

    val redirectionIntent: Intent?
        get() {
            return when (shortcut) {
                SHORTCUT_ACTION_LOYALTY -> {
                    Timber.i("loyalty")
                    return AccountAdvantagesActivity.createIntent(activity)
                }
                SHORTCUT_ACTION_SHELF -> {
                    Timber.i("shelf")
                    ProductUniversesActivity.createIntent(activity)
                }
                SHORTCUT_ACTION_PROMO -> {
                    Timber.i("promo")
                    GalleriesActivity.createIntent(activity)
                }
                SHORTCUT_ACTION_SEARCH -> {
                    Timber.i("search")
                    SearchActivity.createIntent(activity)
                }
                SHORTCUT_ACTION_BASKET -> {
                    Timber.i("basket")
                    ShoppingCartActivity.createIntent(activity)
                }
                else -> {
                    Timber.e("Undefined shortcut: $shortcut")
                    null
                }
            }
        }
}
