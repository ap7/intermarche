package com.intermarche.moninter.ui

import android.app.Activity
import com.intermarche.moninter.ui.NavigableActivity.Type
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.utils.goTo

object NavigationBehaviour {

    fun changeTab(source: Activity, destinationPosition: Int) {
        BottomNavBarHelper.resolveTypeForPosition(destinationPosition)?.let {
            when (it) {
                Type.STORE -> source.goTo(HomeActivity.createIntent(source))
                Type.SHELVES -> source.goTo(ProductUniversesActivity.createIntent(source))
                Type.FAVOURITES -> source.goTo(FavouriteActivity.createIntent(source))
                Type.LOYALTY -> source.goTo(LoyaltyActivity.createIntent(source))
                Type.ACCOUNT -> source.goTo(AccountActivity.createIntent(source))
            }
        }
    }

    fun onBackPressed(source: Activity) {
        source.finishAffinity()
    }
}
