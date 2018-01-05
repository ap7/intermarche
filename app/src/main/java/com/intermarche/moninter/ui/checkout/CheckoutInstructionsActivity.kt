package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.intentFor

class CheckoutInstructionsActivity : BaseActivity(R.layout.checkout_instructions_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<CheckoutInstructionsActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp() = finish().let { true }
}