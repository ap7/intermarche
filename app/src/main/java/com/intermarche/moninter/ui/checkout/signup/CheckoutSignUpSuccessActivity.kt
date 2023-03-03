package com.intermarche.moninter.ui.checkout.signup

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.signup.SignUpSuccessBaseActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment

class CheckoutSignUpSuccessActivity :
    SignUpSuccessBaseActivity(
        signUpMessageRes = R.string.checkout_sign_up_success_message,
        actionLabel = R.string.checkout_sign_up_success_action
    ),
    SignInDialog.Callbacks {

    companion object {

        fun createIntent(source: Activity, email: String): Intent {
            return source.intentFor<CheckoutSignUpSuccessActivity>().putExtra("email", email)
        }
    }

    override val onAction = {
        launchSignInFragment()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
    }

    override fun onStart() {
        super.onStart()
        tagManager.sendSignupSuccessFromCheckout()
    }

    override fun onBackPressed() {
        goBackToShoppingCart()
        super.onBackPressed()
    }

    private fun goBackToShoppingCart() {
        goTo(
            ShoppingCartActivity.createIntent(this).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
        )
        overridePendingTransition(0, R.anim.slide_out_right)
    }

    private fun finishAfterSuccessfulSignIn() {
        goBackToShoppingCart()
        finish()
    }

    // ================================================
    // SignInFragment Callbacks
    // ================================================

    override fun onSignInSuccess(loginProvider: LoginProvider) {
        finishAfterSuccessfulSignIn()
    }

    override fun onSignInFailure() {
        displaySnackbar(
            messageRes = R.string.signin_email_error_dialog_unknown_msg,
            duration = Snackbar.LENGTH_LONG
        )
    }
}
