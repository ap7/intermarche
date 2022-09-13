package com.intermarche.moninter.ui.communities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.community.CommunityFamilyUseCase
import com.intermarche.moninter.domain.community.CommunityStatusResponse
import com.intermarche.moninter.domain.community.CommunityType
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class CommunitiesViewModelFactory(val useCase: CommunityFamilyUseCase) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CommunitiesViewModel(useCase) as T
    }
}

class CommunitiesViewModel(
    private val useCase: CommunityFamilyUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    private val _communityBaby = MutableStateFlow(
        CommunitiesUIState(CommunitiesUIStateType.BABY, null)
    )
    val communityBaby: StateFlow<CommunitiesUIState> = _communityBaby

    private val _communityFamily = MutableStateFlow(
        CommunitiesUIState(CommunitiesUIStateType.FAMILY, null)
    )
    val communityFamily: StateFlow<CommunitiesUIState> = _communityFamily

    init {
        viewModelScope.launch(backgroundDispatcher) {
            val response = useCase.getFamilyAndBabyStatus()
            if (response.isSuccess) {
                response.getOrNull()?.let { listResponse ->
                    listResponse.firstOrNull { response ->
                        response.communityType == CommunityType.BABY
                    }?.let { matchingResponse ->
                        _communityBaby.update {
                            it.copy(status = matchingResponse)
                        }
                    }
                    listResponse.firstOrNull { response ->
                        response.communityType == CommunityType.BIG_FAMILY
                    }?.let { matchingResponse ->
                        _communityFamily.update {
                            it.copy(status = matchingResponse)
                        }
                    }
                }
            } else {
                Timber.e("Error while fetchings status")
            }
        }
    }
}

data class CommunitiesUIState(
    val type: CommunitiesUIStateType,
    val status: CommunityStatusResponse?
)
