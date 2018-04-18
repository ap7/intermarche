package com.intermarche.moninter.ui.checkout

import android.arch.lifecycle.ViewModel
import android.content.Context
import android.databinding.ObservableBoolean
import android.databinding.ObservableDouble
import android.databinding.ObservableField
import android.databinding.ObservableInt
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import com.intermarche.moninter.R
import com.intermarche.moninter.core.fullStoreName
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.Field.DelegatedField
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.mapState
import com.intermarche.moninter.ui.utils.databinding.observe
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.Observables
import io.reactivex.subjects.BehaviorSubject
import java.util.Locale

class CashbackViewModel(private val userProfile: UserProfile,
                        private val loyaltyRepository: LoyaltyRepository) : ViewModel() {

    companion object {
        @JvmStatic
        fun getSwitchMessage(context: Context, maxCashbackAmount: Double): CharSequence = SpannableStringBuilder(context.getString(R.string.cashback_activate))
                .append('\n')
                .append(when {
                            maxCashbackAmount == .0 -> context.getString(R.string.cashback_no_balance)
                            maxCashbackAmount > .0 -> {
                                val balanceStr = context.getString(R.string.cashback_balance, PriceFormatter.format(Locale.getDefault(), maxCashbackAmount.toDouble()))
                                SpannableString(balanceStr).apply {
                                    setSpan(StyleSpan(Typeface.BOLD), 0, length - 1, Spannable.SPAN_INCLUSIVE_INCLUSIVE)
                                }
                            }
                            else -> context.getString(R.string.cashback_activate)
                        })

    }

    val isShown = ObservableBoolean(true)

    val isCashbackPossible = ObservableBoolean(false)
    val isCashbackActive = ObservableBoolean(false)
    val isDifferentStoreWarning = ObservableBoolean(false)
    val fidStoreName = ObservableField<String>()
    val maxCashbackAmount = ObservableDouble()

    val usedAmount = ObservableField<String>()
    val amountError = ObservableInt()

    val isLoading = ObservableBoolean(false)
    val error = ObservableInt()

    val validatedAmount = BehaviorSubject.createDefault<Double>(.0)

    fun isValid(): Boolean = !isShown.get() || !isCashbackActive.get() || amountError.get() == 0

    val amountField = DelegatedField { strValue ->
        val isActive = isCashbackActive.get()
        val (value, errMessage) = validateAmount(strValue, isActive)
        Either(value != null, errMessage)
    }

    /* ****************************************
     * Internal
     * ****************************************/
    private fun onAccountChanged(account: Account, status: LoyaltyState?) {
        isLoading.set(false)
        error.set(0)
        val isFidStore = account.storeId == account.loyaltyCard?.storeId
        val hasLoyaltyCard = account.loyaltyCard != null
        val balance = status?.infos?.balance?.let { it / 100.0 } ?: .0

        isShown.set(hasLoyaltyCard)
        isDifferentStoreWarning.set(hasLoyaltyCard && !isFidStore)
        isCashbackPossible.set(isFidStore && hasLoyaltyCard && balance > .0)
        maxCashbackAmount.set(balance)
        fidStoreName.set(userProfile.getLoyaltyStore()?.fullStoreName)
    }

    private fun getLoyaltyCardInfo(account: Account): Single<Pair<Account, LoyaltyState?>> {
        val loyaltyCard = account.loyaltyCard
        return if (loyaltyCard == null) {
            Single.just(account to null)
        } else {
            loyaltyRepository.getLoyaltyInfos(
                    loyaltyNumber = loyaltyCard.cardNumber,
                    firstName = account.firstName!!,
                    lastName = account.lastName!!
            ).map { account to it }
        }
    }

    private fun onLoading() {
        error.set(0)
        isLoading.set(true)
        isCashbackPossible.set(false)
    }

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
                    it > maxCashbackAmount.get() -> Either(null, R.string.cashback_error_not_enough_balance)
                    else -> Either(it, 0)
                }
            }

    /* ****************************************
     * Lifecycle
     * ****************************************/

    private val compositeDisposable = CompositeDisposable()

    init {
        compositeDisposable += userProfile.observeAccount()
                .flatMapSingle(::getLoyaltyCardInfo)
                .mapState()
                .subscribeOn(ItmSchedulers.io())
                .subscribe { state ->
                    when {
                        state.success -> state.asSuccess().data.let { (account, status) -> onAccountChanged(account, status) }
                        state.loading -> onLoading()
                        state.error -> onError(state.asError().throwable)
                    }
                }
        compositeDisposable += Observables.combineLatest(usedAmount.observe(), isCashbackActive.observe())
                .subscribeOn(ItmSchedulers.io())
                .forEach { (strValue, isActive) ->
                    val (value, errMessage) = validateAmount(strValue, isActive)
                    amountError.set(errMessage)
                    validatedAmount.onNext(value ?: .0)
                }
    }

    public override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}