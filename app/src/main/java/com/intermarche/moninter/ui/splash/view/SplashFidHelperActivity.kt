package com.intermarche.moninter.ui.splash.view

import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.loyalty.FullScreenLoyaltyCardActivity
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.splash_fid_layout.*
import kotlinx.android.synthetic.main.splash_screen_layout.*
import javax.inject.Inject

abstract class SplashFidHelperActivity(layoutId: Int) : BaseActivity(layoutId) {

    @Inject lateinit var userProfile: UserProfile

    abstract val onFidClosed: (() -> Unit)

    var couldLaunchNextActivity: Boolean = true

    companion object {
        const val LOYALTY_CLOSED = 12
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        manageLoyaltyCard()
    }

    private fun manageLoyaltyCard() {
        val cardNumber = userProfile.getAccount()?.loyaltyCard?.cardNumber
        if (cardNumber.isNullOrEmpty()) {
            loyalty_layout.go()
        } else {
            loyalty_layout.show()
            kiwi_barcode.code = cardNumber
        }
        loyalty_layout.setOnClickListener {
            couldLaunchNextActivity = false
            goTo(FullScreenLoyaltyCardActivity.createIntent(this), LOYALTY_CLOSED)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == LOYALTY_CLOSED) {
            couldLaunchNextActivity = true
            onFidClosed.invoke()
        } else super.onActivityResult(requestCode, resultCode, data)
    }
}