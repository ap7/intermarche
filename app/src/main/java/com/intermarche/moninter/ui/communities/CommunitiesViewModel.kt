package com.intermarche.moninter.ui.communities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.community.CommunityFamilyChild
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.domain.community.CommunityStatus
import com.intermarche.moninter.domain.community.CommunityStatusResponse
import com.intermarche.moninter.domain.community.CommunityStatusType
import com.intermarche.moninter.domain.community.CommunityType
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.utils.DateFormatter.communityDateFormatter
import com.intermarche.moninter.utils.DateFormatter.format
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.temporal.ChronoUnit
import timber.log.Timber

class CommunitiesViewModelFactory(val useCase: CommunityFamilyUseCase, val now: Now) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CommunitiesViewModel(useCase, now) as T
    }
}

class CommunitiesViewModel(
    private val useCase: CommunityFamilyUseCase,
    private val now: Now,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _callStatus: MutableStateFlow<State<List<CommunityStatusResponse>>> =
        MutableStateFlow(State.Loading())
    val callStatus: StateFlow<State<List<CommunityStatusResponse>>> = _callStatus

    private val _communityBaby = MutableStateFlow(
        CommunitiesUIState(CommunitiesUIStateInfos.BABY, CommunityType.BABY),
    )
    val communityBaby: StateFlow<CommunitiesUIState> = _communityBaby

    private val _communityFamily = MutableStateFlow(
        CommunitiesUIState(CommunitiesUIStateInfos.FAMILY, CommunityType.BIG_FAMILY),
    )
    val communityFamily: StateFlow<CommunitiesUIState> = _communityFamily

    private val _communityBudget = MutableStateFlow(
        CommunitiesUIState(CommunitiesUIStateInfos.BUDGET, CommunityType.LIMITED_BUDGET),
    )
    val communityBudget: StateFlow<CommunitiesUIState> = _communityBudget

    private val statusResponse: ArrayList<CommunityStatusResponse> = arrayListOf()

    fun getStatus() {
        viewModelScope.launch(backgroundDispatcher) {
            _callStatus.update {
                State.Loading()
            }
            val response = useCase.getAllStatuses()
            if (response.isSuccess) {
                response.getOrNull()?.let { listResponse ->
                    _callStatus.update {
                        State.Success(listResponse)
                    }
                    statusResponse.clear()
                    statusResponse.addAll(listResponse)
                    getResponse(CommunityType.BABY)?.let { matchingResponse ->
                        updateCommunityStatus(matchingResponse, _communityBaby)
                    }
                    getResponse(CommunityType.BIG_FAMILY)?.let { matchingResponse ->
                        updateCommunityStatus(matchingResponse, _communityFamily)
                    }
                    getResponse(CommunityType.LIMITED_BUDGET)?.let { matchingResponse ->
                        updateCommunityStatus(matchingResponse, _communityBudget)
                    }
                }
            } else {
                response.exceptionOrNull()?.let { throwable ->
                    _callStatus.update {
                        State.Error(throwable)
                    }
                }
                Timber.e("Error while fetchings status")
            }
        }
    }

    private fun updateCommunityStatus(
        matchingResponse: CommunityStatusResponse,
        community: MutableStateFlow<CommunitiesUIState>,
    ) {
        val pregnancyOngoing = if (matchingResponse.communityType == CommunityType.BABY) {
            matchingResponse.communityDetails
                ?.children?.firstOrNull()?.birthDate?.let { false } ?: true
        } else {
            false
        }

        community.update {
            it.copy(
                type = matchingResponse.communityType,
                status = matchingResponse.status,
                refusalExplanation = matchingResponse.reasonForRefusal,
                validationDate = matchingResponse.validationDate?.let { format(it) },
                expirationDate = matchingResponse.expirationDate?.let { format(it) },
                cancellationDate = matchingResponse.cancellationDate?.let { format(it) },
                remainingDays = matchingResponse.expirationDate?.let {
                    ChronoUnit.DAYS.between(now.localDate(), it).toInt()
                },
                pregnancyOngoing = pregnancyOngoing,
                validSubscription = matchingResponse.expirationDate?.let {
                    it.isAfter(now.localDate())
                },
            )
        }
    }

    fun getFamilyChildren(): List<CommunityFamilyChild> {
        return getResponse(CommunityType.BIG_FAMILY)?.let {
            it.communityDetails?.children?.map { child ->
                val birthDate = child.birthDate?.format(communityDateFormatter) ?: ""
                CommunityFamilyChild(child.firstName, child.lastName ?: "", birthDate)
            }
        } ?: kotlin.run { emptyList() }
    }

    fun getBabyInfos(): CommunityFamilyChild? {
        return getResponse(CommunityType.BABY)?.communityDetails?.children?.firstOrNull()
            ?.let { child ->
                val birthDate = child.birthDate?.format(communityDateFormatter)
                val dueDate = child.dueDate?.format(communityDateFormatter)
                CommunityFamilyChild(child.firstName, child.lastName ?: "", birthDate, dueDate)
            }
    }

    fun getApiTypeFromCommunityType(type: CommunityType): CommunityStatusType {
        return useCase.getApiTypeFromCommunityType(getResponse(type))
    }

    fun getCommunityStatus(type: CommunityType) =
        getResponse(type)?.status ?: CommunityStatus.INCONNU

    fun getResponse(type: CommunityType) = statusResponse.firstOrNull { it.communityType == type }
}

data class CommunitiesUIState(
    val uiState: CommunitiesUIStateInfos,
    val type: CommunityType,
    val status: CommunityStatus? = null,
    val expirationDate: String? = null,
    val validationDate: String? = null,
    val cancellationDate: String? = null,
    val refusalExplanation: String? = null,
    val remainingDays: Int? = null,
    val pregnancyOngoing: Boolean? = null,
    val validSubscription: Boolean? = null,
)
