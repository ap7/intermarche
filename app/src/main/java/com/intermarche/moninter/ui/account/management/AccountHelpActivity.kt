package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.databinding.AccountHelpActivityBinding
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.system.createDialerIntent
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQActivity
import com.intermarche.moninter.ui.account.sav.AccountContactFormThemesActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountHelpActivity : NavigableActivity(R.layout.account_help_activity, Type.ACCOUNT) {

    companion object {
        const val NOT_LOGON_USER_UI = "not_logon_user_ui"
        const val SHOULD_SHOW_MESSAGE_SUCCESS_SENT_POPUP = "SHOULD_SHOW_MESSAGE_SUCCESS_SENT_POPUP"
        fun createIntent(
            source: Context,
            notLogOnUserUi: Boolean? = null,
            showSuccessPopup: Boolean = false
        ) = source.intentFor<AccountHelpActivity>().apply {
            if (notLogOnUserUi != null) {
                putExtra(NOT_LOGON_USER_UI, notLogOnUserUi)
            }
            putExtra(SHOULD_SHOW_MESSAGE_SUCCESS_SENT_POPUP, showSuccessPopup)
        }
    }

    var alertDialog: androidx.appcompat.app.AlertDialog? = null

    @Inject
    lateinit var userSession: UserSession

    // ================================================
    // Field
    // ================================================

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bindings = AccountHelpActivityBinding.inflate(layoutInflater)
        injector.appComponent().inject(this)
        val notLogOnUserUi =
            intent?.extras?.getBoolean(NOT_LOGON_USER_UI, false) ?: userSession.isSignedIn()
        val showSuccessPopup =
            intent?.extras?.getBoolean(SHOULD_SHOW_MESSAGE_SUCCESS_SENT_POPUP, false)
                ?: false
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        bindings.accountHelpCallImg.setOnClickListener { makeCall() }
        bindings.phone.setOnClickListener { makeCall() }
        bindings.messenger.setOnClickListener {
            tagManager.tagEvent(
                getString(R.string.interaction_start_chatbot),
                eventLabel = null
            )
            tagManager.setStartTimeChatBot()
            openMessenger()
        }
        bindings.form.setOnClickListener {
            onlinePreferences.getAuthProfile()?.accountId?.let { rcId ->
                tagManager.tagEvent(
                    getString(R.string.interaction_open_help_contact),
                    eventLabel = rcId
                )
            }
            goTo(AccountContactFormThemesActivity.createIntent(this))
        }
        bindings.post.setOnClickListener {
            showAlertDialog {
                setIcon(R.drawable.ic_img_help)
                setTitle(getStringI18N(R.string.post_address_intermarche_title))
                setMessage(getStringI18N(R.string.post_address_intermarche))
                setPositiveButton(getStringI18N(R.string.close_dialog)) { dialogInterface, _ ->
                    dialogInterface.dismiss()
                }
            }
        }
        if (showSuccessPopup) {
            showPopUpSucceedMessageSent()
        }

        bindings.accountHelpFaq.setOnClickListener { goTo(AccountFAQActivity.createIntent(this)) }

        bindings.helpVersionText.text = getStringI18N(R.string.app_version, BuildConfig.HEADER_VERSION)
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendAccountHelpAndContactViewTag()
    }

    // ================================================
    // Private method
    // ================================================

    private fun makeCall() {
        startActivity(createDialerIntent(getString(R.string.account_help_call_phone_number)))
    }

    override fun onPause() {
        super.onPause()
        alertDialog?.let {
            if (it.isShowing) {
                it.dismiss()
            }
        }
    }
}
