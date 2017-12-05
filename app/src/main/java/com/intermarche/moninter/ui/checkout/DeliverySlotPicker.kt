package com.intermarche.moninter.ui.checkout

import android.app.Activity
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.intentFor

class DeliverySlotPicker : BaseActivity(R.layout.delivery_slot_picker_activity) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<DeliverySlotPicker>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

}