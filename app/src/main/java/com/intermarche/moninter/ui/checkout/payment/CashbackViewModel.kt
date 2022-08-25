package com.intermarche.moninter.ui.checkout.payment

import android.content.Context
import android.graphics.Typeface
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableDouble
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.setSpan
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class CashbackViewModel(
    private val reductionsUseCase: UseItmReductionsUseCase
) :
    AutobindedViewModel {
    val scope = CoroutineScope(Dispatchers.Main)

    companion object {
        private const val TWO_DECIMALS_FORMAT = "%.2f"

        @JvmStatic
        fun getSwitchMessage(context: Context, maxCashbackAmount: Double): CharSequence =
            SpannableStringBuilder(context.getString(R.string.cashback_activate))
                .append('\n')
                .append(
                    when {
                        maxCashbackAmount == .0 -> context.getString(R.string.cashback_no_balance)
                        maxCashbackAmount > .0 -> {
                            val strRes =
                                if (maxCashbackAmount >= 2.0) R.string.cashback_balance else R.string.cashback_balance_under_2
                            val balanceStr = context.getString(
                                strRes,
                                PriceFormatter.format(
                                    price = maxCashbackAmount,
                                    round = true
                                )
                            )
                            SpannableString(balanceStr).apply {
                                setSpan(StyleSpan(Typeface.BOLD))
                            }
                        }
                        else -> context.getString(R.string.cashback_activate)
                    }
                )
    }

    override val layout: Int = R.layout.payment_cashback_view
    override val variable: Int = BR.model

    val isShown = reductionsUseCase.hasLoyaltyCard()

    /**
     * True if the cashback is possible at all (business rules based on store, fid status, etc...)
     */
    val isCashbackPossible = ObservableBoolean(false)

    /**
     * True if the cashback is currently on (user toggled the switch)
     */
    val isCashbackActive = ObservableBoolean(false)

    /**
     * True when the current store is not the local store (then UI should display a warning)
     */
    val isDifferentStoreWarning = !reductionsUseCase.isLoyaltyUsableOnCurrentStore()

    /**
     * Name of the current fidelity store
     */
    val fidStoreName = reductionsUseCase.getLoyaltyStoreName()

    /**
     * Current loyalty balance
     */
    val cashbackBalance = ObservableDouble()

    /**
     * User-filled (or first pre-filled) value
     */
    val usedAmount = ObservableField<String>()

    /**
     * Surface error on the used amount field
     */
    val amountError = ObservableInt()

    val isLoading = ObservableBoolean(false)

    /**
     * Global error (network, business rule, etc...)
     */
    val error = ObservableInt()

    private val changeUsedAmount = MutableSharedFlow<String>()
    private val debounceDelay = 300L

    fun onActiveChanged(isChecked: Boolean) = scope.launch {
        if (isChecked) {
            updateAmount(usedAmount.get())
        } else {
            changeUsedAmount.emit("0")
            reductionsUseCase.setLoyaltyCashback(0.0)
        }
    }

    fun onUsedAmountChanged(amount: CharSequence?) = scope.launch {
        if (amount != null && isCashbackActive.get()) {
            changeUsedAmount.emit(amount.toString())
        }
    }

    fun isValid(): Boolean = !isShown || !isCashbackActive.get() || amountError.get() == 0

    /* ****************************************
     * Internal
     * ****************************************/

    private fun onError(throwable: Throwable) {
        error.set(throwable.toCommonErrorStringRes())
        isLoading.set(false)
        isCashbackPossible.set(false)
    }

    private fun validateAmount(amountStr: String?, isActive: Boolean): Either<Double?, Int> =
        amountStr?.toDoubleOrNull().let {
            when {
                !isActive -> Either(0.0, 0)
                it == null -> Either(null, R.string.cashback_error_not_a_valid_amount)
                it > cashbackBalance.get() -> Either(
                    null,
                    R.string.cashback_error_not_enough_balance
                )
                else -> Either(it, 0)
            }
        }

    private fun updateAmount(amount: String?) {
        val (value, errMessage) = validateAmount(amount?.replace(",", "."), true)
        amountError.set(errMessage)
        try {
            reductionsUseCase.setLoyaltyCashback(value)
        } catch (e: UseItmReductionsUseCase.PaymentTotalMustBePositiveException) {
            amountError.set(R.string.cashback_maximum_value)
            reductionsUseCase.setLoyaltyCashback(0.0)
        }
    }

    /* ****************************************
     * Lifecycle
     * ****************************************/

    private val compositeDisposable = CompositeDisposable()

    init {
        scope.launch {
            changeUsedAmount.debounce(debounceDelay)
                .collect { updateAmount(it) }
        }
        reset()
    }

    fun reset() {
        compositeDisposable.clear()
        usedAmount.set("")
        error.set(0)
        if (isShown) {
            isLoading.set(true)
            compositeDisposable += reductionsUseCase.getAvailableBalance()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ (balance, maxCashbackAmount) ->
                    isLoading.set(false)
                    error.set(0)
                    if (reductionsUseCase.isLoyaltyUsableOnCurrentStore() && balance > .0) {
                        isCashbackPossible.set(true)
                        cashbackBalance.set(balance)
                        usedAmount.set(
                            String.format(
                                countryLocale,
                                TWO_DECIMALS_FORMAT,
                                maxCashbackAmount
                            )
                        )
                    }
                    onActiveChanged(isCashbackActive.get())
                }, ::onError)
        }
    }

    override fun onCleared() {
        super.onCleared()
        scope.cancel()
        compositeDisposable.clear()
    }
}
