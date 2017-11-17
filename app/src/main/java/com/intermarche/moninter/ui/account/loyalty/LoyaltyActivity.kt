package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class LoyaltyActivity : NavigableActivity(R.layout.loyalty_activity, Type.LOYALTY, true) {

    @Inject lateinit var userProfile: UserProfile

    companion object {
        fun createIntent(source: Activity) = source.intentFor<LoyaltyActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        if (!userProfile.hasLoyaltyCard()) {
            if (!userProfile.isLoyaltyPending()) {
                goTo(LoyaltySetupActivity.createIntent(this))
            } else {
                goTo(LoyaltyPendingActivity.createIntent(this))
            }
        }
    }
}