package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.view.inputmethod.EditorInfo
import android.widget.ScrollView
import android.widget.TextView
import android.widget.TextView.OnEditorActionListener
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountCredentialsActivityBinding
import com.intermarche.moninter.domain.account.InvalidEmailException
import com.intermarche.moninter.domain.account.UpdateAccountException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.FormPasswordLayout
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.setImeOption
import com.intermarche.moninter.utils.wording
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject

class AccountCredentialsActivity :
    NavigableActivity(R.layout.account_credentials_activity, Type.ACCOUNT, false) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountCredentialsActivity>()
    }

    // ================================================
    // Fields
    // ================================================

    @Inject
    lateinit var factory: AccountCredentialsViewModelFactory
    lateinit var viewModel: AccountCredentialsViewModel
    private val bindings by bind<AccountCredentialsActivityBinding>(R.id.account_credentials_layout)

    internal val modifyEmailButton by bindView<LoadingButton>(R.id.account_credentials_email_submit)
    internal val emailLayout by bindView<FormTextInputLayout>(R.id.account_credentials_email_input_layout)

    internal val modifyPasswordButton by bindView<LoadingButton>(R.id.account_credentials_password_submit)
    internal val currentPasswordLayout by bindView<FormTextInputLayout>(R.id.account_credentials_current_password_input_layout)
    internal val newPasswordParentLayout by bindView<FormPasswordLayout>(R.id.account_credentials_new_password_parent_layout)
    internal val newPasswordLayout by bindView<TextInputLayout>(R.id.password_input_layout)
    private val scrollView by bindView<ScrollView>(R.id.account_credential_modify_password_scrollview)
    private val obligatoryFieldsTextView by bindView<TextView>(R.id.mandatory_fields)

    private val compositeDisposable = CompositeDisposable()

    private var snackbar: Snackbar? = null

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signUpComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel = getViewModel { factory.supply() }
        bindings.model = viewModel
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

    // ================================================
    // Private methods
    // ================================================

    private fun initViews() {
        val passwordTextWatcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentPasswordLayout.editText?.setImeOption(EditorInfo.IME_ACTION_DONE)
                newPasswordLayout.editText?.setImeOption(EditorInfo.IME_ACTION_DONE)

                s?.let {
                    if (s.isNotBlank()) {
                        viewModel.isModifyPasswordButtonEnabledWithStyle.set(false)

                        val isCurrentPasswordValid = currentPasswordLayout.validate()
                        val isNewPasswordValid = newPasswordParentLayout.validate()
                        if (isCurrentPasswordValid) {
                            currentPasswordLayout.editText?.setImeOption(EditorInfo.IME_ACTION_NEXT)
                        }

                        if (isCurrentPasswordValid && isNewPasswordValid) {
                            newPasswordLayout.editText?.setImeOption(EditorInfo.IME_ACTION_SEND)
                            viewModel.isModifyPasswordButtonEnabledWithStyle.set(true)
                        }
                    }
                }

                // reset to default style if strings are empty, button will remain disabled
                if (newPasswordLayout.editText?.text.isNullOrEmpty()) newPasswordLayout.error = null
            }
        }

        modifyEmailButton.setOnClickListener { submitEmailChange() }

        emailLayout.apply {
            wording = viewModel.email
            validator = Field.EmailField::validate
            textChangeListener = { viewModel.newEmail = it }
            editText?.apply {
                setOnEditorActionListener(
                    OnEditorActionListener { _, actionId, _ ->
                        if (actionId == EditorInfo.IME_ACTION_SEND) {
                            submitEmailChange()
                            return@OnEditorActionListener true
                        }
                        false
                    }
                )
                addTextChangedListener(object : TextWatcher {
                    override fun afterTextChanged(s: Editable) {}

                    override fun beforeTextChanged(
                        s: CharSequence?,
                        start: Int,
                        count: Int,
                        after: Int
                    ) {
                    }

                    override fun onTextChanged(
                        s: CharSequence?,
                        start: Int,
                        before: Int,
                        count: Int
                    ) {
                        viewModel.isModifyEmailButtonEnabledWithStyle.set(false)
                        emailLayout.editText?.setImeOption(EditorInfo.IME_ACTION_DONE)
                        if (emailLayout.validate()) {
                            viewModel.isModifyEmailButtonEnabledWithStyle.set(true)
                            emailLayout.editText?.setImeOption(EditorInfo.IME_ACTION_SEND)
                        }
                    }
                })
            }
        }

        currentPasswordLayout.apply {
            validator = Field.RequiredField::validate
            textChangeListener = { viewModel.currentPassword = it }
            editText?.apply {
                addTextChangedListener(passwordTextWatcher)
                setOnEditorActionListener(
                    OnEditorActionListener { _, actionId, _ ->
                        if (actionId == EditorInfo.IME_ACTION_NEXT) {
                            newPasswordParentLayout.requestFocus()
                            return@OnEditorActionListener true
                        }
                        false
                    }
                )
            }
        }

        modifyPasswordButton.setOnClickListener { submitPasswordChange() }

        newPasswordParentLayout.apply {
            validator = Field.StrongPasswordField::validate
            textChangeListener = { viewModel.newPassword = it }
        }

        newPasswordLayout.editText?.apply {
            setOnEditorActionListener(
                OnEditorActionListener { _, actionId, _ ->
                    if (actionId == EditorInfo.IME_ACTION_SEND) {
                        submitPasswordChange()
                        return@OnEditorActionListener true
                    }
                    false
                }
            )
            setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    Handler(mainLooper).postDelayed({
                        scrollView.smoothScrollTo(
                            0,
                            obligatoryFieldsTextView.bottom + 45
                        )
                    }, 200)
                }
            }
            addTextChangedListener(passwordTextWatcher)
        }
    }

    private fun submitEmailChange() {
        if (emailLayout.wording == viewModel.email) {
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
                    {
                        goTo(
                            AccountCredentialsSuccessActivity.createIntent(
                                this,
                                viewModel.newEmail!!
                            )
                        )
                    },
                    { throwable ->
                        when (throwable) {
                            is UpdateAccountException -> {
                                displaySnackbar(
                                    message = throwable.apiErrorMessage,
                                    duration = Snackbar.LENGTH_LONG,
                                    snackbarType = SnackbarType.ERROR
                                )
                            }
                            is InvalidEmailException -> {
                                displaySnackbar(
                                    message = getString(R.string.signup_error_invalid_email),
                                    duration = Snackbar.LENGTH_LONG,
                                    snackbarType = SnackbarType.ERROR
                                )
                            }
                            else -> {
                                displaySnackbar(
                                    messageResId = R.string.account_credentials_error_message,
                                    actionResId = R.string.account_credentials_error_retry,
                                    duration = Snackbar.LENGTH_LONG,
                                    snackbarType = SnackbarType.ERROR,
                                    action = { submitEmailChange() }
                                )
                            }
                        }
                    }
                )
        }
    }

    private fun submitPasswordChange() {
        hideKeyboard(newPasswordParentLayout)
        val isCurrentPasswordValid = currentPasswordLayout.validate()
        val isNewPasswordValid = newPasswordParentLayout.validate()
        if (isCurrentPasswordValid && isNewPasswordValid) {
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
                        displaySnackbar(
                            messageResId = R.string.account_credentials_password_success,
                            duration = Snackbar.LENGTH_LONG
                        )
                    },
                    { throwable ->
                        showAlertDialog {
                            setTitle(getString(R.string.account_credentials_password_fail))
                            when (throwable) {
                                is UpdateAccountException -> setMessage(throwable.apiErrorMessage)
                                else -> setMessage(throwable.toCommonErrorString(resources, true))
                            }
                            setPositiveButton(getString(R.string.ok)) { dialog, _ -> dialog.dismiss() }
                        }
                    }
                )
        }
    }

    private fun clearPasswordInputs() {
        newPasswordLayout.wording = ""
        newPasswordLayout.clearFocus()
        currentPasswordLayout.wording = ""
        currentPasswordLayout.clearFocus()
    }
}
