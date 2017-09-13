package com.intermarche.moninter.ui.account

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.intentFor

class AccountActivity : NavigableActivity(R.layout.account_activity, 4) {

    companion object {
        fun start(source: Activity) {
            val intent = source.intentFor<AccountActivity>().apply {
                addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            }
            source.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.account_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(true)
    }
}