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
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class BilanConsoSavingsViewModelFactory(
    private val savingsUseCase: SavingsUseCase,
    private val userProfile: UserProfile,
    private val storesManager: UserStoresManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return BilanConsoSavingsViewModel(savingsUseCase, userProfile, storesManager) as T
    }
}

class BilanConsoSavingsViewModel(
    private val savingsUseCase: SavingsUseCase,
    private val userProfile: UserProfile,
    storesManager: UserStoresManager
) : BilanConsoBaseViewModel(savingsUseCase, storesManager = storesManager) {

    init {
        dateSelected.value = BilanConsoDateSelected.CURRENT_YEAR
    }

    val totalSaved = ObservableString("")
    val loyaltySaved = ObservableString("-")
    val loyaltyAmount = ObservableDouble(0.0)
    val loyaltyExpanded = ObservableBoolean(false)
    val isPro = ObservableBoolean(false)

    val immediateDiscountSaved = ObservableString("")
    val immediateDiscountExpanded = ObservableBoolean(false)

    val shouldAlertUserAboutSavings = MutableLiveData<Boolean>(false)

    override fun loadInfos() {
        if (lastDateRequested != dateSelected.value) {
            getSavingsRequestForDate(dateSelected.value)?.let { request ->
                disposable += request
                    .doOnSubscribe {
                        loyaltyExpanded.set(false)
                        immediateDiscountExpanded.set(false)
                        detailsLoaded.set(false)
                        emptyState.set(null)
                    }.doFinally {
                        detailsLoaded.set(true)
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
                        checkTrackingsInfos()
                        getEcommerceStatus()
                    }, {
                        Timber.e(it)
                        emptyState.set(
                            EmptyStateViewModel(
                                titleRes = it.toCommonErrorStringRes(),
                                imageRes = R.drawable.img_warning_connect,
                                actions = listOf(
                                    ActionViewModel(
                                        actionRes = R.string.retry,
                                        onClick = {
                                            lastDateRequested = null
                                            loadInfos()
                                        },
                                        isPrimary = true,
                                        overrideLayout = R.layout.bilan_conso_empty_state_primary_action
                                    )
                                )
                            )
                        )
                    })
            }

            if (FeatureFlippingConfig.isPopupPdvSansTicketsEnabled()) {
                disposable += savingsUseCase.isUserInPdvWithoutUpdatedSavings().subscribe({
                    shouldAlertUserAboutSavings.value = it
                }, {
                    Timber.e(it)
                })
            }
        }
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
        trackingInteraction.value =
            Pair(R.string.interaction_savings_shop, savingsTotal?.totalSavedAmount.toString())
    }

    fun clickFid() {
        livedataRedirection.value = SavingsRedirection.FID
        trackingInteraction.value = Pair(
            R.string.interaction_savings_loyalty,
            userProfile.getAuthProfile()?.accountId
                ?: ""
        )
    }
}

enum class SavingsRedirection {
    SHOPPING,
    FID,
    QUESTIONNAIRE
}
