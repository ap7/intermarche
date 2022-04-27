package com.intermarche.moninter.ui.account.consomieux

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BottomNavBarHelper

class AccountConsoMieuxViewModelFactory(val userProfile: UserProfile) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AccountConsoMieuxViewModel(userProfile) as T
    }
}

class AccountConsoMieuxViewModel(private val userProfile: UserProfile) : ViewModel() {

    val redirectionLiveData: MutableLiveData<ConsoMieuxRedirection> = MutableLiveData()
    val isSavingsAllowed = FeatureFlippingConfig.isConsomieuxSavedMoneyEnabled()
    val isSpendableAllowed = FeatureFlippingConfig.isConsomieuxSpendableMoneyEnabled() &&
        !BottomNavBarHelper.isRubricageCompteEnabled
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

enum class ConsoMieuxRedirection(val eventName: String = "") {
    PREFERENCES("consomieux::mes_preferences_alimentaires"),
    SAVINGS("consomieux::mes_euros_economises"),
    SPENDABLE("consomieux::mes_euros_a_depenser"),
    PRODUCTS("consomieux::mes_preferences_alimentaires"),
    LOYALTY,
}
