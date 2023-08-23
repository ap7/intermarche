package com.intermarche.moninter.ui.account.resetPassword

import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.account.EmailActivationService
import com.intermarche.moninter.domain.account.ResetPasswordActivationError
import com.intermarche.moninter.domain.account.ResetPasswordUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.account.resetPassword.TypeEventPasswordResetRequest.EmailNewActivationRequestEvent
import com.intermarche.moninter.ui.account.resetPassword.TypeEventPasswordResetRequest.EmailNewActivationSuccess
import com.intermarche.moninter.ui.account.resetPassword.TypeEventPasswordResetRequest.ErrorMessageEvent
import com.intermarche.moninter.ui.account.resetPassword.TypeEventPasswordResetRequest.HideKeyBord
import com.intermarche.moninter.ui.account.resetPassword.TypeEventPasswordResetRequest.ResetPassWordSuccess
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.android.isEmailValid
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class PasswordResetRequestViewModelFactoryBuilder(
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val emailActivationService: EmailActivationService,
) {
    fun build(email: String): Factory {
        return object : Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PasswordResetRequestViewModel(
                    email,
                    resetPasswordUseCase,
                    emailActivationService = emailActivationService,
                ) as T
            }
        }
    }

    fun buildNewPasswordView(token: String): Factory {
        return object : Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NewPasswordViewModel(token, resetPasswordUseCase) as T
            }
        }
    }
}

class PasswordResetRequestViewModel(
    email: String,
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val emailActivationService: EmailActivationService,
) : ViewModel() {
    val compositeDisposable = CompositeDisposable()
    var shouldShowError = false
    val emailField: ObservableString = ObservableString(email)
        .apply {
            addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
                override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                    onChange()
                    if (!shouldShowError) shouldShowError = true
                }
            })
        }
    val isValid: ObservableField<Boolean?> = ObservableField(email.isEmailValid().value)
    val error: ObservableInt =
        ObservableInt(if (!shouldShowError) Either.OK.message else email.isEmailValid().message)
    val isLoading: ObservableBoolean = ObservableBoolean(false)
    private val _onEvent: MutableLiveData<TypeEventPasswordResetRequest> = MutableLiveData()
    val onEvent: LiveData<TypeEventPasswordResetRequest> = _onEvent

    fun requestPasswordReset() {
        val emailRequest = emailField.get()
        compositeDisposable += resetPasswordUseCase.requestResetPassword(emailField.get())
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe {
                isLoading.set(true)
                _onEvent.value = HideKeyBord
            }
            .subscribe({
                isLoading.set(false)
                _onEvent.value = ResetPassWordSuccess(emailRequest)
            }, {
                Timber.e(it)
                isLoading.set(false)
                _onEvent.value =
                    if (it is ResetPasswordActivationError) {
                        EmailNewActivationRequestEvent(
                            emailRequest,
                            messageRes = string.email_not_activited_error_message,
                        )
                    } else {
                        ErrorMessageEvent(it.toCommonErrorStringRes(isWriteOperation = true))
                    }
            })
    }

    fun requestEmailActivationNewToken(email: String) {
        compositeDisposable += emailActivationService.requestNewActivationToken(email)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe {
                isLoading.set(true)
            }.subscribe({
                isLoading.set(false)
                _onEvent.value = EmailNewActivationSuccess(email)
            }, {
                Timber.e(it)
                isLoading.set(false)
                _onEvent.value = ErrorMessageEvent(it.toCommonErrorStringRes(true))
            })
    }

    fun onChange() {
        emailField.get().isEmailValid().let {
            isValid.set(it.value)
            error.set(it.message)
        }
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}

sealed class TypeEventPasswordResetRequest {
    class ResetPassWordSuccess(val email: String) : TypeEventPasswordResetRequest()
    class EmailNewActivationRequestEvent(val email: String, val messageRes: Int) :
        TypeEventPasswordResetRequest()

    class EmailNewActivationSuccess(val email: String) : TypeEventPasswordResetRequest()
    class ErrorMessageEvent(val messageRes: Int) : TypeEventPasswordResetRequest()
    object HideKeyBord : TypeEventPasswordResetRequest()
}
