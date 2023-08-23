package com.intermarche.moninter.ui.account.management.socialAccount

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.account.ManageIncompleteAccountUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

class SocialAccountCompletionViewModel(
    private val manageIncompleteAccountUseCase: ManageIncompleteAccountUseCase,
) : ViewModel() {

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    init {
        checkAccount()
    }

    private fun checkAccount() {
        viewModelScope.launch {
            when (manageIncompleteAccountUseCase.execute()) {
                ManageIncompleteAccountUseCase.Action.Finish ->
                    _singleEvent.emit(SingleEvent.Finish)
                is ManageIncompleteAccountUseCase.Action.ShouldChooseStore ->
                    _singleEvent.emit(SingleEvent.GoToStoreLoc)
                is ManageIncompleteAccountUseCase.Action.ShouldShowAccountIncompleteForm ->
                    _singleEvent.emit(
                        SingleEvent.GoToAccountCompletionForm,
                    )
            }
        }
    }

    sealed class SingleEvent {
        object GoToStoreLoc : SingleEvent()
        object GoToAccountCompletionForm : SingleEvent()
        object Finish : SingleEvent()
    }
}

class SocialAccountCompletionViewModelFactory(
    private val manageIncompleteAccountUseCase: ManageIncompleteAccountUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SocialAccountCompletionViewModel(manageIncompleteAccountUseCase) as T
    }
}
