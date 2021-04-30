package com.intermarche.moninter.ui.account.consomieux

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig

class AccountConsoMieuxViewModelFactory(val userProfile: UserProfile) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return AccountConsoMieuxViewModel(userProfile) as T
    }
}

class AccountConsoMieuxViewModel(private val userProfile: UserProfile) : ViewModel() {

    val redirectionLiveData: MutableLiveData<ConsoMieuxRedirection> = MutableLiveData()
    val isPreferencesAllowed = FeatureFlippingConfig.isSmartconsoQestionnaireEnabled()
    val isSavingsAllowed = FeatureFlippingConfig.isConsomieuxSavedMoneyEnabled()
    val isSpendableAllowed = FeatureFlippingConfig.isWipConsomieuxSpendableMoneyEnabled()
    val isProductsAllowed = FeatureFlippingConfig.isConsomieuxProductsDetailsEnabled()

    fun savingsClicked() {
        redirectionLiveData.value = ConsoMieuxRedirection.SAVINGS
    }

    fun spendableClicked() {
        redirectionLiveData.value = when {
            userProfile.getAccount()?.isPro ?: false -> {
                ConsoMieuxRedirection.LOYALTY
            }
            userProfile.hasLoyaltyCard() -> {
                ConsoMieuxRedirection.SPENDABLE
            }
            else -> {
                ConsoMieuxRedirection.LOYALTY
            }
        }
    }

    fun productsDetailsClicked() {
        redirectionLiveData.value = ConsoMieuxRedirection.PRODUCTS
    }

    fun preferencesClicked() {
        redirectionLiveData.value = ConsoMieuxRedirection.PREFERENCES
    }

}

enum class ConsoMieuxRedirection {
    PREFERENCES,
    SAVINGS,
    SPENDABLE,
    PRODUCTS,
    LOYALTY,
}
