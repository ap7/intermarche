package com.intermarche.moninter.ui.account.management.credential

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.EmailUnchangedError
import com.intermarche.moninter.domain.account.AccountIdentityUseCases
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
    @BackgroundDispatcher private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountChangeMailForm())
    val uiState: StateFlow<AccountChangeMailForm> = _uiState

    fun updateUserInput(formInput: String) {
        if (!uiState.value.isLoading) {
            val validateEmail = formInput.isEmailValid()
            val isEmailValid = validateEmail == Either.OK
            _uiState.update {
                it.copy(
                    emailInput = formInput,
                    isInputValid = isEmailValid || formInput.isBlank(),
                    errorMessage = validateEmail.message.takeIf { it > 0 },
                    isChangeEmailCtaEnabled = isEmailValid
                )
            }
        }
    }

    fun changeAccountEmail() {
        viewModelScope.launch(backgroundDispatcher) {
            _uiState.update { it.copy(isLoading = true) }
            accountIdentityUseCases.updateEmail(uiState.value.emailInput).onFailure { error ->
                when (error) {
                    is EmailUnchangedError -> _uiState.update {
                        it.copy(
                            isLoading = false,
                            hasGlobalError = false,
                            errorMessage = R.string.account_credentials_error_same_email,
                            isInputValid = false
                        )
                    }
                    else -> _uiState.update { it.copy(isLoading = false, hasGlobalError = true) }
                }
            }.onSuccess {
                _uiState.update { it.copy(isLoading = false, showConfirmationDialog = true) }
            }
        }
    }

    fun onErrorMessageDismissed() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = false, hasGlobalError = false) }
        }
    }
}

@Suppress("UNCHECKED_CAST")
class AccountChangeMailViewModelFactory(
    private val accountIdentityUseCases: AccountIdentityUseCases
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AccountChangeMailViewModel(accountIdentityUseCases) as T
    }
}
