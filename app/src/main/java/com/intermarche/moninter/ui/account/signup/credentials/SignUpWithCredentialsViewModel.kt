package com.intermarche.moninter.ui.account.signup.credentials

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.CaptchaErrorException
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.EmailActivationService
import com.intermarche.moninter.domain.account.EmailAlreadyUsedWithSocialAccountException
import com.intermarche.moninter.domain.account.EmailDomainNotAcceptedException
import com.intermarche.moninter.domain.account.InvalidEmailException
import com.intermarche.moninter.domain.account.asMailInput
import com.intermarche.moninter.domain.account.signup.AccountSignupErrorHandler
import com.intermarche.moninter.domain.account.signup.EmailAlreadyExistException
import com.intermarche.moninter.domain.account.signup.InactiveAccountException
import com.intermarche.moninter.domain.store.StoreNotSelectedException
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.account.signup.FormStateHandlerDelegate
import com.intermarche.moninter.ui.account.signup.FormStateHandlerDelegateImpl
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import proguard.annotation.Keep

class SignUpWithCredentialsViewModel(
    private val accountService: AccountService,
    private val emailActivationService: EmailActivationService,
    val captchaKey: String,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(),
    FormStateHandlerDelegate by FormStateHandlerDelegateImpl() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    init {
        viewModelScope.launch(backgroundDispatcher) {
            _uiState.update {
                it.copy(
                    isSocialLoginEnabled = FeatureFlippingConfig.isSocialLoginWithGoogleEnabled() ||
                        FeatureFlippingConfig.isSocialLoginWithAppleEnabled(),
                )
            }
        }
    }

    fun validateCredentials(captchaToken: String?) {
        viewModelScope.launch(backgroundDispatcher) {
            val email = getFields().firstOrNull { it is FormItem.EmailItem }?.value
            val password = getFields().firstOrNull { it is FormItem.PasswordItem }?.value
            email?.asMailInput()?.let {
                accountService.validateCredentials(it, password, captchaToken).onSuccess {
                    _singleEvent.emit(SingleEvent.EmailValidationSuccess)
                }.onFailure { throwable ->
                    val error = AccountSignupErrorHandler.handleSignupError(throwable)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            dialogUIState = getErrorFromThrowable(error),
                        )
                    }
                }
            } ?: _uiState.update {
                it.copy(
                    isLoading = false,
                    dialogUIState = getErrorFromThrowable(InvalidEmailException()),
                )
            }
        }
    }

    @Suppress("LongMethod")
    private fun getErrorFromThrowable(throwable: Throwable): DialogUIState? = when (throwable) {
        is EmailAlreadyExistException -> {
            DialogUIState(
                titleRes = R.string.signup_email_error_dialog_already_exist_title,
                messageRes = R.string.signup_email_error_dialog_already_exist_message,
                primaryActionLabelRes = R.string.signup_email_error_dialog_already_exist_action,
                secondaryActionLabelRes = R.string.cancel,
                primaryAction = {
                    viewModelScope.launch(backgroundDispatcher) {
                        _singleEvent.emit(SingleEvent.LaunchSignIn)
                    }
                    dismissErrorDialog()
                },
            )
        }

        is InvalidEmailException -> {
            DialogUIState(
                titleRes = R.string.signup_error_invalid_email_title,
                messageRes = R.string.signup_error_invalid_email,
                primaryActionLabelRes = R.string.ok,
                primaryAction = {
                    dismissErrorDialog()
                },
            )
        }

        is EmailDomainNotAcceptedException -> {
            updateEmailFieldWithError(R.string.signup_email_domain_not_accepted)
            null
        }

        is EmailAlreadyUsedWithSocialAccountException -> {
            DialogUIState(
                titleRes =
                R.string.signup_email_error_dialog_already_linked_with_social_account_title,
                messageRes =
                R.string.signup_email_error_dialog_already_linked_with_social_account_message,
                primaryActionLabelRes = R.string.understood,
                primaryAction = {
                    dismissErrorDialog()
                },
            )
        }

        is InactiveAccountException -> {
            DialogUIState(
                titleRes = R.string.signup_email_error_dialog_inactive_account_title,
                messageRes = R.string.signup_email_error_dialog_inactive_account_message,
                primaryActionLabelRes = R.string.signup_email_error_dialog_inactive_account_action,
                secondaryActionLabelRes = R.string.cancel,
                primaryAction = {
                    viewModelScope.launch(backgroundDispatcher) {
                        _singleEvent.emit(SingleEvent.RequestNewActivationLink)
                    }
                    dismissErrorDialog()
                },
                secondaryAction = {
                    dismissErrorDialog()
                },
            )
        }

        is StoreNotSelectedException -> {
            DialogUIState(
                titleRes = R.string.signup_store_selected_not_found,
                messageRes = R.string.signup_select_a_store_message,
                primaryActionLabelRes = R.string.ok,
                primaryAction = { dismissErrorDialog() },
            )
        }

        is CaptchaErrorException -> {
            DialogUIState(
                titleRes = R.string.error_title,
                messageRes = R.string.captcha_error_message,
                primaryActionLabelRes = R.string.understood,
                primaryAction = { dismissErrorDialog() },
            )
        }

        else -> {
            DialogUIState(
                titleRes = R.string.signup_email_error_dialog_unkown_title,
                messageString = throwable.message,
                primaryActionLabelRes = R.string.ok,
                primaryAction = { dismissErrorDialog() },
            )
        }
    }

    private fun dismissErrorDialog() {
        _uiState.update {
            it.copy(dialogUIState = null)
        }
    }

    fun requestNewActivationLink() {
        viewModelScope.launch(backgroundDispatcher) {
            val email = getFields().firstOrNull { it is FormItem.EmailItem }?.value
            email?.let {
                emailActivationService.requestNewActivationLink(it).onSuccess {
                    _singleEvent.emit(SingleEvent.ShowResendActivationMailSuccess)
                }.onFailure {
                    _singleEvent.emit(SingleEvent.ShowResendActivationMailError(it))
                }
            }
        }
    }

    fun updateLoading(isLoading: Boolean) {
        _uiState.update {
            it.copy(
                isLoading = isLoading,
            )
        }
    }

    fun updateNumberOfSteps(number: Int) {
        _uiState.update {
            it.copy(
                numberOfSteps = number,
            )
        }
    }
}

class SignUpWithCredentialsViewModelFactory(
    private val accountService: AccountService,
    private val emailActivationService: EmailActivationService,
    private val captchaKey: String,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SignUpWithCredentialsViewModel(
            accountService,
            emailActivationService,
            captchaKey,
        ) as T
    }
}

@Keep
sealed class SingleEvent {
    @Keep
    object ShowResendActivationMailSuccess : SingleEvent()

    @Keep
    data class ShowResendActivationMailError(val throwable: Throwable) : SingleEvent()

    @Keep
    object EmailValidationSuccess : SingleEvent()

    @Keep
    object LaunchSignIn : SingleEvent()

    @Keep
    object RequestNewActivationLink : SingleEvent()
}
