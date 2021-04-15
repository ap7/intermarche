package com.intermarche.moninter.ui.account.consomieux

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig

class AccountConsoMieuxViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return AccountConsoMieuxViewModel() as T
    }
}

class AccountConsoMieuxViewModel : ViewModel() {

    val redirectionLiveData: MutableLiveData<ConsoMieuxRedirection> = MutableLiveData()
    val isPreferencesAllowed = FeatureFlippingConfig.isSmartconsoQestionnaireEnabled()
    val isSavingsAllowed = FeatureFlippingConfig.isConsomieuxSavedMoneyEnabled()
    val isSpendableAllowed = FeatureFlippingConfig.isConsomieuxSpendableMoneyEnabled()

    fun savingsClicked() {
        redirectionLiveData.value = ConsoMieuxRedirection.SAVINGS
    }

    fun spendableClicked() {
        redirectionLiveData.value = ConsoMieuxRedirection.SPENDABLE
    }

    fun preferencesClicked() {
        redirectionLiveData.value = ConsoMieuxRedirection.PREFERENCES
    }

}

enum class ConsoMieuxRedirection {
    PREFERENCES,
    SAVINGS,
    SPENDABLE
}
