package com.intermarche.moninter.ui.checkout.signup

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.anim
import com.intermarche.moninter.tools.featureflipping.FeatureEnum
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.ui.account.signin.LegacySignInActivity
import com.intermarche.moninter.ui.cart.ShoppingCartActivity
import com.intermarche.moninter.ui.account.signup.SignUpSuccessBaseActivity
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class CheckoutSignUpSuccessActivity : SignUpSuccessBaseActivity(signUpMessageRes = R.string.checkout_sign_up_success_message,
                                                                actionLabel = R.string.checkout_sign_up_success_action) {

    companion object {
        fun createIntent(source: Activity, email: String): Intent {
            return source.intentFor<CheckoutSignUpSuccessActivity>().putExtra("email", email)
        }
    }

    override val onAction = {
        if (isItmConnectActivated) {
            button.startAnimation()
            ItmConnectActivity.start(this, AUTH_REQUEST_CODE)
        } else {
            LegacySignInActivity.start(this, intent.getIntExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, R.string.signin_default_title), R.string.signin_default_desc, OLD_SIGNIN_REQUEST_CODE)
        }
    }

    private val isItmConnectActivated = LocalFeatureFlipping.isFeatureActivated(FeatureEnum.ITM_CONNECT)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        button.revertAnimation()
        when (requestCode) {
            AUTH_REQUEST_CODE ->
                if (resultCode == Activity.RESULT_OK) {
                    finishAfterSuccessfulSignIn()
                } else if (resultCode == ItmConnectActivity.FAIL_RESULT_CODE) {
                    button.revertAnimation()
                    displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
                }
            OLD_SIGNIN_REQUEST_CODE -> if (resultCode == Activity.RESULT_OK) {
                finishAfterSuccessfulSignIn()
            }
            else -> super.onActivityResult(requestCode, resultCode, data)
        }
    }

    override fun onBackPressed() {
        goBackToShoppingCart()
        super.onBackPressed()
    }

    private fun goBackToShoppingCart() {
        goTo(ShoppingCartActivity.createIntent(this).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        })
        overridePendingTransition(0, anim.slide_to_right)
    }

    private fun finishAfterSuccessfulSignIn() {
        goBackToShoppingCart()
        finish()
    }
}

private const val EXTRA_TOOLBAR_TITLE_RESOURCE = "EXTRA_TOOLBAR_TITLE_RESOURCE"
private const val AUTH_REQUEST_CODE = 150
private const val OLD_SIGNIN_REQUEST_CODE = 250