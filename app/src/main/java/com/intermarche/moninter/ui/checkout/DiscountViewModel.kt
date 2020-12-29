package com.intermarche.moninter.ui.checkout

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import com.intermarche.moninter.domain.discount.InvalidBenefitCodeException
import com.intermarche.moninter.domain.discount.PaymentBenefit
import com.intermarche.moninter.domain.discount.Type
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.some
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.toMaybe
import io.reactivex.subjects.BehaviorSubject

class DiscountViewModel(private val userProfile: UserProfile,
                        private val discountCodeRepository: DiscountCodeRepository,
                        private val resources: AndroidResources,
                        private val deliveryType: String?,
                        private val cartAmount: Double,
                        currentBenefitCode: PaymentBenefit?,
                        val finalTotalCartAmount: BehaviorSubject<Double>) : ViewModel() {

    /**
     * User-filled value
     */
    val benefitCodeValue = ObservableField<String>()

    /**
     * WS validated discount message
     */
    val validBenefitMessage = ObservableField<String>()

    /**
     * False when a valid benefit code has been typed
     */
    val isTypingEnabled = ObservableBoolean(true)

    /**
     * False when benefit code value is blank(user has not typed yet or cleared the text)
     */
    val isAddDiscountButtonActive = ObservableBoolean(false)

    /**
     * False when a valid benefit code has been successfully added, and the Delete Button is visible
     */
    val isAddDiscountButtonVisible = ObservableBoolean(true)

    /**
     * True when a valid benefit code has been successfully added
     */
    val isDeleteDiscountButtonVisible = ObservableBoolean(false)

    /**
     * True when a valid benefit code has been successfully added -> Display its message
     */
    val isValidDiscountMessageVisible = ObservableBoolean(false)

    /**
     * Invalid benefit code error
     */
    val benefitCodeError = ObservableField<String>()

    /**
     * Global error (network, business rule, etc...)
     */
    val error = ObservableInt()

    val isLoading = ObservableBoolean(false)

    /**
     * Current validated payment benefit amount (as Double subject). Used by the wrapping viewModel.
     */
    val validatedAmount: BehaviorSubject<Double> = BehaviorSubject.createDefault<Double>(.0)

    /**
     * Current validated payment benefit. Used by the wrapping viewModel.
     */
    val benefitCode: BehaviorSubject<Optional<PaymentBenefit>> = BehaviorSubject.create<Optional<PaymentBenefit>>()

/* ****************************************
 * Internal
 * ****************************************/

    private fun onLoading() {
        isLoading.set(true)
        isTypingEnabled.set(false)
        benefitCodeError.set(null)
        error.set(0)
    }

    private fun onError(throwable: Throwable) {
        isLoading.set(false)
        isTypingEnabled.set(true)

        when (throwable) {
            is InvalidBenefitCodeException -> benefitCodeError.set(throwable.message)
            else -> error.set(throwable.toCommonErrorStringRes())
        }
    }

    fun onDiscountCodeChanged(count: Int) {
        isAddDiscountButtonActive.set(count > 0)
    }

    fun validateDiscountCode() {
        onLoading()
        compositeDisposable += userProfile.getAuthProfile().toMaybe()
                .subscribeOn(ItmSchedulers.io())
                .flatMapSingle {
                    discountCodeRepository.validateDiscountCode(accountId = it.accountId,
                                                                discountCode = benefitCodeValue.get()!!,
                                                                deliveryType = deliveryType)
                }
                .subscribe(::onBenefitCodeValidated, ::onError)
    }

    private fun onBenefitCodeValidated(benefitCode: BenefitCode) {
        isLoading.set(false)
        if (finalTotalCartAmount.value - benefitCode.reductionAmount() < 1) {
            onError(InvalidBenefitCodeException("", resources.getString(R.string.payment_total_error_must_be_positive)))
            return
        }
        isAddDiscountButtonVisible.set(false)
        isDeleteDiscountButtonVisible.set(true)
        benefitCode.run {
            when (this) {
                is BenefitCode.DiscountBenefit -> validBenefitMessage.set(resources.getString(toDescriptionRes(), format()))
                is BenefitCode.GiftBenefit -> validBenefitMessage.set(description)
            }
        }
        isValidDiscountMessageVisible.set(true)

        if (benefitCode is BenefitCode.DiscountBenefit && benefitCode.isImmediate) validatedAmount.onNext(benefitCode.amountInCurrency())
        this.benefitCode.onNext(some(benefitCode as PaymentBenefit))
    }

    fun deleteDiscountCode() {
        validBenefitMessage.set(null)
        isValidDiscountMessageVisible.set(false)
        benefitCodeValue.set(null)
        isTypingEnabled.set(true)
        isDeleteDiscountButtonVisible.set(false)
        isAddDiscountButtonVisible.set(true)
        validatedAmount.onNext(.0)
        benefitCode.onNext(empty())
    }

    private fun BenefitCode.DiscountBenefit.toDescriptionRes() = if (this.isImmediate) {
        R.string.payment_discount_code_immediate_msg
    } else {
        R.string.payment_discount_code_deferred_msg
    }

    private fun BenefitCode.DiscountBenefit.amountInCurrency(): Double = when (type) {
        Type.AMOUNT -> discountAmount
        Type.PERCENTAGE -> Math.round(discountAmount * cartAmount).toDouble() / 100
    }

    private fun BenefitCode.DiscountBenefit.format() = when (type) {
        Type.AMOUNT ->PriceFormatter.format(price = discountAmount,round = true)
        Type.PERCENTAGE -> "${discountAmount.toInt()}%"
    }

/* ****************************************
 * Lifecycle
 * ****************************************/
    private val compositeDisposable = CompositeDisposable()

    init {
        currentBenefitCode?.let {
            onBenefitCodeValidated(it as BenefitCode)
            benefitCodeValue.set(it.code)
            isTypingEnabled.set(false)
        }
        compositeDisposable += finalTotalCartAmount.subscribe({}, {})
    }

    public override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}
