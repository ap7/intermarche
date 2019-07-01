package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import android.view.inputmethod.EditorInfo
import android.widget.TextView.OnEditorActionListener
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.domain.account.UpdateAccountException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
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


class AccountCredentialsActivity : NavigableActivity(R.layout.account_credentials_activity, Type.ACCOUNT, false) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountCredentialsActivity>()
    }

    //================================================
    // Fields
    //================================================

    @Inject lateinit var viewModel: AccountCredentialsViewModel
    @Inject override lateinit var tagManager: TagManager

    private val modifyEmailButton by bindView<LoadingButton>(R.id.account_credentials_email_submit)
    private val emailLayout by bindView<FormTextInputLayout>(R.id.account_credentials_email_input_layout)
    private val emailInput by bindView<TextInputEditText>(R.id.account_credentials_email_input)

    private val modifyPasswordButton by bindView<LoadingButton>(R.id.account_credentials_password_submit)
    private val currentPasswordLayout by bindView<FormTextInputLayout>(R.id.account_credentials_current_password_input_layout)
    private val newPasswordLayout by bindView<FormTextInputLayout>(R.id.account_credentials_new_password_input_layout)
    private val newPasswordInput by bindView<TextInputEditText>(R.id.account_credentials_new_password_input)

    private val compositeDisposable = CompositeDisposable()

    private var snackbar: Snackbar? = null

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        initViews()
    }

    override fun onPause() {
        snackbar?.dismiss()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendAccountCredentialsViewTag()
    }

    override fun onStop() {
        compositeDisposable.dispose()
        super.onStop()
    }

    //================================================
    // Private methods
    //================================================

    private fun initViews() {
        modifyEmailButton.setOnClickListener { submitEmailChange() }
        emailLayout.apply {
            text = viewModel.email
            validator = Field.EmailField::validate
            textChangeListener = { viewModel.newEmail = it }
        }
        emailInput.setOnEditorActionListener(
                OnEditorActionListener { _, actionId, _ ->
                    if (actionId == EditorInfo.IME_ACTION_SEND) {
                        submitEmailChange()
                        return@OnEditorActionListener true
                    }
                    false
                }
        )

        currentPasswordLayout.apply {
            validator = Field.PasswordField::validate
            textChangeListener = { viewModel.currentPassword = it }
        }

        modifyPasswordButton.setOnClickListener { submitPasswordChange() }
        newPasswordLayout.apply {
            validator = Field.PasswordField::validate
            textChangeListener = { viewModel.newPassword = it }
        }
        newPasswordInput.setOnEditorActionListener(
                OnEditorActionListener { _, actionId, _ ->
                    if (actionId == EditorInfo.IME_ACTION_SEND) {
                        submitPasswordChange()
                        return@OnEditorActionListener true
                    }
                    false
                }
        )
    }

    private fun submitEmailChange() {
        if (emailLayout.validate()) {
            if (emailLayout.text == viewModel.email) {
                emailLayout.isErrorEnabled = true
                emailLayout.error = getString(R.string.account_credentials_error_same_email)
            } else {
                tagManager.sendSaveNewEmail()
                compositeDisposable += viewModel.updateEmail()
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .doOnSubscribe {
                            modifyEmailButton.startAnimation()
                            hideKeyboard(emailLayout)
                        }
                        .doFinally { modifyEmailButton.revertAnimation() }
                        .subscribe(
                                { goTo(AccountCredentialsSuccessActivity.createIntent(this, viewModel.newEmail!!)) },
                                { throwable ->
                                    if (throwable is UpdateAccountException) {
                                        displaySnackbar(message = throwable.apiErrorMessage,
                                                        duration = Snackbar.LENGTH_LONG,
                                                        snackbarType = SnackbarType.ERROR)
                                    } else {
                                        displaySnackbar(messageResId = R.string.account_credentials_error_message,
                                                        actionResId = R.string.account_credentials_error_retry,
                                                        duration = Snackbar.LENGTH_LONG,
                                                        snackbarType = SnackbarType.ERROR,
                                                        action = { submitEmailChange() })
                                    }
                                }
                        )
            }
        }
    }

    private fun submitPasswordChange() {
        hideKeyboard(newPasswordLayout)
        if (newPasswordLayout.validate()) {
            tagManager.sendSaveNewPassword()
            compositeDisposable += viewModel.updatePassword()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe {
                        modifyPasswordButton.startAnimation()
                    }
                    .doFinally { modifyPasswordButton.revertAnimation() }
                    .subscribe(
                            {
                                clearPasswordInputs()
                                displaySnackbar(messageResId = R.string.account_credentials_password_success,
                                                duration = Snackbar.LENGTH_LONG
                                )
                            },
                            { throwable ->
                                showAlertDialog {
                                    setTitle(getString(R.string.account_credentials_password_fail))
                                    when (throwable) {
                                        is UpdateAccountException -> setMessage(throwable.apiErrorMessage)
                                        else -> setMessage(throwable.toCommonErrorStringRes(true))
                                    }
                                    setPositiveButton(getString(R.string.ok)) { dialog, _ -> dialog.dismiss() }
                                }
                            }
                    )
        }
    }

    private fun clearPasswordInputs() {
        newPasswordLayout.text = ""
        newPasswordLayout.clearFocus()
        currentPasswordLayout.text = ""
        currentPasswordLayout.clearFocus()
    }
}
