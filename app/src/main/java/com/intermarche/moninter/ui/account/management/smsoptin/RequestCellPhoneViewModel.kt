package com.intermarche.moninter.ui.account.management.smsoptin

import android.arch.lifecycle.ViewModel
import android.databinding.ObservableBoolean
import android.databinding.ObservableInt
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.SubmitSmsOptinAndPhoneInteractor
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.MOBILE
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable

class RequestCellPhoneViewModelFactory(private val submitSmsInteractor: SubmitSmsOptinAndPhoneInteractor) {
    fun supply() = RequestCellPhoneViewModel(submitSmsInteractor)
}

class RequestCellPhoneViewModel(private val submitSmsInteractor: SubmitSmsOptinAndPhoneInteractor, val validator: FormValidator = FormValidator()) : ViewModel() {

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
                .subscribe({ listener?.onSuccess() },
                           { serverError.set(it.toCommonErrorStringRes(isWriteOperation = true)) })
    }

    /* ****************************************
     * Lifecycle
     * ****************************************/

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}