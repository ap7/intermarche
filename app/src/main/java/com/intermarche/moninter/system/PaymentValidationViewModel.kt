package com.intermarche.moninter.system

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.data.network.checkout.InvalidOrderSnapshotException
import com.intermarche.moninter.data.network.checkout.OnlinePaymentNotSupportedException
import com.intermarche.moninter.data.network.checkout.PaylineTransactionRefusedException
import com.intermarche.moninter.data.network.checkout.RefusedPaymentCardException
import com.intermarche.moninter.data.network.checkout.RefusedPaymentException
import com.intermarche.moninter.data.network.checkout.SessionExpiredException
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.checkout.GetOrderValidationUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

class PaymentValidationViewModel(private val getOrderValidationUseCase: GetOrderValidationUseCase) : ViewModel() {

    companion object {
        const val ERROR_ACTION_PAYMENT_REFUSED = "error-action-payment-refused"
        const val ERROR_ACTION_DROP = "error-action-drop"
        const val PAYLINE_DEEPLINK_ERROR_ACTION = "PAYLINE_DEEPLINK_ERROR_ACTION"
        const val ERROR_TIMEOUT = "ERROR_TIMEOUT"
        const val ERROR_INVALID_SNAPSHOT = "ERROR_INVALID_SNAPSHOT"
        const val ERROR_MEAN_OF_PAYMENT = "ERROR_MEAN_OF_PAYMENT"
        const val ERROR_SESSION_EXPIRED = "ERROR_SESSION_EXPIRED"
        const val ORDER_SUCCESS = "ORDER_SUCCESS"
    }

    val disposable = CompositeDisposable()


    val resultObserver: MutableLiveData<String> = MutableLiveData()

    val isLoading = ObservableBoolean(false)

    fun validatePayment(token: String) {
        isLoading.set(true)
        disposable += getOrderValidationUseCase.validateOrder(token)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               resultObserver.postValue(ORDER_SUCCESS)
                               isLoading.set(false)
                           }, {
                               when (it) {

                                   is UnavailableServiceException -> {
                                       resultObserver.postValue(ERROR_TIMEOUT)
                                   }

                                   is PaylineTransactionRefusedException -> {
                                       resultObserver.postValue(ERROR_ACTION_PAYMENT_REFUSED)
                                   }

                                   is InvalidOrderSnapshotException, is RefusedPaymentException -> {
                                       resultObserver.postValue(ERROR_INVALID_SNAPSHOT)
                                   }

                                   is OnlinePaymentNotSupportedException, is RefusedPaymentCardException -> {
                                       resultObserver.postValue(ERROR_MEAN_OF_PAYMENT)
                                   }

                                   is SessionExpiredException -> {
                                       resultObserver.postValue(ERROR_SESSION_EXPIRED)
                                   }

                                   else -> {
                                       resultObserver.postValue(ERROR_ACTION_DROP)
                                   }
                               }
                               isLoading.set(false)
                           })
    }

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }

    fun getAccountId(): String? {
        return getOrderValidationUseCase.getAccountId()
    }
}

class PaymentValidationViewModelFactory(private val getOrderValidationUseCase: GetOrderValidationUseCase) : Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return PaymentValidationViewModel(getOrderValidationUseCase) as T
    }
}
