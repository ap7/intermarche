package com.intermarche.moninter.system

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.data.network.checkout.PaylineTransactionRefusedException
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.checkout.GetOrderValidationUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

class PaymentValidationViewModel(private val getOrderValidationUseCase: GetOrderValidationUseCase) : ViewModel() {

    companion object {
        const val ERROR_ACTION_PAYMENT_REFUSED = "error-action-payment-refuesed"
        const val ERROR_ACTION_DROP = "error-action-drop"
        const val ERROR_ACTION_RETRY = "error-action-retry"
    }

    val disposable = CompositeDisposable()


    val resultObserver: MutableLiveData<String> = MutableLiveData()

    fun validatePayment(token: String) {
        disposable += getOrderValidationUseCase.validateOrder(token)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    // TODO: 20210205 - refact this result observer, as no data are send
                    //  in result anymore.
                    resultObserver.postValue("")
                           }, {

                               when (it) {
                                   is UnavailableServiceException -> {
                                       resultObserver.postValue(ERROR_ACTION_RETRY)
                                   }
                                   is PaylineTransactionRefusedException -> {
                                       resultObserver.postValue(ERROR_ACTION_PAYMENT_REFUSED)
                                   }

                                   else -> {
                                       resultObserver.postValue(ERROR_ACTION_DROP)
                                   }
                               }
                           })
    }

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }
}

class PaymentValidationViewModelFactory(private val getOrderValidationUseCase: GetOrderValidationUseCase) {
    fun supply(): PaymentValidationViewModel {
        return PaymentValidationViewModel(getOrderValidationUseCase)
    }
}
