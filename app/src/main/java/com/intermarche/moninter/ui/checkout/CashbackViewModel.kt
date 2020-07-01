package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.graphics.Typeface
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import androidx.annotation.VisibleForTesting
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableDouble
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping.isNomadismEnabled
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.product.round
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.mapState
import com.intermarche.moninter.ui.shared.views.form.Field.DelegatedField
import com.intermarche.moninter.ui.utils.databinding.observe
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.setSpan
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.Observables
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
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
                                val strRes = if (maxCashbackAmount >= 2.0) R.string.cashback_balance else R.string.cashback_balance_under_2
                                val balanceStr = context.getString(strRes,
                                                                   PriceFormatter.format(
                                                                           locale = Locale.getDefault(),
                                                                           currency = currency,
                                                                           price = maxCashbackAmount,
                                                                           round = true
                                                                   ))
                                SpannableString(balanceStr).apply {
                                    setSpan(StyleSpan(Typeface.BOLD))
                                }
                            }
                            else -> context.getString(R.string.cashback_activate)
                        })

    }

    val isShown = ObservableBoolean(true)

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
    val isDifferentStoreWarning = ObservableBoolean(false)

    /**
     * Name of the current fidelity store
     */
    val fidStoreName = ObservableField<String>()

    /**
     * Current loyalty balance
     */
    val maxCashbackAmount = ObservableDouble()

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

    /**
     * Current validated amount (as Double subject). Used by the wrapping viewModel.
     */
    val validatedAmount = BehaviorSubject.createDefault<Double>(.0)

    /**
     * Change this value to impose a maximum to the pre-filled value, when user activates the switch
     */
    var maxPrefilledValue: Double = Double.MAX_VALUE
        @VisibleForTesting get
        set(value) {
            field = value
            preFillDefaultAmount()
        }

    /**
     * Local loyalty balance
     */
    private var balance: Double = 0.0
        set(value) {
            field = value
            preFillDefaultAmount()
        }

    /**
     * Pre-fill default amount, only possible when amount is not folded.
     */
    private fun preFillDefaultAmount() {
        if (!isCashbackActive.get()) {
            usedAmount.set(Math.min(balance, maxPrefilledValue).round().toString())
        }
    }

    fun isValid(): Boolean = !isShown.get() || !isCashbackActive.get() || amountError.get() == 0

    val amountField = DelegatedField<String> { strValue ->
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
        balance = status?.infos?.balance?.let { it / 100.0 } ?: .0

        isShown.set(hasLoyaltyCard)
        isDifferentStoreWarning.set(hasLoyaltyCard && !isFidStore && !isNomadismEnabled())
        isCashbackPossible.set((isFidStore || isNomadismEnabled()) && hasLoyaltyCard && balance > .0)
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
                    lastName = account.lastName!!,
                    birthDate = account.birthDate,
                    forceLoad = true,
                    withCacheFallBack = false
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
                    it > maxPrefilledValue -> Either(null, R.string.cashback_maximum_value)
                    else -> Either(it, 0)
                }
            }

    private fun displayLoyaltyInfo(loyaltyCardInfo: Observable<Pair<Account, LoyaltyState?>>) {
        compositeDisposable += loyaltyCardInfo
                .mapState()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({ state ->
                               when {
                                   state.success -> state.asSuccess().data.let { (account, status) -> onAccountChanged(account, status) }
                                   state.loading -> onLoading()
                                   state.error -> onError(state.asError().throwable)
                               }
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeAccount()")
                           })
    }

    /* ****************************************
     * Lifecycle
     * ****************************************/

    private val compositeDisposable = CompositeDisposable()


    init {
        displayLoyaltyInfo(userProfile.observeAccount()
                                   .filter { it.isPresent }
                                   .map { it.get() }
                                   .flatMapSingle(::getLoyaltyCardInfo))
        compositeDisposable += Observables.combineLatest(usedAmount.observe(), isCashbackActive.observe())
                .subscribeOn(ItmSchedulers.io())
                .distinctUntilChanged()
                .forEach { (strValue, isActive) ->
                    val (value, errMessage) = validateAmount(strValue, isActive)
                    amountError.set(errMessage)
                    validatedAmount.onNext(value ?: .0)
                }
    }

    fun reset() {
        usedAmount.set("")
        error.set(0)
        isLoading.set(true)
        userProfile.getAccount()?.let {
            displayLoyaltyInfo(getLoyaltyCardInfo(it).toObservable())
        }
    }

    public override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}