package com.intermarche.moninter.ui.checkout.signup

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.anim
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendSignupSuccessFromCheckout
import com.intermarche.moninter.ui.account.signup.SignUpSuccessBaseActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import javax.inject.Inject

class CheckoutSignUpSuccessActivity : SignUpSuccessBaseActivity(signUpMessageRes = R.string.checkout_sign_up_success_message,
                                                                actionLabel = R.string.checkout_sign_up_success_action), SignInDialog.Callbacks {

    @Inject lateinit var tagManager: TagManager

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
        goTo(ShoppingCartActivity.createIntent(this).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        })
        overridePendingTransition(0, anim.slide_to_right)
    }

    private fun finishAfterSuccessfulSignIn() {
        goBackToShoppingCart()
        finish()
    }

    //================================================
    // SignInFragment Callbacks
    //================================================

    override fun onSignInSuccess() {
        finishAfterSuccessfulSignIn()
    }

    override fun onSignInFailure() {
        displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
    }
}