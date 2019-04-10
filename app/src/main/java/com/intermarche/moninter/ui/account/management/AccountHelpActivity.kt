package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.system.createDialerIntent
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.android.synthetic.main.account_help_activity.*
import javax.inject.Inject


class AccountHelpActivity : NavigableActivity(R.layout.account_help_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountHelpActivity>()
    }

    //================================================
    // Field
    //================================================

    @Inject override lateinit var tagManager: TagManager

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        account_help_call_img.setOnClickListener { makeCall() }
        call_help_button.setOnClickListener { makeCall() }
        send_message_help_button.setOnClickListener { launchContactSavActivity() }
        help_version_text.text = resources.getString(R.string.app_version, BuildConfig.HEADER_VERSION)
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendAccountHelpAndContactViewTag()
    }

    //================================================
    // Private method
    //================================================

    private fun makeCall() {
        startActivity(createDialerIntent(getString(R.string.account_help_call_phone_number)))
    }

    private fun launchContactSavActivity() {
        goTo(AccountSavThemesActivity.createIntent(this))
    }
}
