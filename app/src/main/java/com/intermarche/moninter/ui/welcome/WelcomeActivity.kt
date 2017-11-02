package com.intermarche.moninter.ui.welcome

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.account.signup.SignUpEmailActivity
import com.intermarche.moninter.ui.account.signin.SignInViewModel
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.text
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class WelcomeActivity : BaseActivity(R.layout.welcome_activity) {

    companion object {
        fun createIntent(source: Activity): Intent {
            return source.intentFor<WelcomeActivity>()
        }
    }

    private val startShoppingButton by bindView<Button>(R.id.welcome_store_button)
    private val signInButton by bindView<LoadingButton>(R.id.welcome_signin_button)
    private val emailInput by bindView<FormTextInputLayout>(R.id.signin_textinput_email)
    private val passwordInput by bindView<FormTextInputLayout>(R.id.signin_textinput_password)

    private val disposable = CompositeDisposable()

    @Inject lateinit var userPreferences: LocalPreferences
    @Inject lateinit var viewModel: SignInViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signInComponent().inject(this)

        setSupportActionBar(findViewById(R.id.welcome_toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        signInButton.setOnClickListener { signIn() }
        startShoppingButton.setOnClickListener { startShopping() }

        passwordInput.editText!!.setOnEditorActionListener(TextView.OnEditorActionListener { view, _, _ ->
            hideKeyboard(view)
            signIn()
            return@OnEditorActionListener true
        })
    }

    private fun signIn() {
        disposable += viewModel.signIn(emailInput.text!!, passwordInput.text!!)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { signInButton.startAnimation() }
                .doFinally { signInButton.revertAnimation() }
                .subscribe(
                        {
                            goTo(HomeActivity.createIntent(this))
                            finish()
                        },
                        {
                            showAlertDialog {
                                setTitle(R.string.signin_email_error_dialog_bad_credentials_title)
                                setMessage(R.string.signin_email_error_dialog_bad_credentials_msg)
                                setPositiveButton(android.R.string.ok) { dialog, _ -> dialog.dismiss() }
                            }
                        }
                )
    }

    private fun startShopping() {
        if (userPreferences.containsDriveStore()) {
            goTo(SignUpEmailActivity.createIntent(this))
            finish()
        } else {
            StoreLocatorActivity.startForResult(this, 1)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            goTo(SignUpEmailActivity.createIntent(this))
        }
        finish()
    }

    override fun onPause() {
        super.onPause()
        disposable.clear()
    }

    override fun onDestroy() {
        super.onDestroy()
        signInButton.dispose()
    }

}
