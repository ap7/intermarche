package com.intermarche.moninter.ui.checkout.payment

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R.string
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.coupon.ComputeAvailableCouponsAmountInteractor
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.utils.databinding.observe
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import java.util.Locale

class PaymentCouponViewModel(private val interactor: ComputeAvailableCouponsAmountInteractor,
                             private val androidResources: AndroidResources,
                             private val accessMode: AccessMode,
                             private val locale: Locale = Locale.getDefault(),
                             val finalTotalCartAmount: BehaviorSubject<Double>) : ViewModel() {
    /* ****************************************
     * Exposed values
     * ****************************************/

    var maxValue: Double = .0

    var allCoupons: List<StoreCoupons> = emptyList()
        set(value) {
            field = value
            availableAmount = interactor.getAvailableAmount(accessMode, value)
            refreshUI()
        }

    @Volatile private var availableAmount: Double = 0.0

    val isShown = ObservableBoolean(false)
    val text = ObservableField<Spannable>()
    val isChecked = ObservableBoolean(false)
    val isMinimumWarningShown = ObservableBoolean(false)
    val isSwitchEnabled = ObservableBoolean(false)

    val validatedAmount = BehaviorSubject.createDefault<Double>(.0)

    /* ****************************************
     * Internal
     * ****************************************/

    private fun refreshUI() {
        val shownAmount = this.availableAmount
        when {
            shownAmount <= 0.0 -> hideView()
            shownAmount < maxValue - 1.0 -> showUsableCoupon(shownAmount)
            else -> showMaxAmountReached(shownAmount)
        }
    }

    private fun hideView() {
        isShown.set(false)
        isMinimumWarningShown.set(false)
        isChecked.set(false)
        validatedAmount.onNext(0.0)
    }

    private fun showUsableCoupon(shownAmount: Double) {
        showText(shownAmount)
        isSwitchEnabled.set(true)
        if (isChecked.get()) {
            validatedAmount.onNext(shownAmount)
        } else {
            validatedAmount.onNext(0.0)
        }
    }

    private fun showMaxAmountReached(shownAmount: Double) {
        showText(shownAmount)
        isChecked.set(false)
        isSwitchEnabled.set(false)
        isMinimumWarningShown.set(true)
        validatedAmount.onNext(0.0)
    }

    private fun showText(shownAmount: Double) {
        val price = PriceFormatter.format(locale = locale,
                                          currency = currency,
                                          round = true,
                                          price = shownAmount)
        val priceSpan = SpannableString(androidResources.getString(string.coupon_use_amount, price)).apply {
            setSpan(StyleSpan(Typeface.BOLD), 0, this.length, Spannable.SPAN_INCLUSIVE_INCLUSIVE)
        }

        SpannableStringBuilder()
                .append(androidResources.getString(string.coupon_use_title))
                .append("\n")
                .append(priceSpan)
                .let { span ->
                    text.set(span)
                }

        isShown.set(true)
    }


    /* ****************************************
     * Lifecycle
     * ****************************************/
    private val compositeDisposable = CompositeDisposable()

    init {
        compositeDisposable += finalTotalCartAmount.subscribe({}, {})
        compositeDisposable += isChecked.observe()
                .distinctUntilChanged()
                .subscribe({ checked ->
                               if (checked && finalTotalCartAmount.value - this.availableAmount < 1) {
                                   showText(this.availableAmount)
                                   isChecked.set(false)
                                   isSwitchEnabled.set(true)
                                   isMinimumWarningShown.set(true)
                                   validatedAmount.onNext(0.0)
                                   return@subscribe
                               }
                               isMinimumWarningShown.set(false)
                               validatedAmount.onNext(if (checked) availableAmount else 0.0)
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.isChecked.observe()")
                           })
    }


    public override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

}
