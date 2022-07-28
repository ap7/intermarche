package com.intermarche.moninter.ui.account.management.credential

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.view.inputmethod.EditorInfo
import android.widget.ScrollView
import android.widget.TextView
import android.widget.TextView.OnEditorActionListener
import androidx.core.widget.addTextChangedListener
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountChangePasswordActivityBinding
import com.intermarche.moninter.domain.account.UpdateAccountException
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.FormPasswordLayout
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.setImeOption
import com.intermarche.moninter.utils.showAutoFillConfirmation
import com.intermarche.moninter.utils.wording
import javax.inject.Inject

class AccountChangePasswordActivity :
    NavigableActivity(R.layout.account_change_password_activity, Type.ACCOUNT, false) {

    companion object {
        private const val MIN_SCROLL_OVERFLOW = 45
        private const val SCROLL_THROTTLE_TIME: Long = 200

        fun createIntent(source: Activity) = source.intentFor<AccountChangePasswordActivity>()
    }

    // ================================================
    // Fields
    // ================================================

    @Inject
    lateinit var factory: AccountChangePasswordViewModelFactory
    lateinit var viewModel: AccountChangePasswordViewModel
    private val bindings by bind<AccountChangePasswordActivityBinding>(R.id.account_credentials_layout)

    private val modifyPasswordButton by bindView<LoadingButton>(R.id.account_credentials_password_submit)
    private val currentPasswordLayout by bindView<FormTextInputLayout>(
        R.id.account_credentials_current_password_input_layout
    )
    private val newPasswordParentLayout by bindView<FormPasswordLayout>(
        R.id.account_credentials_new_password_parent_layout
    )
    private val newPasswordLayout by bindView<TextInputLayout>(R.id.password_input_layout)
    private val scrollView by bindView<ScrollView>(R.id.account_credential_modify_password_scrollview)
    private val obligatoryFieldsTextView by bindView<TextView>(R.id.mandatory_fields)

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

    // ================================================
    // Private methods
    // ================================================

    private val passwordTextWatcher: (s: CharSequence?, start: Int, before: Int, count: Int) ->
    Unit by lazy {
        { s: CharSequence?, _: Int, _: Int, _: Int ->
            currentPasswordLayout.editText?.setImeOption(EditorInfo.IME_ACTION_DONE)
            newPasswordLayout.editText?.setImeOption(EditorInfo.IME_ACTION_DONE)
            s.takeUnless { it.isNullOrBlank() }?.let {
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
            // reset to default style if strings are empty, button will remain disabled
            if (newPasswordLayout.editText?.text.isNullOrEmpty()) newPasswordLayout.error = null
        }
    }

    private fun initViews() {
        currentPasswordLayout.apply {
            validator = Field.RequiredField::validate
            textChangeListener = { viewModel.currentPassword = it }
            editText?.apply {
                this.doOnTextChanged(passwordTextWatcher)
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
                            obligatoryFieldsTextView.bottom + MIN_SCROLL_OVERFLOW
                        )
                    }, SCROLL_THROTTLE_TIME)
                }
            }
            addTextChangedListener(onTextChanged = passwordTextWatcher)
        }
    }

    private fun submitPasswordChange() {
        lifecycleScope.launchWhenResumed {
            hideKeyboard(newPasswordParentLayout)
            val isCurrentPasswordValid = currentPasswordLayout.validate()
            val isNewPasswordValid = newPasswordParentLayout.validate()

            if (isCurrentPasswordValid && isNewPasswordValid) {
                tagManager.sendSaveNewPassword()
                modifyPasswordButton.startAnimation()
                viewModel.updatePassword().onSuccess {
                    tagPasswordChangeStatus(true)
                    clearPasswordInputs()
                    displaySnackbar(
                        messageRes = R.string.account_credentials_password_success,
                        duration = Snackbar.LENGTH_LONG
                    )
                    setResult(Activity.RESULT_OK)
                    showAutoFillConfirmation()
                }.onFailure { throwable ->
                    tagPasswordChangeStatus(false)
                    showAlertDialog {
                        setTitle(getString(R.string.account_credentials_password_fail))
                        when (throwable) {
                            is UpdateAccountException -> setMessage(throwable.apiErrorMessage)
                            else -> setMessage(
                                throwable.toCommonErrorString(
                                    resources,
                                    true
                                )
                            )
                        }
                        setPositiveButton(getString(R.string.ok)) { dialog, _ -> dialog.dismiss() }
                    }
                }
                modifyPasswordButton.revertAnimation()
            }
        }
    }

    private fun clearPasswordInputs() {
        newPasswordLayout.wording = ""
        newPasswordLayout.clearFocus()
        currentPasswordLayout.wording = ""
        currentPasswordLayout.clearFocus()
    }

    private fun tagPasswordChangeStatus(isSuccess: Boolean) {
        tagManager.tagEvent(
            getString(R.string.interaction_change_password),
            getString(if (isSuccess) R.string.interaction_success else R.string.interaction_error)
        )
    }
}
