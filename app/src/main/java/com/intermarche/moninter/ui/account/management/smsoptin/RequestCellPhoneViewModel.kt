package com.intermarche.moninter.ui.account.management.smsoptin

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.MOBILE
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

class RequestCellPhoneViewModelFactory(
    private val updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return RequestCellPhoneViewModel(updateAccountInformationsUseCase) as T
    }
}

class RequestCellPhoneViewModel(
    private val updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
    val validator: FormValidator = FormValidator(),
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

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
        viewModelScope.launch {
            _singleEvent.emit(SingleEvent.Cancel)
        }
    }

    /* ****************************************
     * Internal
     * ****************************************/

    private fun submit() {
        isLoading.set(true)
        viewModelScope.launch(backgroundDispatcher) {
            val accountRequest = AccountRequestBuilder.createAccountRequest {
                this.cellPhone = cellphone.get()
                optins {
                    smsItm = true
                }
            }
            updateAccountInformationsUseCase.execute(accountRequest)
                .onSuccess {
                    isLoading.set(false)
                    _singleEvent.emit(SingleEvent.UpdateSuccessful)
                }
                .onFailure {
                    isLoading.set(false)
                    _singleEvent.emit(SingleEvent.UpdateFailed(it))
                }
        }
    }

    sealed class SingleEvent {
        object UpdateSuccessful : SingleEvent()
        data class UpdateFailed(val throwable: Throwable) : SingleEvent()
        object Cancel : SingleEvent()
    }
}
