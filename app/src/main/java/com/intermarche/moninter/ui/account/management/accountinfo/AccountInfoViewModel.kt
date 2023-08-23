package com.intermarche.moninter.ui.account.management.accountinfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.account.wallet.AccountWalletUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import proguard.annotation.Keep

class AccountInfoViewModel(
    private val accountWalletUseCase: AccountWalletUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    fun fetchAccountMeansOfPayment() {
        viewModelScope.launch(backgroundDispatcher) {
            _isLoading.emit(true)
            accountWalletUseCase.getAccountMeansOfPayments()
                .onSuccess {
                    _isLoading.emit(false)
                    _singleEvent.emit(SingleEvent.FetchWalletSuccess(it))
                }
                .onFailure {
                    _isLoading.emit(false)
                    _singleEvent.emit(SingleEvent.FetchWalletFailure(it))
                }
        }
    }

    @Keep
    sealed class SingleEvent {
        @Keep
        data class FetchWalletSuccess(val url: String) : SingleEvent()

        @Keep
        data class FetchWalletFailure(val throwable: Throwable) : SingleEvent()
    }
}

@Suppress("UNCHECKED_CAST")
class AccountInfoViewModelFactory(private val accountWalletUseCase: AccountWalletUseCase) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AccountInfoViewModel(accountWalletUseCase) as T
    }
}
