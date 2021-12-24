package com.intermarche.moninter.ui.checkout.payment

import android.view.View
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.PaymentMethodUseCase
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Method.CARD
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Method.CHECK
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.DELIVERY
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.ONLINE
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.PICKUP
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.TERMINAL
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class PaymentMethodViewModel(
    private val parentViewModel: PaymentViewModel,
    private val paymentMethodUseCase: PaymentMethodUseCase
) : AutobindedViewModel {

    // *********************************************
    // * Exposed values
    // *******************************************
    override val layout: Int = R.layout.payment_cards
    override val variable: Int = BR.viewModel

    val isValid = MutableLiveData<Boolean>(false)
    val formValidator: FormValidator = FormValidator()

    val paymentOptions = paymentMethodUseCase.paymentTypes.map {
        it to when (it) {
            TERMINAL -> R.string.payment_type_terminal
            ONLINE -> R.string.payment_type_online
            PICKUP -> R.string.payment_type_pickup
            DELIVERY -> R.string.payment_type_delivery
        }
    }

    var selectedPaymentType: DeliveryMethod.PaymentOption.Type? = null
        set(value) {
            field = if (paymentOptions.size == 1) {
                paymentOptions.first().first
            } else {
                value
            }
            onPaymentSelection(field)
        }

    val cardSecurityVisible = ObservableBoolean(false)

    val paymentTypeDesc = ObservableInt()
    val paymentMethodDesc = ObservableInt()
    val paymentMethodDescVisible = ObservableBoolean(false)

    val isSeeMoreSecurityVisible = ObservableBoolean(false)

    val selectedPaymentCardId = ObservableInt(-1)

    fun onClickSeeMoreSecurity(view: View?) {
        isSeeMoreSecurityVisible.set(!isSeeMoreSecurityVisible.get())
    }

    fun validate(): Boolean {
        return formValidator.validateForm() && selectedPaymentType != null
    }

    // *********************************************
    // * Internal
    // *********************************************

    private fun onPaymentSelection(selectedPaymentType: DeliveryMethod.PaymentOption.Type?) {
        paymentMethodUseCase.setPayment(selectedPaymentType)

        updatePaymentInfoDescription()

        cardSecurityVisible.set(selectedPaymentType == ONLINE)
        isSeeMoreSecurityVisible.set(false)

        updateIsValid()
    }

    private fun updatePaymentInfoDescription() {
        paymentTypeDesc.set(
            when (selectedPaymentType) {
                ONLINE -> R.string.payment_type_desc_online
                TERMINAL -> R.string.payment_type_desc_terminal
                PICKUP -> R.string.payment_type_desc_pickup
                DELIVERY -> R.string.payment_type_desc_delivery
                null -> R.string.empty
            }
        )

        paymentMethodDescVisible.set(selectedPaymentType != null && selectedPaymentType != ONLINE)
        val selectedPaymentMethods = paymentMethodUseCase.getPaymentMethods(selectedPaymentType)
        paymentMethodDesc.set(
            when {
                selectedPaymentMethods.containsAll(listOf(CARD, CHECK)) ->
                    R.string.payment_method_desc_payment_card_check
                CARD in selectedPaymentMethods -> R.string.payment_method_desc_payment_card
                CHECK in selectedPaymentMethods -> R.string.payment_method_desc_check
                else -> R.string.empty
            }
        )
    }

    private fun updateIsValid() {
        isValid.value = selectedPaymentType != null
    }
}
