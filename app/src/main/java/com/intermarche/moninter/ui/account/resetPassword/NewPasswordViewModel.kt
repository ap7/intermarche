package com.intermarche.moninter.ui.account.resetPassword

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.account.ResetPasswordUseCase
import com.intermarche.moninter.domain.account.TokenNewPasswordNotValidError
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.account.resetPassword.TypeEventNewPassword.ErrorMessageEvent
import com.intermarche.moninter.ui.account.resetPassword.TypeEventNewPassword.GoToStepOne
import com.intermarche.moninter.ui.account.resetPassword.TypeEventNewPassword.HideKeyBord
import com.intermarche.moninter.ui.account.resetPassword.TypeEventNewPassword.RequestNewToken
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign


class NewPasswordViewModel(private val token: String, private val restPasswordUseCase: ResetPasswordUseCase) : ViewModel() {

    private val compositeDisposable = CompositeDisposable()
    val passwordField: ObservableString = ObservableString("")

    val isValid: ObservableField<Boolean?> = ObservableField(false)
    val isLoading: ObservableBoolean = ObservableBoolean(false)
    private val _onEvent: MutableLiveData<TypeEventNewPassword> = MutableLiveData()
    val onEvent: LiveData<TypeEventNewPassword> = _onEvent
    fun requestNewPassword() {
        compositeDisposable += restPasswordUseCase.setNewPassword(token, passwordField.get())
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    isLoading.set(true)
                    _onEvent.value = HideKeyBord
                }
                .subscribe({
                               isLoading.set(false)
                               _onEvent.value = TypeEventNewPassword.Success
                           }, {
                               isLoading.set(false)
                               _onEvent.value = if (it is TokenNewPasswordNotValidError) RequestNewToken else ErrorMessageEvent(messageRes = it.toCommonErrorStringRes(true))

                           })
    }

    fun requestNewToken(email: String?) {
        if (email != null) {
            compositeDisposable += restPasswordUseCase.requestResetPassword(email)
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe {
                        isLoading.set(true)
                    }.subscribe({
                                    isLoading.set(false)
                                    _onEvent.value = TypeEventNewPassword.RequestResetPasswordSuccess(email)
                                }, {
                                    isLoading.set(false)
                                    _onEvent.value = TypeEventNewPassword.ErrorMessageEvent(messageRes = it.toCommonErrorStringRes(true))

                                })
        } else {
            _onEvent.value = GoToStepOne
        }
    }


    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    val validationListener: (Boolean) -> Unit = {
        isValid.set(it)
    }
}

sealed class TypeEventNewPassword {
    object Success : TypeEventNewPassword()
    object RequestNewToken : TypeEventNewPassword()
    class ErrorMessageEvent(val messageRes: Int) : TypeEventNewPassword()
    object GoToStepOne : TypeEventNewPassword()
    class RequestResetPasswordSuccess(val email: String) : TypeEventNewPassword()
    object HideKeyBord : TypeEventNewPassword()

}


