package com.intermarche.moninter.ui.checkout.auth

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.ui.checkout.signup.CheckoutSignUpCredentialsActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInActivity
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject


class CheckoutAuthenticationActivity : BaseActivity(R.layout.authentication) {

    //================================================
    // Companion object
    //================================================

    companion object {
        const val NEED_STORE_UPDATED_NOTIFICATION = "NEED_STORE_UPDATED_NOTIFICATION"
        const val NEED_CART_CONTENT_CHANGED_NOTIFICATION = "NEED_CART_CONTENT_CHANGED_NOTIFICATION"
        private const val AUTH_REQUEST_CODE = 150
        private const val LEGACY_SIGN_IN_REQUEST_CODE = 250

        fun createIntent(source: Activity) = source.intentFor<CheckoutAuthenticationActivity>()
    }

    //================================================
    // Fields
    //================================================

    private val signInButton by bindView<LoadingButton>(R.id.sign_in_button)
    private val signInDescription by bindView<TextView>(R.id.sign_in_description)
    private val signUpButton by bindView<LoadingButton>(R.id.sign_up_button)
    private val signUpDescription by bindView<TextView>(R.id.sign_up_description)

    @Inject lateinit var viewModel: CheckoutAuthenticationViewModel

    var disposables = CompositeDisposable()

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        initViews()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        signInButton.revertAnimation()
        when (requestCode) {
            AUTH_REQUEST_CODE ->
                if (resultCode == Activity.RESULT_OK) {
                    checkForStoreAndCartUpdates()
                } else if (resultCode == ItmConnectActivity.FAIL_RESULT_CODE) {
                    displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
                }
            LEGACY_SIGN_IN_REQUEST_CODE -> if (resultCode == Activity.RESULT_OK) {
                checkForStoreAndCartUpdates()
            }
            else -> super.onActivityResult(requestCode, resultCode, data)
        }
    }

    override fun onDestroy() {
        disposables.clear()
        super.onDestroy()
    }

    override fun onSupportNavigateUp() = finish().let { true }


    //================================================
    // Private
    //================================================

    private fun initViews() {
        signInDescription.setText(R.string.checkout_authentication_sign_in_description)
        signUpDescription.setText(R.string.checkout_authentication_sign_up_description)
        signInButton.setOnClickListener {
            signInButton.startAnimation()
            launchSignInActivity(AUTH_REQUEST_CODE, LEGACY_SIGN_IN_REQUEST_CODE)
        }
        signUpButton.setOnClickListener {
            goTo(CheckoutSignUpCredentialsActivity.createIntent(this))
        }
    }

    private fun checkForStoreAndCartUpdates() {
        disposables += viewModel.observeStoreOrCartUpdates()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { (hasContentChanged, hasStoreBeenUpdated) ->
                    finishAfterSuccessfulSignIn(hasStoreBeenUpdated, hasContentChanged)
                }
    }

    private fun finishAfterSuccessfulSignIn(hasStoreBeenUpdated: Boolean, hasContentChanged: Boolean) {
        signInButton.revertAnimation()
        setResult(RESULT_OK, Intent().apply {
            putExtra(NEED_STORE_UPDATED_NOTIFICATION, hasStoreBeenUpdated)
            putExtra(NEED_CART_CONTENT_CHANGED_NOTIFICATION, hasContentChanged)
        })
        finish()
    }
}
