package com.intermarche.moninter.ui.communities.budget

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.domain.community.CommunityStatusResponse
import com.intermarche.moninter.domain.community.CommunityType
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ui.communities.BaseCommunityAttachmentViewModel
import com.intermarche.moninter.ui.communities.CommunitiesUIState
import com.intermarche.moninter.ui.communities.CommunitiesUIStateInfos
import com.intermarche.moninter.ui.communities.families.attachment.SubscriptionEvent
import com.intermarche.moninter.utils.DateFormatter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.temporal.ChronoUnit
import timber.log.Timber

class CommunityBudgetViewModelFactory(
    private val useCase: CommunityFamilyUseCase,
    private val now: Now
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CommunityBudgetViewModel(useCase, now) as T
    }
}

class CommunityBudgetViewModel(
    private val useCase: CommunityFamilyUseCase,
    private val now: Now,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : BaseCommunityAttachmentViewModel() {

    private val _singleEvent = MutableSharedFlow<SubscriptionEvent>()
    val singleEvent: SharedFlow<SubscriptionEvent> = _singleEvent

    private val _budgetForm = MutableStateFlow(CommunityBudgetDetailsUiState())
    val budgetForm: StateFlow<CommunityBudgetDetailsUiState> = _budgetForm

    private val _communityStatus = MutableStateFlow(
        CommunitiesUIState(
            CommunitiesUIStateInfos.BUDGET, CommunityType.LIMITED_BUDGET
        )
    )
    val communityStatus: StateFlow<CommunitiesUIState> = _communityStatus

    val activityNameId = MutableLiveData(R.string.communities_budget_title)

    private var statusResponse: CommunityStatusResponse? = null

    fun getStatus() {
        viewModelScope.launch(backgroundDispatcher) {
            val response = useCase.getBudgetStatus()
            if (response.isSuccess) {
                response.getOrNull()?.let { safeResponse ->
                    statusResponse = safeResponse
                    _communityStatus.update {
                        it.copy(
                            status = safeResponse.status,
                            refusalExplanation = safeResponse.reasonForRefusal,
                            validationDate = safeResponse.validationDate?.let {
                                DateFormatter.format(it)
                            },
                            expirationDate = safeResponse.expirationDate?.let {
                                DateFormatter.format(it)
                            },
                            cancellationDate = safeResponse.cancellationDate?.let {
                                DateFormatter.format(it)
                            },
                            remainingDays = safeResponse.expirationDate?.let {
                                ChronoUnit.DAYS.between(now.localDate(), it).toInt()
                            },
                            expiresAfterToday = safeResponse.expirationDate?.let {
                                it.isAfter(now.localDate())
                            }
                        )
                    }
                }
            } else {
                Timber.e("Error while fetchings status")
            }
        }
    }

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
                            },
                            useCase.getApiStatusFromResponse(
                                statusResponse?.status,
                                statusResponse?.expirationDate
                            )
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
