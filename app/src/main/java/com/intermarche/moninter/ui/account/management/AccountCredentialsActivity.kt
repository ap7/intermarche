package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.Field
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.text
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class AccountCredentialsActivity : NavigableActivity(R.layout.account_credentials_activity, 4, true) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountCredentialsActivity>()
    }

    @Inject lateinit var viewModel: AccountCredentialsViewModel

    private val emailForm by bindView<ViewGroup>(R.id.account_credentials_email_form)
    private val changeEmailButton by bindView<LoadingButton>(R.id.account_credentials_email_submit)
    private val emailLayout by bindView<FormTextInputLayout>(R.id.account_credentials_email_input_layout)
    private val emailFormValidator = FormValidator()

    private val compositeDisposable = CompositeDisposable()

    private var snackbar: Snackbar? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        initValidator()
        initViews()
    }

    override fun onPause() {
        snackbar?.dismiss()
        super.onPause()
    }

    override fun onStop() {
        compositeDisposable.dispose()
        super.onStop()
    }

    private fun initValidator() {
        emailFormValidator.setFormRootView(emailForm)
    }

    private fun initViews() {
        changeEmailButton.setOnClickListener { submitEmailChange() }

        emailLayout.apply {
            text = viewModel.email
            validator = Field.EmailField::validate
            textChangeListener = { viewModel.newEmail = it }
        }
    }

    private fun submitEmailChange() {
        if (emailFormValidator.validateForm()) {
            if (emailLayout.text == viewModel.email) {
                emailLayout.isErrorEnabled = true
                emailLayout.error = getString(R.string.account_credentials_error_same_email)
            } else {
                compositeDisposable += viewModel.updateEmail()
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .doOnSubscribe {
                            changeEmailButton.startAnimation()
                            hideKeyboard(emailLayout)
                        }
                        .doFinally { changeEmailButton.revertAnimation() }
                        .subscribe(
                                { goTo(AccountCredentialsSuccessActivity.createIntent(this, viewModel.newEmail!!)) },
                                {
                                    displaySnackbar(messageResId = R.string.account_credentials_error_message,
                                                    actionResId = R.string.account_credentials_error_retry,
                                                    snackbarType = SnackbarType.ERROR,
                                                    action = { submitEmailChange() }
                                    )
                                }
                        )
            }
        }
    }
}