package com.intermarche.moninter.ui

import android.app.Activity
import com.intermarche.moninter.ui.account.AccountActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.search.SearchActivity

object NavigationBehaviour {

    fun changeTab(source: Activity, destinationPosition: Int) {

        when (destinationPosition) {
            0 -> if (source !is HomeActivity) HomeActivity.start(source)
            1 -> if (source !is SearchActivity) SearchActivity.start(source)
            2 -> if (source !is FavouriteActivity) FavouriteActivity.start(source)
            3 -> if (source !is LoyaltyActivity) LoyaltyActivity.start(source)
            4 -> if (source !is AccountActivity) AccountActivity.start(source)
        }

    }

    fun onBackPressed(source: Activity) {
        source.finishAffinity()
    }
}