package com.intermarche.moninter.ui.account.management.accountinfo

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.domain.account.AccountWalletUseCase
import com.intermarche.moninter.domain.account.MeansOfPaymentResponse
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single

class AccountInfoViewModel(private val accountWalletUseCase: AccountWalletUseCase) : ViewModel() {
    private val _isLoading = MutableLiveData(false)
    val isLoading = _isLoading
    fun observeAccountMeansOfPayment(): Single<MeansOfPaymentResponse> =
        accountWalletUseCase.observeMeansOfPayments()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe { _isLoading.postValue(true) }
            .doFinally { _isLoading.postValue(false) }
}

@Suppress("UNCHECKED_CAST")
class AccountInfoViewModelFactory(private val accountWalletUseCase: AccountWalletUseCase) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return AccountInfoViewModel(accountWalletUseCase) as T
    }
}
