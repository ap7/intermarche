package com.intermarche.moninter.ui.communities.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.ui.communities.families.attachment.SubscriptionEvent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CommunityBudgetViewModelFactory(
    private val useCase: CommunityFamilyUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CommunityBudgetViewModel(useCase) as T
    }
}

class CommunityBudgetViewModel(
    private val useCase: CommunityFamilyUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) :
    ViewModel() {

    private val _singleEvent = MutableSharedFlow<SubscriptionEvent>()
    val singleEvent: SharedFlow<SubscriptionEvent> = _singleEvent

    private val _budgetForm = MutableStateFlow(CommunityBudgetDetailsUiState())
    val budgetForm: StateFlow<CommunityBudgetDetailsUiState> = _budgetForm

    fun updateConditions() {
        _budgetForm.update {
            val newCheckedValue = !it.conditionsChecked
            it.copy(
                conditionsChecked = newCheckedValue,
                conditionsError = !newCheckedValue,
            )
        }
    }

    fun goToNextStep() {
        viewModelScope.launch(backgroundDispatcher) {
            if (!checkErrors()) {
                _singleEvent.emit(
                    SubscriptionEvent.SubscriptionFailure(
                        R.string.ok
                    )
                )
            }
        }
    }

    private fun checkErrors(): Boolean {
        return if (!_budgetForm.value.conditionsChecked) {
            _budgetForm.update {
                it.copy(conditionsError = true)
            }
            true
        } else false
    }
}

data class CommunityBudgetDetailsUiState(
    val conditionsChecked: Boolean = false,
    val conditionsError: Boolean = false
)
