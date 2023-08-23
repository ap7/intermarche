package com.intermarche.moninter.ui.account.management.credential

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.EmailUnchangedError
import com.intermarche.moninter.domain.account.AccountIdentityUseCases
import com.intermarche.moninter.domain.account.AlreadyUsedEmailException
import com.intermarche.moninter.domain.account.EmailDomainNotAcceptedException
import com.intermarche.moninter.domain.account.asMailInput
import com.intermarche.moninter.ui.account.management.credential.ui.AccountChangeMailForm
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.android.isEmailValid
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AccountChangeMailViewModel(
    private val accountIdentityUseCases: AccountIdentityUseCases,
    @BackgroundDispatcher private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountChangeMailForm())
    val uiState: StateFlow<AccountChangeMailForm> = _uiState

    fun updateUserInput(formInput: String) {
        if (!uiState.value.isLoading) {
            _uiState.update { oldState ->
                if (oldState.isInputValid) {
                    oldState.copy(
                        emailInput = formInput,
                    )
                } else {
                    val validateEmail = formInput.asMailInput().isEmailValid()
                    val isEmailValid = validateEmail == Either.OK
                    oldState.copy(
                        emailInput = formInput,
                        isInputValid = isEmailValid,
                        errorMessage = validateEmail.message.takeIf { it > 0 },
                    )
                }
            }
        }
    }

    fun changeAccountEmail() {
        viewModelScope.launch(backgroundDispatcher) {
            val validateEmail = _uiState.value.emailInput.isEmailValid()
            val isEmailValid = validateEmail == Either.OK
            if (isEmailValid) {
                saveMailUpdate()
            } else {
                _uiState.update { oldState ->
                    oldState.copy(
                        isInputValid = isEmailValid,
                        errorMessage = if (uiState.value.emailInput.isBlank()) {
                            R.string.signup_error_field_required
                        } else {
                            validateEmail.message.takeIf { it > 0 }
                        },
                    )
                }
            }
        }
    }

    private suspend fun saveMailUpdate() {
        _uiState.update { it.copy(isLoading = true) }
        accountIdentityUseCases.updateEmail(uiState.value.emailInput).onFailure { error ->
            _uiState.update {
                when (error) {
                    is EmailUnchangedError ->
                        it.copy(
                            isLoading = false,
                            hasGlobalError = false,
                            errorMessage = R.string.account_credentials_error_same_email,
                            isInputValid = false,
                            showUsedEmailErrorDialog = false,
                        )
                    is AlreadyUsedEmailException -> it.copy(
                        isLoading = false,
                        showConfirmationDialog = false,
                        hasGlobalError = false,
                        showUsedEmailErrorDialog = true,
                    )
                    is EmailDomainNotAcceptedException ->
                        it.copy(
                            isLoading = false,
                            hasGlobalError = false,
                            errorMessage = R.string.signup_email_domain_not_accepted,
                            isInputValid = false,
                            showUsedEmailErrorDialog = false,
                        )
                    else -> it.copy(
                        isLoading = false,
                        hasGlobalError = true,
                        showUsedEmailErrorDialog = false,
                        showConfirmationDialog = false,
                    )
                }
            }
        }.onSuccess {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    showUsedEmailErrorDialog = false,
                    hasGlobalError = false,
                    showConfirmationDialog = true,
                )
            }
        }
    }

    fun onErrorMessageDismissed() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    hasGlobalError = false,
                    showUsedEmailErrorDialog = false,
                )
            }
        }
    }
}

@Suppress("UNCHECKED_CAST")
class AccountChangeMailViewModelFactory(
    private val accountIdentityUseCases: AccountIdentityUseCases,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AccountChangeMailViewModel(accountIdentityUseCases) as T
    }
}
