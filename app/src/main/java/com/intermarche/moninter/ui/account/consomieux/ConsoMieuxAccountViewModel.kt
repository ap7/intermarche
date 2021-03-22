package com.intermarche.moninter.ui.account.consomieux

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.ObservableString

class ConsoMieuxAccountViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return ConsoMieuxAccountViewModel() as T
    }
}

class ConsoMieuxAccountViewModel() : ViewModel() {

    val redirectionLiveData: MutableLiveData<ConsoMieuxRedirection> = MutableLiveData()
    val isPreferencesAllowed = FeatureFlippingConfig.isSmartconsoQestionnaireEnabled()
    val isSavedMoneyAllowed = FeatureFlippingConfig.isConsomieuxSavedMoneyEnabled()

    fun savedMoneyClicked() {
        redirectionLiveData.value = ConsoMieuxRedirection.SAVED_MONEY
    }
    fun preferencesClicked() {
        redirectionLiveData.value = ConsoMieuxRedirection.PREFERENCES
    }

}

enum class ConsoMieuxRedirection {
    PREFERENCES,
    SAVED_MONEY
}
