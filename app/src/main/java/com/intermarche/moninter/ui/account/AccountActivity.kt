package com.intermarche.moninter.ui.account

import android.app.Activity
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.intentFor

class AccountActivity : NavigableActivity(R.layout.account_activity, 4) {

    companion object {
        fun start(source: Activity) {
            source.startActivity(source.intentFor<AccountActivity>())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.account_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(true)
    }
}