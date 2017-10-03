package com.intermarche.moninter.ui.account.loyalty

import android.os.Bundle
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R

class LoyaltyTosActivity : BaseActivity(R.layout.loyalty_association_activity) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.loyalty_toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }
}