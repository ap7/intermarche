package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFormActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import javax.inject.Inject

class AccountAddressesActivity : NavigableActivity(R.layout.account_addresses_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountAddressesActivity>()
    }

    @Inject lateinit var accountAddressesViewModel: AccountAddressesViewModel
    private val addresses by unsafeLazy { AccountAddressesViewManager(findViewById(R.id.account_addresses_list),
                                                                      findViewById(R.id.account_addresses_empty_group)) }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signUpComponent().inject(this)

        supportActionBar?.let {
            it.setDisplayHomeAsUpEnabled(true)
        }

        findViewById<Button>(R.id.account_addresses_empty_button).setOnClickListener{ goTo(AccountCompleteFormActivity.createIntent(this)) }
    }

    override fun onResume() {
        super.onResume()
//        if (accountAddressesViewModel.userProfile.getAccount()?.address != null) {
//            addresses.setData(listOf(UiAddressHeaderItem(getString(R.string.account_addresses_billing_address)),
//                                     UiAddressItem(accountAddressesViewModel.userProfile.getAccount()?.address!!),
//                                     UiAddressHeaderItem(getString(R.string.account_addresses_delivery_addresses)),
//                                     UiNoAddressItem()))
//            addresses.showAddresses()
//        }
//        else {
            addresses.hideAddresses()
//        }
    }
}