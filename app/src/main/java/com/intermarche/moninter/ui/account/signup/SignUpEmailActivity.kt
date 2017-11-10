package com.intermarche.moninter.ui.account.signup

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.Field.EmailField
import com.intermarche.moninter.ui.Field.PasswordField
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.account.signin.SignInActivity
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.tint
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject


class SignUpEmailActivity : SignUpFlowActivity(R.layout.signup_email_activity) {


    companion object {
        fun createIntent(source: Context) = source.intentFor<SignUpEmailActivity>()
        private const val LOGIN_REQUEST_CODE = 1001
    }

    private val storeChange by bindView<TextView>(R.id.signup_email_selectedstore_change)
    private val storeName by bindView<TextView>(R.id.signup_email_selectedstore_name)
    private val storeAddress by bindView<TextView>(R.id.signup_email_selectedstore_address)
    private val storeCity by bindView<TextView>(R.id.signup_email_selectedstore_city)

    private val emailInputLayout by bindView<FormTextInputLayout>(R.id.signup_email_textinput_email)
    private val passwordInputLayout by bindView<FormTextInputLayout>(R.id.signup_email_textinput_password)
    private val progressButton by bindView<LoadingButton>(R.id.signup_email_next_button)
    private lateinit var disposable: CompositeDisposable

    private var alertDialog: AlertDialog? = null

    private val formValidator = FormValidator()

    @Inject override lateinit var viewModel: SignUpViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        viewModel.shouldResetSignUpFlow = false
        super.onCreate(savedInstanceState)

        // Check if this is root activity to display or not back in toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(!isTaskRoot)
        toolbar?.setNavigationOnClickListener { finish() }

        val formContainer = findViewById<ViewGroup>(R.id.signup_form_container)
        formContainer.setOnFocusChangeListener { v, hasFocus -> if (hasFocus) hideKeyboard(v) }

        formValidator.setFormRootView(formContainer)

        emailInputLayout.apply {
            validator = EmailField::validate
            textChangeListener = { viewModel.form.email = it }
        }
        passwordInputLayout.apply {
            validator = PasswordField::validate
            textChangeListener = { viewModel.form.password = it }
            editText!!.setOnEditorActionListener(TextView.OnEditorActionListener { view, _, _ ->
                hideKeyboard(view)
                attemptSubmit()
                return@OnEditorActionListener true
            })
        }

        progressButton.setOnClickListener {
            attemptSubmit()
        }
        findViewById<View>(R.id.signup_email_later_button).setOnClickListener {
            injector.releaseSignUpComponent()
            goTo(HomeActivity.createIntent(this))
            finish()
        }
        storeChange.apply {
            compoundDrawables[1].tint(getColorCompat(R.color.accent))
            setOnClickListener { StoreLocatorActivity.startForResult(this@SignUpEmailActivity, 1) }
        }
    }

    private fun bindStore(store: Store) {
        viewModel.form.storeId = store.id
        storeName.text = SpannableStringBuilder(store.modelLabel)
                .apply {
                    setSpan(ForegroundColorSpan(getColorCompat(R.color.accent)), 0,
                            store.modelLabel.length,
                            Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                }.append(" ${store.tradeNameLabel} ${store.address.townLabel}")
        storeAddress.text = store.address.address
        storeCity.text = "${store.address.postCode} ${store.address.townLabel}"
    }

    override fun onStart() {
        super.onStart()
        disposable = CompositeDisposable()
        disposable += viewModel.observePreferredStore().subscribe(this::bindStore)
    }

    private fun attemptSubmit() {

        if (formValidator.validateForm()) {
            disposable += viewModel.validateCredentials()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe { progressButton.startAnimation() }
                    .doFinally { progressButton.revertAnimation() }
                    .subscribe(
                            {
                                goTo(SignUpIdentityActivity.createIntent(this@SignUpEmailActivity))
                            },
                            { t ->
                                when (t) {
                                    is EmailAlreadyExistException -> {
                                        alertDialog = showAlertDialog {
                                            setTitle(R.string.signup_email_error_dialog_already_exist_title)
                                            setMessage(R.string.signup_email_error_dialog_already_exist_message)
                                            setPositiveButton(R.string.signup_email_error_dialog_already_exist_action) { dialog, _ ->
                                                dialog.dismiss()
                                                goTo(SignInActivity.createIntent(this@SignUpEmailActivity), LOGIN_REQUEST_CODE)
                                            }
                                        }
                                    }
                                    is InactiveAccountException -> {
                                        alertDialog = showAlertDialog {
                                            setTitle(R.string.signup_email_error_dialog_inactive_account_title)
                                            setMessage(R.string.signup_email_error_dialog_inactive_account_message)
                                            setPositiveButton(R.string.signup_email_error_dialog_inactive_account_action) { dialog, _ -> dialog.dismiss() }
                                        }
                                    }
                                    else -> {
                                        alertDialog = showAlertDialog {
                                            setTitle(R.string.signup_email_error_dialog_unkown_title)
                                            t.message?.let { setMessage(it) }
                                            setPositiveButton(android.R.string.ok) { dialog, _ -> dialog.dismiss() }
                                        }
                                    }
                                }
                            }
                    )
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == LOGIN_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            injector.releaseSignUpComponent()
            goTo(HomeActivity.createIntent(this@SignUpEmailActivity))
            finish()
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        injector.releaseSignUpComponent()
    }

    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
    }

    override fun onStop() {
        super.onStop()
        disposable.dispose()
    }

    override fun onDestroy() {
        super.onDestroy()
        progressButton.dispose()
    }
}
