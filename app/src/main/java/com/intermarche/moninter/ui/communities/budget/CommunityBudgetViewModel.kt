package com.intermarche.moninter.ui.communities.budget

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.BackgroundDispatcher
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.SCREEN_COMMUNITIES_BUDGET_CHECK
import com.intermarche.moninter.core.analytics.SCREEN_COMMUNITIES_BUDGET_FILES
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.domain.community.CommunityStatus
import com.intermarche.moninter.domain.community.CommunityStatusType
import com.intermarche.moninter.domain.community.CommunityType
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ui.communities.CommunitiesUIState
import com.intermarche.moninter.ui.communities.CommunitiesUIStateInfos
import com.intermarche.moninter.ui.communities.CommunityBaseViewModel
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
    private val useCase: CommunityFamilyUseCase,
    private val now: Now,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CommunityBudgetViewModel(useCase, now) as T
    }
}

class CommunityBudgetViewModel(
    private val useCase: CommunityFamilyUseCase,
    private val now: Now,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : CommunityBaseViewModel(useCase) {

    private val _singleEvent = MutableSharedFlow<SubscriptionEvent>()
    val singleEvent: SharedFlow<SubscriptionEvent> = _singleEvent

    private val _budgetForm = MutableStateFlow(CommunityBudgetDetailsUiState())
    val budgetForm: StateFlow<CommunityBudgetDetailsUiState> = _budgetForm

    private val _communityStatus = MutableStateFlow(
        CommunitiesUIState(
            CommunitiesUIStateInfos.BUDGET,
            CommunityType.LIMITED_BUDGET,
        ),
    )
    val communityStatus: StateFlow<CommunitiesUIState> = _communityStatus

    val pageChanged = MutableLiveData(CommunityBudgetScreenState.CONDITIONS)

    fun updateConditions() {
        _budgetForm.update {
            val newCheckedValue = !it.conditionsChecked
            it.copy(
                conditionsChecked = newCheckedValue,
                conditionsError = !newCheckedValue,
            )
        }
    }

    fun goToNextStep(type: CommunityStatusType) {
        viewModelScope.launch(backgroundDispatcher) {
            if (!checkErrors()) {
                when (_budgetForm.value.screenState) {
                    CommunityBudgetScreenState.CONDITIONS -> {
                        pageChanged.postValue(CommunityBudgetScreenState.ATTACHMENT)
                        _budgetForm.update {
                            it.copy(screenState = CommunityBudgetScreenState.ATTACHMENT)
                        }
                        protectedAttachmentFiles.update {
                            it.copy(errorWording = null)
                        }
                    }
                    CommunityBudgetScreenState.ATTACHMENT -> {
                        protectedAttachmentFiles.update {
                            it.copy(loading = true)
                        }
                        val response = useCase.adhereToBudget(
                            listFiles.map {
                                Pair(it.first, it.third)
                            },
                            type,
                        )
                        _singleEvent.emit(
                            if (response.isSuccess) {
                                SubscriptionEvent.SubscriptionSuccess
                            } else {
                                protectedAttachmentFiles.update {
                                    it.copy(loading = false)
                                }
                                SubscriptionEvent.SubscriptionFailure(
                                    R.string.community_family_attachment_upload_error_generic,
                                )
                            },
                        )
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
                } else {
                    false
                }
            }
            CommunityBudgetScreenState.ATTACHMENT -> {
                if (listFiles.isEmpty()) {
                    protectedAttachmentFiles.update {
                        it.copy(errorWording = R.string.communities_budget_attachment_quantity)
                    }
                    true
                } else {
                    false
                }
            }
        }
    }

    fun goToPreviousStepOrBack(): Boolean {
        return when (_budgetForm.value.screenState) {
            CommunityBudgetScreenState.CONDITIONS -> {
                true
            }
            CommunityBudgetScreenState.ATTACHMENT -> {
                _budgetForm.update {
                    pageChanged.postValue(CommunityBudgetScreenState.CONDITIONS)
                    it.copy(screenState = CommunityBudgetScreenState.CONDITIONS)
                }
                protectedAttachmentFiles.update {
                    it.copy(errorWording = null)
                }
                false
            }
        }
    }

    fun setEditModeIfNeeded(communityStatus: CommunityStatus?) {
        if (communityStatus == CommunityStatus.VALIDE) {
            _budgetForm.update {
                it.copy(
                    conditionsChecked = true,
                    editMode = true,
                )
            }
        }
    }
}

data class CommunityBudgetDetailsUiState(
    val conditionsChecked: Boolean = false,
    val conditionsError: Boolean = false,
    val screenState: CommunityBudgetScreenState = CommunityBudgetScreenState.CONDITIONS,
    val editMode: Boolean = false,
)

enum class CommunityBudgetScreenState(val trackingValue: String, val pageName: Int) {
    CONDITIONS(SCREEN_COMMUNITIES_BUDGET_CHECK, R.string.communities_budget_title),
    ATTACHMENT(SCREEN_COMMUNITIES_BUDGET_FILES, R.string.communities_budget_title),
}
