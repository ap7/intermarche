package com.intermarche.moninter.ui.account.loyalty

import android.os.Bundle
import com.intermarche.moninter.ui.BaseActivity

abstract class LoyaltyFlowActivity(layoutId: Int) : BaseActivity(layoutId) {
    companion object {
        const val IS_FLOW_ACCOUNT_CREATION = "is_flow_account_creation"
        const val FLOW_EXPRESS = "flowExpress"
    }

    abstract var viewModel: LoyaltyFlowViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    protected fun isFlowExpress() =
        intent.extras?.getBoolean(FLOW_EXPRESS, false) ?: false
}
