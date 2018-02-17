package com.intermarche.moninter.ui.checkout.auth

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.featureflipping.FeatureEnum
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.ui.account.signin.LegacySignInActivity
import com.intermarche.moninter.ui.account.signup.SignUpEmailActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject


class CheckoutAuthenticationActivity : BaseActivity(R.layout.authentication) {

    //================================================
    // Companion object
    //================================================

    companion object {
        const val NEED_STORE_UPDATED_NOTIFICATION = "NEED_STORE_UPDATED_NOTIFICATION"
        const val NEED_CART_CONTENT_CHANGED_NOTIFICATION = "NEED_CART_CONTENT_CHANGED_NOTIFICATION"

        fun start(source: Activity, requestCode: Int) {
            source.startActivityForResult(source.intentFor<CheckoutAuthenticationActivity>(), requestCode)
        }

        fun createIntent(source: Activity) = source.intentFor<CheckoutAuthenticationActivity>()
    }

    //================================================
    // Fields
    //================================================

    private val signInButton by bindView<LoadingButton>(R.id.sign_in_button)
    private val signInDescription by bindView<TextView>(R.id.sign_in_description)
    private val signUpButton by bindView<LoadingButton>(R.id.sign_up_button)
    private val signUpDescription by bindView<TextView>(R.id.sign_up_description)

    private val isItmConnectActivated = LocalFeatureFlipping.isFeatureActivated(FeatureEnum.ITM_CONNECT)

    @Inject lateinit var viewModel: CheckoutAuthenticationViewModel

    var disposables = CompositeDisposable()

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        //Sign up case is to be handled in an another US
        bindView<LinearLayout>(R.id.new_client_id).value.visibility = View.INVISIBLE

        initViews()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {
            AUTH_REQUEST_CODE ->
                if (resultCode == Activity.RESULT_OK) {
                    checkForStoreAndCartUpdates()
                } else if (resultCode == ItmConnectActivity.FAIL_RESULT_CODE) {
                    signInButton.revertAnimation()
                    displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
                }
            OLD_SIGNIN_REQUEST_CODE -> if (resultCode == Activity.RESULT_OK) {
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
            if (isItmConnectActivated) {
                signInButton.startAnimation()
                ItmConnectActivity.start(this, AUTH_REQUEST_CODE)
            } else {
                LegacySignInActivity.start(this, intent.getIntExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, R.string.signin_default_title), R.string.signin_default_desc, OLD_SIGNIN_REQUEST_CODE)
            }
        }
        signUpButton.setOnClickListener {
            goTo(SignUpEmailActivity.createIntent(this))
            finish()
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

private const val EXTRA_TOOLBAR_TITLE_RESOURCE = "EXTRA_TOOLBAR_TITLE_RESOURCE"
private const val AUTH_REQUEST_CODE = 150
private const val OLD_SIGNIN_REQUEST_CODE = 250
