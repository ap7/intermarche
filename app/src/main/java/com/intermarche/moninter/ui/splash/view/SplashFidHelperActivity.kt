package com.intermarche.moninter.ui.splash.view

import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.domain.auth.ManageAuthUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.account.loyalty.FullScreenLoyaltyCardActivity
import com.intermarche.moninter.ui.splash.BaseAppLauncherActivity
import com.intermarche.moninter.ui.splash.QueueActivity
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.splash_fid_layout.*
import kotlinx.android.synthetic.main.splash_screen_layout.*
import kotlinx.android.synthetic.main.splash_screen_layout.view.*
import javax.inject.Inject

abstract class SplashFidHelperActivity(layoutId: Int = 0) : BaseAppLauncherActivity(layoutId,remoteConfigFetchEnabled= true) {

    abstract val onFidClosed: (() -> Unit)?


    companion object {
        const val LOYALTY_CLOSED = 12
    }

    @Inject lateinit var manageAuthUseCase: ManageAuthUseCase

    private val disposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        manageLoyaltyCard()
        disposable += manageAuthUseCase.updateAuthConfig().subscribe()
    }

    fun onAppVersionChecked() {
        if (couldLaunchNextActivity) {
            if (FeatureFlippingConfig.isQueueitEnabled()) {
                rootView.splash_image?.pauseAnimation()
                goTo(Intent(this, QueueActivity::class.java))
                finish()
            } else {
                lunchApp()
            }
        }
    }

    private fun manageLoyaltyCard() {
        val cardNumber = viewModel.getUserCardNumber()
        if (cardNumber.isNullOrEmpty()) {
            loyalty_layout.go()
        } else {
            loyalty_layout.show()
            kiwi_barcode.code = cardNumber
        }
        loyalty_layout.setOnTouchListener { v, event ->
            if (couldLaunchNextActivity) {
                couldLaunchNextActivity = false
                goTo(FullScreenLoyaltyCardActivity.createIntent(this), LOYALTY_CLOSED)
                return@setOnTouchListener true
            } else {
                return@setOnTouchListener false
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == LOYALTY_CLOSED) {
            couldLaunchNextActivity = true
            onFidClosed?.invoke()
        } else super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendAppLaunchTag()

    }


}
