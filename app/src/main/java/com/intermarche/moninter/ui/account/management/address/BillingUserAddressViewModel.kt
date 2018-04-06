package com.intermarche.moninter.ui.account.management.address

import android.support.annotation.VisibleForTesting
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class BillingUserAddressViewModel(@VisibleForTesting val rawAddress: BillingAddress, private val onEditAddress: (BillingAddress) -> Unit, val title:Int=0,
                                  override val layout: Int = R.layout.account_address_billing, override val variable: Int = BR.model) : AutobindedViewModel {
    val hasTitle = title != 0
    val address = rawAddress.address
    val city = rawAddress.city
    val country = rawAddress.country.label

    fun onEditAddress() = onEditAddress(rawAddress)
}