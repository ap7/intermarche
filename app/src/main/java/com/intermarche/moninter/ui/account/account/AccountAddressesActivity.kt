package com.intermarche.moninter.ui.account.account

import android.app.Activity
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.R.layout
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import javax.inject.Inject

class AccountAddressesActivity : NavigableActivity(layout.account_addresses_activity, 4) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountAddressesActivity>()
    }

    @Inject lateinit var accountAddressesViewModel: AccountAddressesViewModel
    private val addresses by lazy {
        rootView().let {
            AccountAddressesView(findViewById(id.account_addresses_list))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signUpComponent().inject(this)

        supportActionBar?.let {
            it.setDisplayHomeAsUpEnabled(true)
        }
    }

    override fun onResume() {
        super.onResume()
        accountAddressesViewModel.userProfile.getAccount()?.let {
            addresses.setData(listOf(UiAddressHeaderItem(getString(R.string.account_addresses_billing_address)),
                                     UiAddressItem(it.address!!, it.postCode!!, it.city!!, it.country!!.label),
                                     UiAddressHeaderItem(getString(R.string.account_addresses_delivery_addresses)),
                                     UiNoAddressItem()))
        }
    }

    override fun onBackPressed() {
        finish()
    }
}