package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAccountAddressesViewTag
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import javax.inject.Inject

class AccountAddressesActivity : NavigableActivity(R.layout.account_addresses_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountAddressesActivity>()
    }

    //================================================
    // Fields
    //================================================

    @Inject lateinit var accountAddressesViewModel: AccountAddressesViewModel
    @Inject lateinit var tagManager: TagManager


    private val addresses by unsafeLazy {
        AccountAddressesViewManager(findViewById(R.id.account_addresses_list),
                                    findViewById(R.id.account_addresses_empty_group))
    }

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signUpComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        findViewById<Button>(R.id.account_addresses_empty_button).setOnClickListener { goTo(AccountCompletionActivity.createIntent(this), COMPLETE_FORM_REQUEST_CODE) }
    }

    override fun onResume() {
        super.onResume()
        addresses.setData(accountAddressesViewModel.userProfile.getAccount()?.address, emptyList<Account.Address>())

        tagManager.sendAccountAddressesViewTag()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == COMPLETE_FORM_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            displaySnackbar(R.string.full_form_submit_success_message, Snackbar.LENGTH_LONG)
        }
    }
}

private const val COMPLETE_FORM_REQUEST_CODE = 15
