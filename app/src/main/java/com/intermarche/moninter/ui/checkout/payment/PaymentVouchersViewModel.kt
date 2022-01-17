package com.intermarche.moninter.ui.checkout.payment

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class PaymentVouchersViewModel(
    private val availableAmount: Double,
    private val androidResources: AndroidResources,
    private val reductionsUseCase: UseItmReductionsUseCase
) : AutobindedViewModel {

    /* ****************************************
     * Exposed values
     * ****************************************/
    override val layout: Int = R.layout.payment_coupon
    override val variable: Int = BR.model

    var maxValue: Double = .0

    val isShown: Boolean = availableAmount > 0.0

    val text = ObservableField<Spannable>()

    val isMinimumWarningShown = ObservableBoolean(false)
    val isSwitchEnabled = ObservableBoolean(false)

    val isChecked = ObservableBoolean(reductionsUseCase.isVouchersUsed)

    fun onChecked(isChecked: Boolean) {
        try {
            reductionsUseCase.setUseVouchers(availableAmount, isChecked)
            isMinimumWarningShown.set(false)
            this.isChecked.set(isChecked)
        } catch (e: UseItmReductionsUseCase.PaymentTotalMustBePositiveException) {
            showMaxAmountReached()
        }
    }

    /* ****************************************
     * Internal
     * ****************************************/

    private fun refreshUI() {
        val shownAmount = this.availableAmount
        when {
            // No voucher available, nothing to show.
            shownAmount <= 0.0 -> hideView()
            // Allow user to toggle the switch, when switch is already on,
            // or global cart amount is big enough to use the voucher.
            reductionsUseCase.isVouchersUsed || shownAmount <= maxValue -> showUsableCoupon()
            // Global amount to low to use voucher, display message to user.
            else -> showMaxAmountReached()
        }
    }

    private fun hideView() {
        isMinimumWarningShown.set(false)
        onChecked(false)
    }

    private fun showUsableCoupon() {
        showText(availableAmount)
        isSwitchEnabled.set(true)
    }

    private fun showMaxAmountReached() {
        showText(availableAmount)
        isSwitchEnabled.set(false)
        isMinimumWarningShown.set(true)
        isChecked.set(false)
    }

    private fun showText(shownAmount: Double) {
        val price = PriceFormatter.format(
            round = true,
            price = shownAmount
        )
        val priceSpan =
            SpannableString(androidResources.getString(R.string.coupon_use_amount, price)).apply {
                setSpan(
                    StyleSpan(Typeface.BOLD),
                    0,
                    this.length,
                    Spannable.SPAN_INCLUSIVE_INCLUSIVE
                )
            }

        SpannableStringBuilder()
            .append(androidResources.getString(R.string.coupon_use_title))
            .append("\n")
            .append(priceSpan)
            .let { span ->
                text.set(span)
            }
    }

    /* ****************************************
     * Lifecycle
     * ****************************************/
    private val compositeDisposable = CompositeDisposable()

    init {
        compositeDisposable += reductionsUseCase.usableReductionAmount.subscribe({
            maxValue = it
            refreshUI()
        }, { Timber.e(it) })
    }

    override fun onCleared() {
        compositeDisposable.clear()
    }
}
