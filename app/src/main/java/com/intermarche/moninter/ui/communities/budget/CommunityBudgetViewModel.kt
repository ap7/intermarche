package com.intermarche.moninter.ui.communities.budget

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.ui.communities.BaseCommunityAttachmentViewModel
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
) : BaseCommunityAttachmentViewModel() {

    private val _singleEvent = MutableSharedFlow<SubscriptionEvent>()
    val singleEvent: SharedFlow<SubscriptionEvent> = _singleEvent

    private val _budgetForm = MutableStateFlow(CommunityBudgetDetailsUiState())
    val budgetForm: StateFlow<CommunityBudgetDetailsUiState> = _budgetForm

    val activityNameId = MutableLiveData(R.string.communities_budget_title)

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
                when (_budgetForm.value.screenState) {
                    CommunityBudgetScreenState.CONDITIONS -> {
                        activityNameId.postValue(R.string.communities_budget_attachment_title)
                        _budgetForm.update {
                            it.copy(screenState = CommunityBudgetScreenState.ATTACHMENT)
                        }
                    }
                    CommunityBudgetScreenState.ATTACHMENT -> {
                        val response = useCase.adhereToBudget(
                            listFiles.map {
                                Pair(it.first, it.third)
                            }
                        )
                        _singleEvent.emit(
                            if (response.isSuccess) {
                                SubscriptionEvent.SubscriptionSuccess
                            } else {
                                SubscriptionEvent.SubscriptionFailure(
                                    R.string.community_family_attachment_upload_error_generic
                                )
                            }
                        )
                    }
                    CommunityBudgetScreenState.HUB -> {
                        _budgetForm.update {
                            it.copy(screenState = CommunityBudgetScreenState.CONDITIONS)
                        }
                    }
                }
            }
        }
    }

    private fun checkErrors(): Boolean {
        return when (_budgetForm.value.screenState) {
            CommunityBudgetScreenState.CONDITIONS -> {
                if (!_budgetForm.value.conditionsChecked) {
                    _budgetForm.update {
                        it.copy(conditionsError = true)
                    }
                    true
                } else false
            }
            CommunityBudgetScreenState.ATTACHMENT -> {
                if (listFiles.isEmpty()) {
                    protectedAttachmentFiles.update {
                        it.copy(errorWording = R.string.communities_budget_attachment_quantity)
                    }
                    true
                } else false
            }
            CommunityBudgetScreenState.HUB -> false
        }
    }

    fun goToPreviousStepOrBack(): Boolean {
        return when (_budgetForm.value.screenState) {
            CommunityBudgetScreenState.HUB -> {
                true
            }
            CommunityBudgetScreenState.CONDITIONS -> {
                _budgetForm.update {
                    it.copy(screenState = CommunityBudgetScreenState.HUB)
                }
                false
            }
            CommunityBudgetScreenState.ATTACHMENT -> {
                _budgetForm.update {
                    it.copy(screenState = CommunityBudgetScreenState.CONDITIONS)
                }
                false
            }
        }
    }
}

data class CommunityBudgetDetailsUiState(
    val conditionsChecked: Boolean = false,
    val conditionsError: Boolean = false,
    val screenState: CommunityBudgetScreenState = CommunityBudgetScreenState.HUB,
)

enum class CommunityBudgetScreenState {
    HUB,
    CONDITIONS,
    ATTACHMENT
}
