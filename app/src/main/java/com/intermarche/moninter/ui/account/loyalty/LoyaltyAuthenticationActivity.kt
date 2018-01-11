package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.featureflipping.FeatureEnum
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.ui.account.signin.SignInActivity
import com.intermarche.moninter.ui.account.signup.SignUpEmailActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class LoyaltyAuthenticationActivity : NavigableActivity(R.layout.account_authentication, Type.LOYALTY) {

    //================================================
    // Companion object
    //================================================

    companion object {
        const val NEED_STORE_UPDATED_NOTIFICATION = "NEED_STORE_UPDATED_NOTIFICATION"

        fun start(source: Activity, titleId: Int, requestCode: Int) {
            val intent = source.intentFor<LoyaltyAuthenticationActivity>().apply {
                putExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, titleId)
            }
            source.startActivityForResult(intent, requestCode)
        }

        fun createIntent(source: Activity, titleId: Int) = source.intentFor<LoyaltyAuthenticationActivity>().apply {
            putExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, titleId)
        }
    }

    //================================================
    // Fields
    //================================================

    private val loginButton by bindView<LoadingButton>(R.id.login_button)
    private val registerButton by bindView<LoadingButton>(R.id.register_button)

    private val isItmConnectActivated = LocalFeatureFlipping.isFeatureActivated(FeatureEnum.ITM_CONNECT)

    @Inject lateinit var viewModel: LoyaltyAuthenticationViewModel

    //================================================
    // Lifecycle
    //================================================

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        loginButton.revertAnimation()
        when (requestCode) {
            AUTH_REQUEST_CODE ->
                if (resultCode == Activity.RESULT_OK) {
                    setResult(RESULT_OK, Intent().apply { putExtra(NEED_STORE_UPDATED_NOTIFICATION, viewModel.storeUpdated) })
                    finish()
                } else if (resultCode == ItmConnectActivity.FAIL_RESULT_CODE) {
                    displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
                }
            OLD_SIGNIN_REQUEST_CODE -> if (resultCode == Activity.RESULT_OK) {
                setResult(RESULT_OK, Intent().apply { putExtra(NEED_STORE_UPDATED_NOTIFICATION, viewModel.storeUpdated) })
                finish()
            }

            else -> super.onActivityResult(requestCode, resultCode, data)

        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.apply {
            setTitle(intent.getIntExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, R.string.signin_default_title))
        }
        initViews()
    }


    //================================================
    // Private
    //================================================

    private fun initViews() {
        loginButton.setOnClickListener {
            if (isItmConnectActivated) {
                loginButton.startAnimation()
                ItmConnectActivity.start(this, AUTH_REQUEST_CODE)
            } else {
                SignInActivity.start(this, intent.getIntExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, R.string.signin_default_title), R.string.signin_default_desc, OLD_SIGNIN_REQUEST_CODE)
            }
        }
        registerButton.setOnClickListener({
                                              goTo(SignUpEmailActivity.createIntent(this))
                                              finish()
                                          })
    }

}

const private val EXTRA_TOOLBAR_TITLE_RESOURCE = "EXTRA_TOOLBAR_TITLE_RESOURCE"
const private val AUTH_REQUEST_CODE = 150
const private val OLD_SIGNIN_REQUEST_CODE = 250
