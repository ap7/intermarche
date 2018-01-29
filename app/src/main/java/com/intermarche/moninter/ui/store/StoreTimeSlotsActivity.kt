package com.intermarche.moninter.ui.store

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.intentFor


class StoreTimeSlotsActivity : BaseActivity(R.layout.store_time_slots_activity) {

    companion object {
        fun createIntent(source: Activity): Intent = source.intentFor<StoreTimeSlotsActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

}
