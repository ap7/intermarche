package com.intermarche.moninter.ui.account.consomieux

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableDouble
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_SAVINGS
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_SAVINGS_NO_CARD
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.bilanconso.ReportsUseCase
import com.intermarche.moninter.domain.bilanconso.SavingsUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.observeSearchType
import com.intermarche.moninter.utils.PriceFormatter
import timber.log.Timber

class BilanConsoSavingsViewModelFactory(private val savingsUseCase: SavingsUseCase,
                                        private val userProfile: UserProfile,
                                        private val storesManager: UserStoresManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return BilanConsoSavingsViewModel(savingsUseCase, userProfile, storesManager) as T
    }
}

class BilanConsoSavingsViewModel(savingsUseCase: SavingsUseCase, private val userProfile: UserProfile, private val storesManager: UserStoresManager) : BilanConsoBaseViewModel(savingsUseCase) {

    val trackingScreen = MutableLiveData<String>()
    val trackingInteraction = MutableLiveData<Pair<Int, String>>()

    val totalSaved = ObservableString("")
    val loyaltySaved = ObservableString("-")
    val loyaltyAmount = ObservableDouble(0.0)
    val loyaltyExpanded = ObservableBoolean(false)
    val isPro = ObservableBoolean(false)
    val isEcommerce = ObservableBoolean(false)

    val immediateDiscountSaved = ObservableString("")
    val immediateDiscountExpanded = ObservableBoolean(false)

    override fun loadInfos() {
        getSavingsRequestForDate(dateSelected)?.let { request ->
            disposable += request
                    .doOnSubscribe {
                        loyaltyExpanded.set(false)
                        immediateDiscountExpanded.set(false)
                        detailsLoaded.set(false)
                    }
                    .subscribe({ savings ->
                        savingsTotal = savings
                        savings.loyaltyCardSpentAmount?.let {
                            updateSavedAmount(it)
                        }
                        if (userProfile.getAccount()?.isLoyaltyPending == true) {
                            updateSavedAmount(0.0)
                        }
                        if (userProfile.getAccount()?.isPro == true) {
                            isPro.set(true)
                        }
                        immediateDiscountSaved.set(PriceFormatter.format(price = savings.immediateDiscountAmount))
                        totalSaved.set(PriceFormatter.format(price = savings.totalSavedAmount))
                        detailsLoaded.set(true)
                        checkTrackingsInfos()
                        isEcommerce()
                    }, {
                        Timber.e(it)
                    })
        }
    }

    private fun isEcommerce() {
        disposable += observeSearchType(storesManager)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    isEcommerce.set(it == SearchType.TEXT_AND_SCAN)
                }, { error -> Timber.w(error) })
    }

    private fun checkTrackingsInfos() {
        trackingScreen.value = if (hasCard.get()) SCREEN_SAVINGS else SCREEN_SAVINGS_NO_CARD
    }

    private fun updateSavedAmount(amount: Double) {
        hasCard.set(true)
        loyaltySaved.set(PriceFormatter.format(price = amount))
        loyaltyAmount.set(amount)
    }

    fun clickCardTile() {
        loyaltyExpanded.set(!loyaltyExpanded.get())
    }

    fun clickImmediateTile() {
        immediateDiscountExpanded.set(!immediateDiscountExpanded.get())
    }

    fun clickShopping() {
        livedataRedirection.value = SavingsRedirection.SHOPPING
        trackingInteraction.value = Pair(R.string.interaction_savings_shop, savingsTotal?.totalSavedAmount.toString())
    }

    fun clickFid() {
        livedataRedirection.value = SavingsRedirection.FID
        trackingInteraction.value = Pair(R.string.interaction_savings_loyalty, userProfile.getAuthProfile()?.accountId
                ?: "")
    }

}

enum class SavingsRedirection {
    SHOPPING,
    FID,
    QUESTIONNAIRE
}

