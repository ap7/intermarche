package com.intermarche.moninter.ui.account.signup.optins

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.ui.account.signup.UiData
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import proguard.annotation.Keep

class SignUpOptinsViewModel(
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpOptinsState())
    val uiState: StateFlow<SignUpOptinsState> = _uiState

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    fun checkOptinsValid() {
        viewModelScope.launch(backgroundDispatcher) {
            _uiState.update { it.copy(loading = true) }
            _singleEvent.emit(SingleEvent.OptinsValidationSuccess(uiState.value))
        }
    }

    fun updateCheckboxType(type: OptinsCheckboxType) {
        viewModelScope.launch(backgroundDispatcher) {
            when (type) {
                OptinsCheckboxType.ITM_MAIL -> {
                    _uiState.update { it.copy(itmMail = !it.itmMail) }
                }

                OptinsCheckboxType.ITM_SMS -> {
                    _uiState.update { it.copy(itmSms = !it.itmSms) }
                }

                OptinsCheckboxType.PARNTER_MAIL -> {
                    _uiState.update { it.copy(partnerMail = !it.partnerMail) }
                }

                OptinsCheckboxType.PARTNER_SMS -> {
                    _uiState.update { it.copy(partnerSms = !it.partnerSms) }
                }

                OptinsCheckboxType.CUSTOM_COMM_OPTOUT -> {
                    _uiState.update { it.copy(customCommOptout = !it.customCommOptout) }
                }
            }
        }
    }

    fun expandCustomComm() {
        viewModelScope.launch(backgroundDispatcher) {
            _uiState.update {
                it.copy(customCommunicationExpanded = !it.customCommunicationExpanded)
            }
        }
    }

    fun updatePhoneNumber(value: String) {
        viewModelScope.launch(backgroundDispatcher) {
            _uiState.update { it.copy(phoneNumber = value) }
        }
    }

    fun initOptinsState(signUpFlowState: UiData.SignUpFlowState) {
        viewModelScope.launch(backgroundDispatcher) {
            _uiState.update {
                it.copy(
                    itmMail = signUpFlowState.itmMail,
                    itmSms = signUpFlowState.itmSms,
                    partnerMail = signUpFlowState.partnerMail,
                    partnerSms = signUpFlowState.partnerSms,
                    phoneNumber = signUpFlowState.phoneNumber,
                    customCommOptout = signUpFlowState.optoutCustomComm,
                )
            }
        }
    }
}

class SignUpOptinsViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SignUpOptinsViewModel() as T
    }
}

@Keep
sealed class SingleEvent {
    @Keep
    data class OptinsValidationSuccess(val state: SignUpOptinsState) : SingleEvent()
}
