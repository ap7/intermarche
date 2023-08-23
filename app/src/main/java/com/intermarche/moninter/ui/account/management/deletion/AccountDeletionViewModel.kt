package com.intermarche.moninter.ui.account.management.deletion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.AccountService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AccountDeletionViewModel(
    val accountRepository: AccountService,
    val userProfile: UserProfile,
    val userSession: UserSession,
    val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _state = MutableStateFlow<AccountDeletionUiState>(AccountDeletionUiState.Init)
    val state: StateFlow<AccountDeletionUiState> = _state

    fun deleteAccount() {
        viewModelScope.launch(backgroundDispatcher) {
            userProfile.getAuthProfile()?.accountId?.let {
                _state.emit(AccountDeletionUiState.Loading)
                accountRepository.delete(it)
                    .onSuccess {
                        userSession.signOut()
                        _state.emit(AccountDeletionUiState.FinishWithSuccess)
                    }
                    .onFailure {
                        _state.emit(AccountDeletionUiState.ShowError)
                    }
            } ?: _state.emit(AccountDeletionUiState.ShowError)
        }
    }
}

class AccountDeletionViewModelFactory(
    val accountRepository: AccountService,
    val userProfile: UserProfile,
    val userSession: UserSession,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AccountDeletionViewModel(
            accountRepository,
            userProfile,
            userSession,
        ) as T
    }
}
