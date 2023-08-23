package com.intermarche.moninter.ui.account.management.offline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.domain.onboarding.IsFreshVisitorUseCase

class OfflineScreenViewModel(
    private val isFreshVisitorUseCase: IsFreshVisitorUseCase,
) : ViewModel() {
    suspend fun isFreshVisitor(): Boolean = isFreshVisitorUseCase.execute()
}

class OfflineScreenViewModelFactory(
    private val isFreshVisitorUseCase: IsFreshVisitorUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return OfflineScreenViewModel(isFreshVisitorUseCase) as T
    }
}
