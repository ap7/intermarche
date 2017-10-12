package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.data.UserProfile
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class LoyaltyActivity : NavigableActivity(R.layout.loyalty_activity, 3) {

    @Inject lateinit var userProfile: UserProfile

    companion object {
        fun createIntent(source: Activity) = source.intentFor<LoyaltyActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        setSupportActionBar(findViewById(R.id.loyalty_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(true)
        if (!userProfile.hasLoyaltyCard()) {
            if (!userProfile.isLoyaltyPending()) {
                goTo(LoyaltySetupActivity.createIntent(this))
            } else {
                goTo(LoyaltyPendingActivity.createIntent(this))
            }
        }
    }
}