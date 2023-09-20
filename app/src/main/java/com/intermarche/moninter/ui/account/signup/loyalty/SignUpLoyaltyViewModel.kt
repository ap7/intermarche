package com.intermarche.moninter.ui.account.signup.loyalty

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import proguard.annotation.Keep

class SignUpLoyaltyViewModel(
    loyaltyChoicesDelegate: LoyaltyCardChoicesDelegate = LoyaltyCardChoicesDelegateImpl(),
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(), LoyaltyCardChoicesDelegate by loyaltyChoicesDelegate {

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    fun checkLoyaltyValid() {
        viewModelScope.launch(backgroundDispatcher) {
            if (isLoyaltyChoicesValid()) {
                _singleEvent.emit(SingleEvent.LoyaltyValidationSuccess)
            } else {
                updateTOSError()
            }
        }
    }

    fun initLoyaltyState(loyaltyChoice: UiLoyaltyChoiceState?) {
        loyaltyChoice?.let {
            updateLoyaltyChoice(loyaltyChoice)
        }
    }
}

class SignUpLoyaltyViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SignUpLoyaltyViewModel() as T
    }
}

@Keep
sealed class SingleEvent {
    @Keep
    object LoyaltyValidationSuccess : SingleEvent()
}
