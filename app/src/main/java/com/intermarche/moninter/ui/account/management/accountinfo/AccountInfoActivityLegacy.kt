package com.intermarche.moninter.ui.account.management.accountinfo

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.address.AccountAddressesActivity
import com.intermarche.moninter.ui.account.management.credential.AccountCredentialsInfosActivity
import com.intermarche.moninter.ui.account.management.profile.AccountProfileActivity
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class AccountInfoActivityLegacy :
    NavigableActivity(R.layout.account_info_activity_legacy, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountInfoActivityLegacy>()
    }

    // ================================================
    // Fields
    // ================================================

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<View>(R.id.account_info_item_profile).setOnClickListener {
            goTo(
                AccountProfileActivity.createIntent(this),
                AccountProfileActivity.PROFILE_REQUEST_CODE
            )
        }
        findViewById<View>(R.id.account_info_item_addresses).setOnClickListener {
            goTo(
                AccountAddressesActivity.createIntent(this)
            )
        }

        findViewById<View>(R.id.account_info_item_credentials).setOnClickListener {
            goTo(
                AccountCredentialsInfosActivity.createIntent(this)
            )
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (AccountProfileActivity.PROFILE_REQUEST_CODE == requestCode &&
            Activity.RESULT_OK == resultCode
        ) {
            displaySnackbar(
                messageRes = R.string.account_profile_update_success,
                duration = Snackbar.LENGTH_LONG,
                view = contentView
            )
        }
    }
}
