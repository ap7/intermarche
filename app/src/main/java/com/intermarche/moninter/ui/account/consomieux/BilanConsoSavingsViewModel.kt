package com.intermarche.moninter.ui.account.consomieux

import android.animation.TimeInterpolator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import androidx.core.view.animation.PathInterpolatorCompat
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableDouble
import androidx.databinding.ObservableInt
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.bilanconso.BilanConsoSavings
import com.intermarche.moninter.domain.bilanconso.BilanConsoSavingsRepository
import com.intermarche.moninter.domain.bilanconso.SavingsUseCase
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import java.util.*

class BilanConsoSavingsViewModelFactory(val savingsUseCase: SavingsUseCase) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return BilanConsoSavingsViewModel(savingsUseCase) as T
    }
}

class BilanConsoSavingsViewModel(private val savingsUseCase: SavingsUseCase) : ViewModel() {


    var disposable = CompositeDisposable()

    val livedataRedirection = MutableLiveData<SavingsRedirection>()
    val totalSavingsReceived = MutableLiveData<Double>()

    val totalSaved = ObservableString("")

    val loyaltySaved = ObservableString("-")
    val loyaltyAmount = ObservableDouble(0.0)
    val loyaltyExpanded = ObservableBoolean(false)

    val immediateDiscountSaved = ObservableString("")
    val immediateDiscountExpanded = ObservableBoolean(false)

    val date = ObservableString("Depuis le 1er ${Calendar.getInstance().getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault())}")

    var savingsTotal: BilanConsoSavings? = null

    var hasCard = ObservableBoolean(false)

    fun getSavings() {
        disposable += savingsUseCase.getCurrentMonthSavings()
                .subscribe({ savings ->
                    savingsTotal = savings
                    savings.loyaltyCardSpentAmount?.let {
                        hasCard.set(true)
                        loyaltySaved.set(PriceFormatter.format(price = it))
                        loyaltyAmount.set(it)
                    }
                    immediateDiscountSaved.set(PriceFormatter.format(price = savings.immediateDiscountAmount))
                    totalSavingsReceived.value = savings.totalSavedAmount
                }, {
                    Timber.e(it)
                })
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
    }

    fun clickFid() {
        livedataRedirection.value = SavingsRedirection.FID
    }

}

enum class SavingsRedirection {
    SHOPPING,
    FID
}

