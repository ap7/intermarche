package com.intermarche.moninter.ui.checkout.payment

import android.view.View
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.InvalidBenefitCodeException
import com.intermarche.moninter.domain.discount.Type
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

class DiscountViewModel(
    private val reductionsUseCase: UseItmReductionsUseCase,
    private val resources: AndroidResources
) : AutobindedViewModel {
    override val layout: Int = if (FeatureFlippingConfig.isMkpV2Enabled())
        R.layout.payment_discount_view
    else R.layout.payment_discount_view_premkpv2
    override val variable: Int = BR.model

    /**
     * Toggle use discount code
     */
    val isDiscountActive = ObservableBoolean(false)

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

    fun onChangeDiscountActive(isChecked: Boolean) {
        isDiscountActive.set(isChecked)
        if (isChecked) {
            if (!benefitCodeValue.get().isNullOrBlank()) {
                onClickValidateDiscountCode(null)
            }
        } else {
            reductionsUseCase.setDiscount(null)
            isValidDiscountMessageVisible.set(validBenefitMessage.get() != null)
        }
    }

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
            is UseItmReductionsUseCase.PaymentTotalMustBePositiveException -> benefitCodeError.set(
                resources.getString(R.string.payment_total_error_must_be_positive)
            )
            else -> error.set(throwable.toCommonErrorStringRes())
        }
    }

    fun onDiscountCodeChanged(count: Int) {
        isAddDiscountButtonActive.set(count > 0)
    }

    fun onClickValidateDiscountCode(view: View?) {
        onLoading()
        compositeDisposable += reductionsUseCase.validateDiscount(benefitCodeValue.get() ?: "")
            .map {
                reductionsUseCase.setDiscount(it)
                it
            }
            .subscribe(::onBenefitCodeValidated, ::onError)
    }

    private fun onBenefitCodeValidated(benefitCode: BenefitCode) {
        isLoading.set(false)
        isAddDiscountButtonVisible.set(false)
        isDeleteDiscountButtonVisible.set(true)
        benefitCode.run {
            when (this) {
                is BenefitCode.DiscountBenefit -> validBenefitMessage.set(
                    resources.getString(
                        toDescriptionRes(),
                        format()
                    )
                )
                is BenefitCode.GiftBenefit -> validBenefitMessage.set(description)
            }
        }
        isValidDiscountMessageVisible.set(true)
    }

    fun onClickDeleteDiscountCode(view: View?) {
        reductionsUseCase.setDiscount(null)
        benefitCodeValue.set(null)

        validBenefitMessage.set(null)
        isValidDiscountMessageVisible.set(false)
        isTypingEnabled.set(true)
        isDeleteDiscountButtonVisible.set(false)
        isAddDiscountButtonVisible.set(true)
    }

    private fun BenefitCode.DiscountBenefit.toDescriptionRes() = if (this.isImmediate) {
        R.string.payment_discount_code_immediate_msg
    } else {
        R.string.payment_discount_code_deferred_msg
    }

    private fun BenefitCode.DiscountBenefit.format() = when (type) {
        Type.AMOUNT -> PriceFormatter.format(price = discountAmount, round = true)
        Type.PERCENTAGE -> "${discountAmount.toInt()}%"
    }

    /* ****************************************
     * Lifecycle
     * ****************************************/
    private val compositeDisposable = CompositeDisposable()

    init {
        val previousBenefitCode = reductionsUseCase.discount
        if (previousBenefitCode != null) {
            benefitCodeValue.set(previousBenefitCode.code)
            onChangeDiscountActive(true)
        } else {
            isDiscountActive.set(!FeatureFlippingConfig.isMkpV2Enabled())
        }
    }

    override fun onCleared() {
        compositeDisposable.clear()
    }
}
