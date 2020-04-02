package com.intermarche.moninter.ui.splash.view

import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.loyalty.FullScreenLoyaltyCardActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.onboarding.OnboardingActivity
import com.intermarche.moninter.ui.splash.SplashViewModel
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.monInterApplication
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.splash_fid_layout.*
import kotlinx.android.synthetic.main.splash_screen_layout.*
import javax.inject.Inject

abstract class SplashFidHelperActivity(layoutId: Int = 0) : BaseAppLauncherActivity(layoutId) {

    abstract val onFidClosed: (() -> Unit)?


    companion object {
        const val LOYALTY_CLOSED = 12
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        manageLoyaltyCard()
    }

    private fun manageLoyaltyCard() {
        val cardNumber = viewModel.getUserCardNumber()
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
            onFidClosed?.invoke()
        } else super.onActivityResult(requestCode, resultCode, data)
    }


}

abstract class BaseAppLauncherActivity(layoutId: Int) : BaseActivity(layoutId) {
    @Inject lateinit var viewModel: SplashViewModel
    var couldLaunchNextActivity: Boolean = true
    fun lunchApp() {
        if (!couldLaunchNextActivity || isCheckVersionServiceEmitting) {
            return
        }
        monInterApplication.initApp()
        if (viewModel.shouldShowOnBoarding()) {
            goTo(OnboardingActivity.createIntent(this), OnboardingActivity.SHOW_ON_BOARDING_REQUEST)
        } else {
            manageRedirectionWhenNoOnboarding()
        }
        shouldShowDidomi = true
    }

    fun manageRedirectionWhenNoOnboarding() {
        if (viewModel.isFreshVisitor) {
            goTo(WelcomeActivity.createIntent(this))
        } else {
            goTo(HomeActivity.createIntent(this))
        }
        finish()
    }
}