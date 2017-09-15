package com.intermarche.moninter.ui.loyalty

import android.app.Activity
import android.os.Bundle
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.intentFor

class LoyaltyCardCreationActivity : BaseActivity(R.layout.loyalty_no_auth_activity) {

    companion object {
        fun start(source: Activity) {
            source.startActivity(source.intentFor<LoyaltyCardCreationActivity>())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.loyalty_toolbar))
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(true)
            setDisplayHomeAsUpEnabled(true)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

}