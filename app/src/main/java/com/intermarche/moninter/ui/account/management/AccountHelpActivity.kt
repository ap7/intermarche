package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.system.createDialerIntent
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.sav.AccountSavThemesActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.account_help_activity.*
import javax.inject.Inject


class AccountHelpActivity : NavigableActivity(R.layout.account_help_activity, Type.ACCOUNT) {

    companion object {
        const val NOT_LOGON_USER_UI = "not_logon_user_ui"
        fun createIntent(source: Context, notLogOnUserUi: Boolean = false) = source.intentFor<AccountHelpActivity>().apply {
            putExtra(NOT_LOGON_USER_UI, notLogOnUserUi)
        }
    }

    var alertDialog: androidx.appcompat.app.AlertDialog? = null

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
        val notLogOnUserUi = intent?.extras?.getBoolean(NOT_LOGON_USER_UI, false) ?: false
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        account_help_call_img.setOnClickListener { makeCall() }
        if (notLogOnUserUi) {
            call_help_button.go()
            send_message_help_button.go()
        } else {
            call_help_button.show()
            send_message_help_button.show()
            call_help_button.setOnClickListener { makeCall() }
            send_message_help_button.setOnClickListener { launchContactSavActivity() }
        }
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
        goTo(AccountSavThemesActivity.createIntent(this), AccountSavThemesActivity.REQUEST_SHOW_SAV)
    }

    override fun onPause() {
        super.onPause()
        alertDialog?.let {
            if (it.isShowing) {
                it.dismiss()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if ((requestCode == AccountSavThemesActivity.REQUEST_SHOW_SAV) && (resultCode == Activity.RESULT_OK)) {
            showPopUpSucceedMessageSent()
        }

    }


    private fun showPopUpSucceedMessageSent() {
        alertDialog = showAlertDialog {
            setIcon(R.drawable.ic_message_sent_sav)
            setTitle(getString(R.string.pop_up_title_message_sent))
            setMessage(getString(R.string.pop_up_message_sent_message))
            setPositiveButton("OK") { _, _ ->
                alertDialog?.dismiss()
            }
        }
    }
}
