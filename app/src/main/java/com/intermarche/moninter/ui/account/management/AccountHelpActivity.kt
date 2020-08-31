package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Bundle
import android.view.View
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping.isHelpCenterV2Enabled
import com.intermarche.moninter.system.createDialerIntent
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQActivity
import com.intermarche.moninter.ui.account.sav.AccountContactFormThemesActivity
import com.intermarche.moninter.ui.account.sav.AccountSavThemesActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.account_help_activity.*
import kotlinx.android.synthetic.main.account_help_activity_v2.*
import kotlinx.android.synthetic.main.account_help_activity_v2.account_help_call_img
import kotlinx.android.synthetic.main.account_help_activity_v2.help_version_text
import javax.inject.Inject


class AccountHelpActivity : NavigableActivity(if (isHelpCenterV2Enabled()) R.layout.account_help_activity_v2 else R.layout.account_help_activity, Type.ACCOUNT) {

    companion object {
        const val NOT_LOGON_USER_UI = "not_logon_user_ui"
        const val SHOULD_SHOW_MESSAGE_SUCCESS_SENT_POPUP = "SHOULD_SHOW_MESSAGE_SUCCESS_SENT_POPUP"
        fun createIntent(source: Context, notLogOnUserUi: Boolean? = null, showSuccessPopup: Boolean = false) = source.intentFor<AccountHelpActivity>().apply {
            if (notLogOnUserUi != null) {
                putExtra(NOT_LOGON_USER_UI, notLogOnUserUi)
            }
            putExtra(SHOULD_SHOW_MESSAGE_SUCCESS_SENT_POPUP, showSuccessPopup)
        }
    }

    var alertDialog: androidx.appcompat.app.AlertDialog? = null
    @Inject lateinit var userSession: UserSession

    //================================================
    // Field
    //================================================

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val notLogOnUserUi = intent?.extras?.getBoolean(NOT_LOGON_USER_UI, false) ?:userSession.isSignedIn()
        val showSuccessPopup = intent?.extras?.getBoolean(SHOULD_SHOW_MESSAGE_SUCCESS_SENT_POPUP, false)
                ?: false
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        account_help_call_img.setOnClickListener { makeCall() }
        if (isHelpCenterV2Enabled()) {
            phone.setOnClickListener { makeCall() }
            messenger.setOnClickListener {
                openMessenger()
            }
            form.setOnClickListener {
                if (notLogOnUserUi) {
                    goTo(AccountContactFormThemesActivity.createIntent(this))
                } else {
                    launchContactSavActivity()
                }
            }
            post.setOnClickListener {
                showAlertDialog {
                    setIcon(R.drawable.ic_img_help)
                    setTitle(WordingServiceImp.getStringByName("post_address_intermarche_title"))
                    setMessage(WordingServiceImp.getStringByName("post_address_intermarche"))
                    setPositiveButton(getString(R.string.close_dialog)) { dialogInterface, _ ->
                        dialogInterface.dismiss()
                    }
                }
            }
            if (showSuccessPopup) {
                showPopUpSucceedMessageSent()
            }
        } else {
            if (notLogOnUserUi) {
                call_help_button.go()
                send_message_help_button.go()
            } else {
                call_help_button.show()
                send_message_help_button.show()
                call_help_button.setOnClickListener { makeCall() }
                send_message_help_button.setOnClickListener { launchContactSavActivity() }
            }
        }

        account_help_faq.visibility = if (LocalFeatureFlipping.isFaqEnabled()) View.VISIBLE else View.GONE
        account_help_faq.setOnClickListener { goTo(AccountFAQActivity.createIntent(this)) }

        help_version_text.wording = resources.getString(R.string.app_version, BuildConfig.HEADER_VERSION)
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

    override fun onBackPressed() {
        handleBack(AccountActivity.createIntent(this))
    }

}
