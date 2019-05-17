package com.intermarche.moninter.ui

import android.app.Activity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.home.v2.AcceuilActivity
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.utils.goTo


object NavigationBehaviour {

    fun changeTab(source: Activity, destinationPosition: Int) {
        when (destinationPosition) {
            //0 -> source.goTo(HomeActivity.createIntent(source))
            0 -> source.goTo(AcceuilActivity.createIntent(source))
            1 -> source.goTo(ProductUniversesActivity.createIntent(source))
            2 -> source.goTo(FavouriteActivity.createIntent(source))
            3 -> source.goTo(LoyaltyActivity.createIntent(source))
            4 -> source.goTo(AccountActivity.createIntent(source))
        }
    }

    fun onBackPressed(source: Activity) {
        source.finishAffinity()
    }
}