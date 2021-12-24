package com.intermarche.moninter.ui.account.management.smsoptin

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.SubmitSmsOptinAndPhoneInteractor
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.MOBILE
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

class RequestCellPhoneViewModelFactory(
    private val submitSmsInteractor: SubmitSmsOptinAndPhoneInteractor
) {
    fun supply() = RequestCellPhoneViewModel(submitSmsInteractor)
}

class RequestCellPhoneViewModel(
    private val submitSmsInteractor: SubmitSmsOptinAndPhoneInteractor,
    val validator: FormValidator = FormValidator()
) : ViewModel() {

    val cellphone = ObservableString("")

    val isLoading = ObservableBoolean(false)

    val serverError = ObservableInt()

    val phoneField = PhoneField(MOBILE) { Country(Country.FRANCE_CODE, "") }

    fun validate() {
        if (validator.validateForm()) {
            submit()
        }
    }

    fun cancel() {
        listener?.onCancel()
    }

    /* ****************************************
     * Listener
     * ****************************************/
    var listener: Listener? = null

    interface Listener {
        fun onCancel()
        fun onSuccess()
    }

    /* ****************************************
     * Internal
     * ****************************************/

    private val compositeDisposable = CompositeDisposable()

    private fun submit() {
        compositeDisposable += submitSmsInteractor.activateSmsOptinWithPhone(cellphone.get())
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe { isLoading.set(true) }
            .doAfterTerminate { isLoading.set(false) }
            .subscribe(
                { listener?.onSuccess() },
                { serverError.set(it.toCommonErrorStringRes(isWriteOperation = true)) }
            )
    }

    /* ****************************************
     * Lifecycle
     * ****************************************/

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}
