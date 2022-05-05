package com.intermarche.moninter.ui.communities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class CommunitiesViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CommunitiesViewModel() as T
    }
}

class CommunitiesViewModel : ViewModel() {
    private val _communityBaby = MutableStateFlow(CommunitiesUIState.BABY)
    val communityBaby: StateFlow<CommunitiesUIState> = _communityBaby

    private val _communityFamily = MutableStateFlow(CommunitiesUIState.FAMILY)
    val communityFamily: StateFlow<CommunitiesUIState> = _communityFamily
}
