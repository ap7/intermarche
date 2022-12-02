package com.intermarche.moninter.ui.account.consomieux

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.bilanconso.ReportsUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await

class AccountConsoMieuxViewModelFactory(
    private val reportsUseCase: ReportsUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AccountConsoMieuxViewModel(reportsUseCase) as T
    }
}

class AccountConsoMieuxViewModel(
    private val reportsUseCase: ReportsUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    private val _customScore = MutableStateFlow(true)
    val customScore: StateFlow<Boolean> = _customScore

    fun getCustomScore() {
        viewModelScope.launch(backgroundDispatcher) {
            kotlin.runCatching {
                _customScore.value = if (FeatureFlippingConfig.isConsomieuxFormV2Enabled()) {
                    reportsUseCase.isCustomScore()
                } else {
                    reportsUseCase.getScoreStatus().await()
                }
            }
        }
    }
}
