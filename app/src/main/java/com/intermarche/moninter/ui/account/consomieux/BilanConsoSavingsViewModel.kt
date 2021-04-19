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
import com.intermarche.moninter.domain.bilanconso.SavingsUseCase
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.utils.PriceFormatter
import timber.log.Timber
import java.util.*

class BilanConsoSavingsViewModelFactory(private val savingsUseCase: SavingsUseCase, private val userProfile: UserProfile) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return BilanConsoSavingsViewModel(savingsUseCase, userProfile) as T
    }
}

class BilanConsoSavingsViewModel(private val savingsUseCase: SavingsUseCase, private val userProfile: UserProfile) : BilanConsoBaseViewModel() {

    val totalSavingsReceived = MutableLiveData<Double>()
    val trackingScreen = MutableLiveData<String>()
    val trackingInteraction = MutableLiveData<Pair<Int, String>>()

    val totalSaved = ObservableString("")
    val loyaltySaved = ObservableString("-")
    val loyaltyAmount = ObservableDouble(0.0)
    val loyaltyExpanded = ObservableBoolean(false)

    val immediateDiscountSaved = ObservableString("")
    val immediateDiscountExpanded = ObservableBoolean(false)

    val date = ObservableString("Depuis le 1er ${Calendar.getInstance().getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault())}")

    override fun loadInfos() {
        disposable += savingsUseCase.getCurrentMonthSavings()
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
                    immediateDiscountSaved.set(PriceFormatter.format(price = savings.immediateDiscountAmount))
                    totalSavingsReceived.value = savings.totalSavedAmount
                    detailsLoaded.set(true)
                    checkTrackingsInfos()
                }, {
                    Timber.e(it)
                })
    }

    private fun checkTrackingsInfos() {
        trackingScreen.value = if (hasCard.get()) SCREEN_SAVINGS else SCREEN_SAVINGS_NO_CARD
    }

    private fun updateSavedAmount(amount: Double) {
        hasCard.set(true)
        loyaltySaved.set(PriceFormatter.format(price = amount))
        loyaltyAmount.set(amount)
    }

    fun updateTotalSavings(value: String) {
        try {
            totalSaved.set(PriceFormatter.format(price = value.toDouble()))
        } catch (exception: NumberFormatException) {
            Timber.e(exception)
        }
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
        trackingInteraction.value = Pair(R.string.interaction_savings_loyalty, userProfile.getAuthProfile()?.accountId ?: "")
    }

}

enum class SavingsRedirection {
    SHOPPING,
    FID
}

