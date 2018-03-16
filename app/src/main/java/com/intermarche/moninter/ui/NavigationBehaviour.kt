package com.intermarche.moninter.ui

import android.app.Activity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyAuthenticationActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyPendingActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltySetupActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.address.AccountAddressesActivity
import com.intermarche.moninter.ui.account.management.AccountAuthenticationActivity
import com.intermarche.moninter.ui.account.management.AccountCredentialsActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.account.management.AccountInfoActivity
import com.intermarche.moninter.ui.account.management.AccountOrdersActivity
import com.intermarche.moninter.ui.account.management.AccountProfileActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.ui.product.families.view.ProductFamiliesActivity
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.utils.goTo

object NavigationBehaviour {

    fun changeTab(source: Activity, destinationPosition: Int) {
        when (destinationPosition) {
            0 -> if (source !is HomeActivity) source.goTo(HomeActivity.createIntent(source))
            1 -> if (source !is ProductUniversesActivity
                    && source !is SearchActivity
                    && source !is ProductShelvesActivity
                    && source !is ProductFamiliesActivity) source.goTo(ProductUniversesActivity.createIntent(source))
            2 -> if (source !is FavouriteActivity) source.goTo(FavouriteActivity.createIntent(source))
            3 -> if (source !is LoyaltyActivity
                    && source !is LoyaltyAuthenticationActivity
                    && source !is LoyaltySetupActivity
                    && source !is LoyaltyPendingActivity) source.goTo(LoyaltyActivity.createIntent(source, false))
            4 -> if (source !is AccountActivity
                    && source !is AccountProfileActivity
                    && source !is AccountInfoActivity
                    && source !is AccountAddressesActivity
                    && source !is AccountOrdersActivity
                    && source !is AccountHelpActivity
                    && source !is AccountCredentialsActivity
                    && source !is AccountAuthenticationActivity) source.goTo(AccountActivity.createIntent(source, false))
        }
    }

    fun onBackPressed(source: Activity) {
        source.finishAffinity()
    }
}