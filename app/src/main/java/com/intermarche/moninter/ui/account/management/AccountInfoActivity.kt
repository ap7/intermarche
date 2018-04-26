package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAccountInfoViewTag
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.address.AccountAddressesActivity
import com.intermarche.moninter.ui.account.management.profile.AccountProfileActivity
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountInfoActivity : NavigableActivity(R.layout.account_info_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountInfoActivity>()
    }

    //================================================
    // Fields
    //================================================

    @Inject override lateinit var tagManager: TagManager

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<View>(R.id.account_info_item_profile).setOnClickListener {
            goTo(AccountProfileActivity.createIntent(this),
                 AccountProfileActivity.PROFILE_REQUEST_CODE)
        }
        findViewById<View>(R.id.account_info_item_addresses).setOnClickListener { goTo(AccountAddressesActivity.createIntent(this)) }

        findViewById<View>(R.id.account_info_item_credentials).setOnClickListener { goTo(AccountCredentialsActivity.createIntent(this)) }
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendAccountInfoViewTag()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (AccountProfileActivity.PROFILE_REQUEST_CODE == requestCode && Activity.RESULT_OK == resultCode) {
            displaySnackbar(R.string.account_profile_update_success, Snackbar.LENGTH_LONG, contentView)
        }
    }
}
