package com.intermarche.moninter.ui.checkout.payment

import android.net.Uri
import androidx.annotation.StringRes
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.checkout.PaylineTransactionRefusedException
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.checkout.GetOrderValidationUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.CART_PATH
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.checkout.payment.PaymentValidationViewModel.SingleEvent.BackToCart
import com.intermarche.moninter.ui.checkout.payment.PaymentValidationViewModel.SingleEvent.BackToHomeTagTimeout
import com.intermarche.moninter.ui.checkout.payment.PaymentValidationViewModel.SingleEvent.FinishError
import com.intermarche.moninter.ui.checkout.payment.PaymentValidationViewModel.SingleEvent.FinishSuccess
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

class PaymentValidationViewModel(private val getOrderValidationUseCase: GetOrderValidationUseCase) :
    ViewModel() {

    companion object {
        private const val PAYMENT_VALIDATION = "/paiement/validation"
    }

    val disposable = CompositeDisposable()

    sealed class SingleEvent {
        object FinishSuccess : SingleEvent()
        data class FinishError(val throwable: Throwable) : SingleEvent()
        data class BackToCart(@StringRes val reason: Int) : SingleEvent()
        object BackToHomeTagTimeout : SingleEvent()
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

    private fun validatePayment(token: String) {
        isLoading.set(true)
        disposable += getOrderValidationUseCase.validateOrder(token, isRetry)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                singleEvent.pushEvent(FinishSuccess)
                isLoading.set(false)
            }, {
                when (it) {
                    is UnavailableServiceException ->
                        singleEvent.pushEvent(BackToHomeTagTimeout)
                    is PaylineTransactionRefusedException ->
                        singleEvent.pushEvent(BackToCart(R.string.error_validation_payment_refused))

                    else -> singleEvent.pushEvent(FinishError(it))
                }
                isLoading.set(false)
            })
    }

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }
}

class MissingTokenException() : Exception()

class PaymentValidationViewModelFactory(
    private val getOrderValidationUseCase: GetOrderValidationUseCase
) : Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return PaymentValidationViewModel(getOrderValidationUseCase) as T
    }
}
