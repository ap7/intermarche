package com.intermarche.moninter.ui.account.consomieux

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableFloat
import androidx.databinding.ObservableInt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_SPENDABLE
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_SPENDABLE_NO_CARD
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_SPENDABLE_NO_MONEY
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.bilanconso.SavingsUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.rxkotlin.plusAssign
import java.util.Calendar
import timber.log.Timber

class BilanConsoSpendableViewModelFactory(
    private val savingsUseCase: SavingsUseCase,
    private val storesManager: UserStoresManager,
    private val userProfile: UserProfile
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return BilanConsoSpendableViewModel(savingsUseCase, storesManager, userProfile) as T
    }
}

class BilanConsoSpendableViewModel(
    savingsUseCase: SavingsUseCase,
    storesManager: UserStoresManager,
    private val userProfile: UserProfile
) : BilanConsoBaseViewModel(savingsUseCase, storesManager = storesManager) {

    val totalSpendable = ObservableString("")
    val loyaltySpendable = ObservableString(PriceFormatter.format(price = 0.0))

    val unlimitedGauge = ObservableFloat(0f)
    val limitedGauge = ObservableFloat(0f)

    val cardAmountCalcul = ObservableString("")

    val ctaWording = ObservableInt(R.string.conso_mieux_spendable_cta_no_money)

    val resetVisibleObservable = ObservableBoolean(false)
    val resetAmountObservable = ObservableString("")
    val resetDateObservable = ObservableString("")

    val someLimitedAmountCircle = ObservableBoolean(false)
    val onlyLimitedAmountCircle = ObservableBoolean(false)

    override fun loadInfos() {
        getSavingsRequestForDate(dateSelected.value)?.let { request ->
            disposable += request
                .doOnSubscribe {
                    detailsLoaded.set(false)
                    someLimitedAmountCircle.set(false)
                    onlyLimitedAmountCircle.set(false)
                    emptyState.set(null)
                }.doFinally {
                    detailsLoaded.set(true)
                }
                .subscribe({ spendable ->
                    savingsTotal = spendable
                    updateObservable()
                    handleCircleStatus()
                    trackInfos()
                }, {
                    Timber.e(it)
                    emptyState.set(
                        EmptyStateViewModel(
                            titleRes = it.toCommonErrorStringRes(),
                            imageRes = R.drawable.img_warning_connect,
                            actions = listOf(
                                ActionViewModel(
                                    actionRes = R.string.retry,
                                    onClick = { loadInfos() },
                                    isPrimary = true,
                                    overrideLayout = R.layout.bilan_conso_empty_state_primary_action
                                )
                            )
                        )
                    )
                })
            getEcommerceStatus()
        }
    }

    private fun updateObservable() {
        savingsTotal?.let { spendable ->
            loyaltySpendable.set(PriceFormatter.format(price = spendable.loyaltyCardTotalAmount))

            val resetAmount = spendable.loyaltyCardLimitedAmount
            val resetDate = spendable.loyaltyCardLimitedAmountEndDate

            if (resetAmount != null && resetDate != null) {
                if (resetAmount > 0) {
                    resetVisibleObservable.set(true)
                }
                if (resetAmount == spendable.loyaltyCardTotalAmount) {
                    resetAmountObservable.set("")
                } else {
                    resetAmountObservable.set("dont ${PriceFormatter.format(price = resetAmount)}")
                }
                resetDateObservable.set(getReadableDateFromTimestamp(resetDate))
                limitedGauge.set(resetAmount.toFloat())
            }
            val unlimitedAmount =
                (
                    spendable.loyaltyCardTotalAmount - (
                        spendable.loyaltyCardLimitedAmount
                            ?: 0.0
                        )
                    ).toFloat()
            unlimitedGauge.set(if (unlimitedAmount == 0f) 0.1f else unlimitedAmount)

            cardAmountCalcul.set(getReadableDateFromTimestamp(spendable.loyaltyCardAmountCalculDate))

            totalSpendable.set(PriceFormatter.format(price = spendable.loyaltyCardTotalAmount))
            if (spendable.loyaltyCardTotalAmount > 0) ctaWording.set(R.string.conso_mieux_spendable_cta_money)
        }
    }

    private fun handleCircleStatus() {
        when {
            (unlimitedGauge.get() > 0.1f && limitedGauge.get() > 0f) -> {
                someLimitedAmountCircle.set(true)
            }
            (unlimitedGauge.get() == 0.1f && limitedGauge.get() > 0f) -> {
                onlyLimitedAmountCircle.set(true)
            }
        }
    }

    private fun trackInfos() {
        trackingScreen.value = when {
            userProfile.hasLoyaltyCard() -> {
                SCREEN_SPENDABLE_NO_CARD
            }
            savingsTotal?.loyaltyCardTotalAmount ?: 0 == 0 -> {
                SCREEN_SPENDABLE_NO_MONEY
            }
            else -> {
                SCREEN_SPENDABLE
            }
        }
    }

    fun clickShopping() {
        livedataRedirection.value = SavingsRedirection.SHOPPING
        savingsTotal?.loyaltyCardTotalAmount?.let {
            if (it > 0) {
                trackingInteraction.value =
                    Pair(R.string.interaction_remaining_empty_shop, it.toString())
            } else {
                trackingInteraction.value = Pair(R.string.interaction_remaining_empty_shop, "")
            }
        }
    }

    fun clickCard() {
        livedataRedirection.value = SavingsRedirection.FID
    }

    @Suppress("ImplicitDefaultLocale")
    private fun getReadableDateFromTimestamp(timestamp: Long): String {
        val cal = Calendar.getInstance(countryLocale)
        cal.timeInMillis = timestamp * 1000
        val month = String.format("%02d", cal.get(Calendar.MONTH) + 1)
        return "${cal.get(Calendar.DAY_OF_MONTH)}/$month/${cal.get(Calendar.YEAR)}"
    }
}
