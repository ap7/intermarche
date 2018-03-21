package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAccountAuthenticationTouchTag
import com.intermarche.moninter.tools.analytics.sendAccountAuthenticationViewTag
import com.intermarche.moninter.tools.featureflipping.FeatureEnum
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.signin.LegacySignInActivity
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class AccountAuthenticationActivity : NavigableActivity(R.layout.authentication, Type.ACCOUNT) {

    //================================================
    // Companion object
    //================================================

    companion object {
        fun start(source: Activity, titleId: Int, requestCode: Int) {
            val intent = source.intentFor<AccountAuthenticationActivity>().apply {
                putExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, titleId)
            }
            source.startActivityForResult(intent, requestCode)
        }

        fun createIntent(source: Activity, titleId: Int) = source.intentFor<AccountAuthenticationActivity>().apply {
            putExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, titleId)
        }
    }

    //================================================
    // Fields
    //================================================

    @Inject lateinit var viewModel: AccountAuthenticationViewModel
    @Inject override lateinit var tagManager: TagManager

    private val loginButton by bindView<LoadingButton>(R.id.sign_in_button)
    private val registerButton by bindView<LoadingButton>(R.id.sign_up_button)

    private val isItmConnectActivated = LocalFeatureFlipping.isFeatureActivated(FeatureEnum.ITM_CONNECT)


    //================================================
    // Lifecycle
    //================================================

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        loginButton.revertAnimation()
        when (requestCode) {
            AUTH_REQUEST_CODE -> if (resultCode == Activity.RESULT_OK) goTo(AccountActivity.createIntent(this, viewModel.storeUpdated))
            else if (resultCode == ItmConnectActivity.FAIL_RESULT_CODE) displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)

            OLD_SIGNIN_REQUEST_CODE -> if (resultCode == Activity.RESULT_OK) goTo(AccountActivity.createIntent(this, viewModel.storeUpdated))
            else -> super.onActivityResult(requestCode, resultCode, data)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setTitle(intent.getIntExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, R.string.signin_default_title))

        initViews()
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendAccountAuthenticationViewTag()
    }

    //================================================
    // Private
    //================================================

    private fun initViews() {
        loginButton.setOnClickListener {
            tagManager.sendAccountAuthenticationTouchTag()
            if (isItmConnectActivated) {
                loginButton.startAnimation()
                ItmConnectActivity.start(this, AUTH_REQUEST_CODE)
            } else {
                LegacySignInActivity.start(this, intent.getIntExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, R.string.signin_default_title), R.string.signin_default_desc, OLD_SIGNIN_REQUEST_CODE)
            }
        }
        registerButton.setOnClickListener { goTo(SignUpCredentialsActivity.createIntent(this)) }
    }

}

const private val EXTRA_TOOLBAR_TITLE_RESOURCE = "EXTRA_TOOLBAR_TITLE_RESOURCE"
const private val AUTH_REQUEST_CODE = 150
const private val OLD_SIGNIN_REQUEST_CODE = 250
