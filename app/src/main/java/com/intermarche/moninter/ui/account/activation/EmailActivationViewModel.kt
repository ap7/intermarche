package com.intermarche.moninter.ui.account.activation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.account.EmailActivationService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import proguard.annotation.Keep

class EmailActivationViewModel(
    private val emailActivationService: EmailActivationService,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConfirmationScreenUi())
    val uiState: StateFlow<ConfirmationScreenUi> = _uiState

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    fun activateEmail(token: String) {
        _uiState.update {
            it.copy(
                isLoading = true,
                template = null
            )
        }
        viewModelScope.launch(backgroundDispatcher) {
            emailActivationService.activateEmail(token)
                .onSuccess {
                    _singleEvent.emit(SingleEvent.EmailActivationSuccess)
                }
                .onFailure {
                    _singleEvent.emit(SingleEvent.EmailActivationFailure(it))
                }
        }
    }

    fun updateStateWithTemplate(uiTemplate: UiTemplate) {
        _uiState.update {
            it.copy(
                template = uiTemplate,
                isLoading = false
            )
        }
    }

    @Keep
    sealed class SingleEvent {
        @Keep
        object EmailActivationSuccess : SingleEvent()

        @Keep
        data class EmailActivationFailure(val throwable: Throwable) : SingleEvent()
    }
}

class EmailActivationViewModelFactory(private val emailActivationService: EmailActivationService) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return EmailActivationViewModel(emailActivationService) as T
    }
}
