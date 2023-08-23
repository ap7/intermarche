package com.intermarche.moninter.ui.checkout.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.reactivex.Observable

class CheckoutAuthenticationViewModel(
    private val checkoutAuthenticationUseCase: CheckoutAuthenticationUseCase,
) : ViewModel() {

    fun observeShopOrCartUpdates(): Observable<Pair<Boolean, Boolean>> =
        checkoutAuthenticationUseCase.observeShopOrCartUpdates()
}

class CheckoutAuthenticationViewModelFactory(
    private val checkoutAuthenticationUseCase: CheckoutAuthenticationUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CheckoutAuthenticationViewModel(checkoutAuthenticationUseCase) as T
    }
}
