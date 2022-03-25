package com.intermarche.moninter.ui.account.loyalty

import android.os.Bundle
import com.intermarche.moninter.di.DaggerInjectionException
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.goTo

abstract class LoyaltyFlowActivity(layoutId: Int) : BaseActivity(layoutId) {
    companion object {
        const val IS_FLOW_ACCOUNT_CREATION = "is_flow_account_creation"
    }

    abstract var viewModel: LoyaltyFlowViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            if (viewModel.shouldResetLoyaltyFlow) {
                goTo(LoyaltyActivity.createIntent(this, clearTop = true))
                finish()
            }
        } catch (e: UninitializedPropertyAccessException) {
            throw DaggerInjectionException("You must make injection before calling super.onCreate()").initCause(
                e
            )
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }
}
