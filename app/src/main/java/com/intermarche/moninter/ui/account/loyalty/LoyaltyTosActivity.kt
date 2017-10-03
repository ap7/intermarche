package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class LoyaltyTosActivity : LoyaltyFlowActivity(R.layout.loyalty_tos_activity) {

    @Inject override lateinit var viewModel: LoyaltyViewModel

    companion object {
        fun createIntent(source: Context) = source.intentFor<LoyaltyTosActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.loyalty_toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }
}