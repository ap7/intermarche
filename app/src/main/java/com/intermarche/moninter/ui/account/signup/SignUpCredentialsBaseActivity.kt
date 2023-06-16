package com.intermarche.moninter.ui.account.signup

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.method.LinkMovementMethod
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.compose.ui.platform.ComposeView
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.SignupEmailActivityBinding
import com.intermarche.moninter.domain.CaptchaErrorException
import com.intermarche.moninter.domain.account.EmailAlreadyUsedWithSocialAccountException
import com.intermarche.moninter.domain.account.EmailDomainNotAcceptedException
import com.intermarche.moninter.domain.account.InvalidEmailException
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreNotSelectedException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.PagerViewBaseActivity
import com.intermarche.moninter.ui.account.activation.EmailActivationManager
import com.intermarche.moninter.ui.account.recaptcha.RecaptchaManager
import com.intermarche.moninter.ui.account.recaptcha.RecaptchaMangerImpl
import com.intermarche.moninter.ui.account.signup.credentials.SignUpCredentialsScreenCompose
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.shared.views.form.Field.EmailField
import com.intermarche.moninter.ui.shared.views.form.Field.StrongPasswordField
import com.intermarche.moninter.ui.shared.views.form.FormPasswordLayout
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.launchSignInFragment
import com.intermarche.moninter.utils.setImeOption
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject
import kotlinx.coroutines.launch

abstract class SignUpCredentialsBaseActivity :
    PagerViewBaseActivity(R.layout.signup_email_activity),
    SignInDialog.Callbacks,
    RequestNewActivationMailServiceDelegate by RequestNewActivationMailServiceDelegateImpl(),
    RecaptchaManager by RecaptchaMangerImpl() {
    override var id: Int? = null
    override var screenNamesList: List<String>? =
        listOf(SignUpCredentialsBaseActivity::class.java.simpleName)

    companion object {
        const val ARG_FROM_LOYALTY = "arg_from_loyalty"
        const val ARG_IS_FIRST_STARTUP = "arg-is-first-startup"
    }

    private val backPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            injector.releaseSignUpComponent()
            if (isTaskRoot && isFirstStartup) {
                goTo(HomeActivity.createIntent(this@SignUpCredentialsBaseActivity))
            }
            finish()
        }
    }

    abstract val onValidationCallback: () -> Unit
    private val emailInputLayout by bindView<FormTextInputLayout>(
        R.id.signup_email_textinput_email
    )
    private val passwordInputParentLayout by bindView<FormPasswordLayout>(
        R.id.signup_email_textinput_password_parent

    )
    private val passwordInputLayout by bindView<TextInputLayout>(R.id.password_input_layout)
    private val tosTextView by bindView<TextView>(R.id.signup_terms_of_service)
    private val tosTextViewForeground by bindView<View>(R.id.signup_terms_of_service_foreground)
    private val seeMore by bindView<LinearLayout>(R.id.see_more)
    private val progressButton by bindView<LoadingButton>(R.id.signup_email_next_button)
    private val scrollView by bindView<ScrollView>(R.id.scrollview)
    private val newPasswordConditionSpecialChar by bindView<TextView>(
        R.id.password_condition_special_char
    )
    private lateinit var disposable: CompositeDisposable

    private var alertDialog: AlertDialog? = null

    private val formValidator = FormValidator()

    @Inject
    lateinit var viewModel: SignUpViewModel
    private val bindings by bind<SignupEmailActivityBinding>(R.id.signup_email_layout)
    private var isFirstStartup = false
    protected var isFromLoyalty = false

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        bindings.model = viewModel
        // Check if this is root activity to display or not back in toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(!isTaskRoot)
        toolbar?.setNavigationOnClickListener { finish() }

        isFirstStartup = intent.getBooleanExtra(ARG_IS_FIRST_STARTUP, isFirstStartup)
        isFromLoyalty = intent.getBooleanExtra(ARG_FROM_LOYALTY, false)
        initConnectWithSocialProviderSection()
        initForm()
        onBackPressedDispatcher.addCallback(this, backPressedCallback)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                collectEvents()
            }
        }
    }

    private fun initConnectWithSocialProviderSection() {
        findViewById<ComposeView>(R.id.signup_create_account_with_google_compose_section).apply {
            if (FeatureFlippingConfig.isSocialLoginWithGoogleEnabled() ||
                FeatureFlippingConfig.isSocialLoginWithAppleEnabled()
            ) {
                setContent {
                    SignUpCredentialsScreenCompose(
                        providers = listOf(
                            LoginProvider.Google(),
                            LoginProvider.Apple()
                        ).filter { it.isActivated }
                    ) {
                        when (it) {
                            is LoginProvider.Apple,
                            is LoginProvider.Google -> {
                                tagManager.tagInteractionSignUpWithProvider(
                                    it.trackingLabel
                                )
                                launchSignInFragment(it)
                            }

                            else -> Unit
                        }
                    }
                }
            }
        }
    }

    private fun initForm() {
        val formContainer = findViewById<ViewGroup>(R.id.signup_form_container)
        formContainer.setOnFocusChangeListener { v, hasFocus -> if (hasFocus) hideKeyboard(v) }

        formValidator.setFormRootView(formContainer)
        emailInputLayout.apply {
            validator = EmailField::validate
            textChangeListener = { viewModel.form.email = it }
            editText?.apply {
                setOnFocusChangeListener { _, hasFocus ->
                    if (!hasFocus) {
                        validateFullForm()
                    }
                }
                doOnTextChanged { _, _, _, _ ->
                    if (emailInputLayout.error != null) {
                        validateFullForm()
                    }
                }
            }
        }

        passwordInputParentLayout.apply {
            validator = StrongPasswordField::validate
            textChangeListener = { viewModel.form.password = it }
        }

        passwordInputLayout.editText?.apply {
            setOnEditorActionListener(
                TextView.OnEditorActionListener { view, _, _ ->
                    hideKeyboard(view)
                    attemptSubmit()
                    return@OnEditorActionListener true
                }
            )
            setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        scrollView.smoothScrollTo(
                            0,
                            newPasswordConditionSpecialChar.bottom
                        )
                    }, 200)
                }
            }
            doOnTextChanged { _, _, _, _ -> validateFullForm() }
        }

        tosTextView.apply {
            wording = getString(R.string.full_form_submit_long_terms_of_service).toHtmlSpanned()
            movementMethod = LinkMovementMethod.getInstance()
        }
        seeMore.setOnClickListener {
            tosTextViewForeground.go(true)
            tosTextView.maxLines = Int.MAX_VALUE
            seeMore.go(true)
        }
        progressButton.setOnClickListener { attemptSubmit() }
        findViewById<View>(R.id.signup_email_later_button).setOnClickListener {
            manageNextStep()
        }
    }

    override fun onStart() {
        super.onStart()
        disposable = CompositeDisposable()
        disposable += viewModel.observePreferredStore()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(this::storeObtained)
        tagManager.apply {
            if (isFirstStartup) {
                sendFirstSignUpCredentialsViewTag()
            } else {
                sendSignUpCredentialsViewTag()
            }
        }
    }

    override fun onSupportNavigateUp() = finish().let { true }

    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
    }

    override fun onResume() {
        super.onResume()
        if (EmailActivationManager.isUserHasValidateFormActivation) {
            EmailActivationManager.isUserHasValidateFormActivation = false
            backPressedCallback.handleOnBackPressed()
        }
    }

    override fun onStop() {
        super.onStop()
        disposable.dispose()
    }

    override fun onDestroy() {
        super.onDestroy()
        progressButton.dispose()
    }

    // ================================================
    // Methods
    // ================================================

    private fun storeObtained(store: Store) {
        viewModel.form.storeId = store.id
    }

    private fun attemptSubmit() {
        if (viewModel.form.storeId == null) {
            handleError(StoreNotSelectedException())
        } else if (formValidator.validateForm()) {
            bindings.signupEmailLayout.clearFocus()
            progressButton.startAnimation()
            checkCaptcha(
                this,
                viewModel.captchaKey,
                RecaptchaManager.CaptchaLog.VERIFY_EMAIL,
                {
                    viewModel.validateCredentials(it)
                },
                {
                    progressButton.revertAnimation()
                    showAlertDialog {
                        setTitle(R.string.error_title)
                        setMessage(R.string.error_tech_message)
                        setPositiveButton(R.string.understood) { dialog, _ ->
                            dialog.dismiss()
                        }
                    }
                }
            )
        }
    }

    private fun manageNextStep() {
        injector.releaseSignUpComponent()
        if (isTaskRoot || isFirstStartup) {
            goTo(HomeActivity.createIntent(this))
            finish()
        } else {
            finish()
        }
    }

    @Suppress("LongMethod")
    private fun handleError(t: Throwable) {
        when (t) {
            is EmailAlreadyExistException -> {
                alertDialog = showAlertDialog {
                    setTitle(R.string.signup_email_error_dialog_already_exist_title)
                    setMessage(R.string.signup_email_error_dialog_already_exist_message)
                    setPositiveButton(R.string.signup_email_error_dialog_already_exist_action) { dialog, _ ->
                        dialog.dismiss()
                        launchSignInFragment()
                    }
                    setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
                }
                if (isFirstStartup) tagManager.sendExistingSignUpCredentialsViewTag()
            }

            is InvalidEmailException -> {
                alertDialog = showAlertDialog {
                    setTitle(R.string.signup_error_invalid_email_title)
                    setMessage(R.string.signup_error_invalid_email)
                    setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                }
            }

            is EmailDomainNotAcceptedException -> {
                emailInputLayout.error = getString(R.string.signup_email_domain_not_accepted)
            }

            is EmailAlreadyUsedWithSocialAccountException -> {
                alertDialog = showAlertDialog {
                    setTitle(
                        R.string.signup_email_error_dialog_already_linked_with_social_account_title
                    )
                    setMessage(
                        R.string
                            .signup_email_error_dialog_already_linked_with_social_account_message
                    )
                    setPositiveButton(
                        R.string.understood
                    ) { dialog, _ ->
                        dialog.dismiss()
                    }
                }
            }

            is InactiveAccountException -> {
                alertDialog = showAlertDialog {
                    setTitle(R.string.signup_email_error_dialog_inactive_account_title)
                    setMessage(R.string.signup_email_error_dialog_inactive_account_message)
                    setPositiveButton(
                        R.string.signup_email_error_dialog_inactive_account_action
                    ) { dialog, _ ->
                        dialog.dismiss()
                        viewModel.requestNewActivationLink()
                    }
                    setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
                }
            }

            is StoreNotSelectedException -> {
                alertDialog = showAlertDialog {
                    setTitle(R.string.signup_store_selected_not_found)
                    setMessage(R.string.signup_select_a_store_message)
                    setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                }
            }

            is CaptchaErrorException -> {
                alertDialog = showAlertDialog {
                    setTitle(R.string.error_title)
                    setMessage(R.string.captcha_error_message)
                    setPositiveButton(R.string.understood) { dialog, _ -> dialog.dismiss() }
                }
            }

            else -> {
                alertDialog = showAlertDialog {
                    setTitle(R.string.signup_email_error_dialog_unkown_title)
                    t.message?.let { setMessage(it) }
                    setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                }
            }
        }
    }

    private suspend fun collectEvents() {
        viewModel.singleEvent.collect {
            when (it) {
                is SignUpViewModel.SingleEvent.EmailValidationError -> {
                    progressButton.revertAnimation()
                    handleError(it.throwable)
                }

                SignUpViewModel.SingleEvent.EmailValidationSuccess -> {
                    progressButton.revertAnimation()
                    tagManager.apply {
                        if (isFirstStartup) {
                            sendFirstValidSignUpCredentialsViewTag()
                        } else {
                            sendValidSignUpCredentialsViewTag()
                        }
                    }
                    onValidationCallback()
                }

                is SignUpViewModel.SingleEvent.ShowResendActivationMailError,
                SignUpViewModel.SingleEvent.ShowResendActivationMailSuccess -> {
                    handleNewActivationMailResponseEvent(this, it) {
                        viewModel.requestNewActivationLink()
                    }
                }

                else -> Unit
            }
        }
    }

    private fun validateFullForm() {
        viewModel.isProgressButtonEnabledWithStyle.set(false)
        emailInputLayout.editText?.setImeOption(EditorInfo.IME_ACTION_DONE)
        passwordInputLayout.editText?.setImeOption(EditorInfo.IME_ACTION_DONE)

        val isEmailValid = emailInputLayout.validate(hideErrorIfEmpty = true)
        val isPasswordValid = passwordInputParentLayout.validate(hideErrorIfEmpty = true)
        if (isEmailValid) {
            emailInputLayout.editText?.setImeOption(EditorInfo.IME_ACTION_NEXT)
        }

        if (isEmailValid && isPasswordValid) {
            passwordInputLayout.editText?.setImeOption(EditorInfo.IME_ACTION_SEND)
            viewModel.isProgressButtonEnabledWithStyle.set(true)
        }
    }
    // ================================================
    // SignInFragment Callbacks
    // ================================================

    override fun onSignInSuccess(loginProvider: LoginProvider) {
        manageNextStep()
    }

    override fun onSignInFailure() {
        displaySnackbar(
            messageRes = R.string.signin_email_error_dialog_unknown_msg,
            duration = Snackbar.LENGTH_LONG
        )
    }
}
