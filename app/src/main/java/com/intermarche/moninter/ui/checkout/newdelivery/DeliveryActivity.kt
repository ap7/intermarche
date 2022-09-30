package com.intermarche.moninter.ui.checkout.newdelivery

import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.injector

class DeliveryActivity : BaseActivity(R.layout.delivery_activity) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.checkoutComponent().inject(this)
    }

    override fun onBackPressed() {
        injector.releaseCheckoutComponent()
        setResult(RESULT_CANCELED)
        finish()
        super.onBackPressed()
    }
}
