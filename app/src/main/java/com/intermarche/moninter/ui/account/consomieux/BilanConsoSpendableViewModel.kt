package com.intermarche.moninter.ui.account.consomieux

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableFloat
import androidx.databinding.ObservableInt
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.bilanconso.SavingsUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.observeSearchType
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import java.util.*

class BilanConsoSpendableViewModelFactory(val savingsUseCase: SavingsUseCase,
                                          val storesManager: UserStoresManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return BilanConsoSpendableViewModel(savingsUseCase, storesManager) as T
    }
}

class BilanConsoSpendableViewModel(private val savingsUseCase: SavingsUseCase,
                                   private val storesManager: UserStoresManager) : ViewModel() {

    var disposable = CompositeDisposable()

    val livedataRedirection = MutableLiveData<SavingsRedirection>()

    val totalSpendableReceived = MutableLiveData<Double>()

    val totalSpendable = ObservableString("")
    val loyaltySpendable = ObservableString(PriceFormatter.format(price = 0.0))

    val unlimitedGauge = ObservableFloat(0f)
    val limitedGauge = ObservableFloat(0f)

    val cardAmountReset = ObservableString("")
    val cardAmountCalcul = ObservableString("")

    val ctaWording = ObservableInt(R.string.conso_mieux_spendable_cta_no_money)
    val ctaVisible = ObservableBoolean(false)

    val resetVisibleObservable = ObservableBoolean(false)
    val resetAmountObservable = ObservableString("")
    val resetDateObservable = ObservableString("")

    val someLimitedAmountCircle = ObservableBoolean(false)
    val onlyLimitedAmountCircle = ObservableBoolean(false)

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }

    fun getSpendable() {
        disposable += savingsUseCase.getSpendableMoneyAvailable()
                .subscribe({ spendable ->
                    loyaltySpendable.set(PriceFormatter.format(price = spendable.loyaltyCardTotalAmount))

                    val resetAmount = spendable.loyaltyCardLimitedAmount
                    val resetDate = spendable.loyaltyCardLimitedAmountEndDate

                    if (resetAmount != null && resetDate != null) {
                        resetVisibleObservable.set(true)
                        resetAmountObservable.set(PriceFormatter.format(price = resetAmount))
                        resetDateObservable.set(getReadableDateFromTimestamp(resetDate))
                        limitedGauge.set(resetAmount.toFloat())
                    }
                    unlimitedGauge.set((spendable.loyaltyCardTotalAmount - (spendable.loyaltyCardLimitedAmount ?: 0.0)).toFloat())

                    cardAmountCalcul.set(getReadableDateFromTimestamp(spendable.loyaltyCardAmountCalculDate))

                    totalSpendableReceived.value = spendable.loyaltyCardTotalAmount
                    if (spendable.loyaltyCardTotalAmount > 0) ctaWording.set(R.string.conso_mieux_spendable_cta_money)
                    handleCircleStatus()
                }, {
                    Timber.e(it)
                })
        isEcommerce()
    }

    private fun handleCircleStatus() {
        someLimitedAmountCircle.set(false)
        onlyLimitedAmountCircle.set(false)

        when {
            (unlimitedGauge.get() > 0f && limitedGauge.get() > 0f) -> {
                someLimitedAmountCircle.set(true)
            }
            (unlimitedGauge.get() == 0f && limitedGauge.get() > 0f) -> {
                onlyLimitedAmountCircle.set(true)
            }
        }
    }

    private fun isEcommerce() {
        disposable += observeSearchType(storesManager)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    ctaVisible.set(it == SearchType.TEXT_AND_SCAN)
                }, { error -> Timber.w(error) })
    }

    fun updateTotalSavings(value: String) {
        try {
            totalSpendable.set(PriceFormatter.format(price = value.toDouble()))
        } catch (exception: NumberFormatException) {
            Timber.e(exception)
        }
    }

    fun clickShopping() {
        livedataRedirection.value = SavingsRedirection.SHOPPING
    }

    fun clickCard() {
        livedataRedirection.value = SavingsRedirection.FID
    }

    fun getReadableDateFromTimestamp(timestamp: Long): String {
        val cal = Calendar.getInstance(Locale.getDefault())
        cal.timeInMillis = timestamp * 1000
        val readableDate = "${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH)}/${cal.get(Calendar.YEAR)}"
        return readableDate
    }
}
