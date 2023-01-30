package com.intermarche.moninter.ui.checkout.newdelivery

import android.os.Bundle
import android.os.Parcelable
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.injector
import kotlinx.android.parcel.Parcelize
import proguard.annotation.Keep

class DeliveryActivity : BaseActivity(R.layout.delivery_activity) {

    companion object {
        const val DELIVERY_ERROR = 5
        const val RESULT_RELOAD_DELIVERIES = 6
        const val DELIVERY_ERROR_PARAM = "DELIVERY_ERROR_PARAM"
    }

    @Parcelize
    @Keep
    data class DeliveryError(
        val accessMode: Store.AccessMode,
        val error: DeliveryMethod.Error
    ) : Parcelable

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
