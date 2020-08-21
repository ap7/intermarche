package com.intermarche.moninter.system

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.data.network.UnavailableServiceException
import com.intermarche.moninter.domain.payment.PaymentRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

class PaymentValidationViewModel(private val paymentRepository: PaymentRepository) : ViewModel() {

    companion object {
        const val ERROR_ACTION_DROP = "error-action-drop"
        const val ERROR_ACTION_RETRY = "error-action-retry"
    }

    val disposable = CompositeDisposable()


    val resultObserver: MutableLiveData<String> = MutableLiveData()

    fun validatePayment(token: String) {
        disposable += paymentRepository.getCommandValidation(token)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ paymentResponse ->
                               resultObserver.postValue(paymentResponse.commandId)
                           }, {
                               if (it is UnavailableServiceException) {
                                   resultObserver.postValue(ERROR_ACTION_RETRY)
                               } else {
                                   resultObserver.postValue(ERROR_ACTION_DROP)
                               }
                           })
    }

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }
}

class PaymentValidationViewModelFactory(private val paymentRepository: PaymentRepository) {
    fun supply(): PaymentValidationViewModel {
        return PaymentValidationViewModel(paymentRepository)
    }
}