package com.intermarche.moninter.ui.checkout.payment

import android.net.Uri
import androidx.annotation.StringRes
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.PaymentUseCase
import com.intermarche.moninter.system.CART_PATH
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.checkout.payment.PaymentValidationViewModel.SingleEvent.BackToCart
import com.intermarche.moninter.ui.checkout.payment.PaymentValidationViewModel.SingleEvent.FinishError
import com.intermarche.moninter.ui.checkout.payment.PaymentValidationViewModel.SingleEvent.FinishSuccess
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PaymentValidationViewModel(
    private val paymentUseCase: PaymentUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    companion object {
        private const val PAYMENT_VALIDATION = "/paiement/validation"
    }

    val disposable = CompositeDisposable()

    sealed class SingleEvent {
        object FinishSuccess : SingleEvent()
        data class FinishError(val throwable: Throwable) : SingleEvent()
        data class BackToCart(@StringRes val reason: Int) : SingleEvent()
    }

    val singleEvent = LiveEvent<SingleEvent>()

    val resultObserver: MutableLiveData<String> = MutableLiveData()

    val isLoading = ObservableBoolean(false)
    var isRetry: Boolean = false

    fun handleRedirectUrl(url: Uri) {
        when {
            url.encodedPath?.matches(PAYMENT_VALIDATION.toRegex()) == true &&
                url.getQueryParameter(PaymentActivity.PAYLINE_TOKEN_PARAMETER_NAME) != null ->
                url.getQueryParameter(PaymentActivity.PAYLINE_TOKEN_PARAMETER_NAME)?.let {
                    validatePayment(it)
                }
            url.encodedPath?.matches(CART_PATH.toRegex()) == true ->
                singleEvent.pushEvent(BackToCart(R.string.payment_validation_error_drop))

            else ->
                singleEvent.pushEvent(FinishError(MissingTokenException()))
        }
    }

    private fun validatePayment(token: String) = viewModelScope.launch {
        isLoading.set(true)

        launch(backgroundDispatcher) {
            paymentUseCase.validateOrder(token, isRetry)
                .onSuccess {
                    launch(Dispatchers.Main) {
                        singleEvent.pushEvent(FinishSuccess)
                        isLoading.set(false)
                    }
                }.onFailure {
                    launch(Dispatchers.Main) {
                        singleEvent.pushEvent(FinishError(it))
                        isLoading.set(false)
                    }
                }
        }
    }

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }
}

class MissingTokenException() : Exception()

class PaymentValidationViewModelFactory(
    private val paymentUseCase: PaymentUseCase,
) : Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return PaymentValidationViewModel(paymentUseCase) as T
    }
}
