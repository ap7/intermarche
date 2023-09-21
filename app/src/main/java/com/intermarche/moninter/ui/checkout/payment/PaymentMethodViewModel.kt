package com.intermarche.moninter.ui.checkout.payment

import android.view.View
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.databinding.BindingAdapter
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.PaymentMethodUseCase
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Method.CARD
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Method.CHECK
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard.AMEX
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard.CB
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard.MASTERCARD
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard.VISA
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.DELIVERY
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.ONLINE
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.PAYPAL
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.PICKUP
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.TERMINAL
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PaymentMethodViewModel(
    private val parentViewModel: PaymentViewModel,
    private val paymentMethodUseCase: PaymentMethodUseCase,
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
            PAYPAL -> R.string.payment_type_paypal
        }
    }

    private val _paymentMeansIllustrations: MutableStateFlow<List<Int>> = MutableStateFlow(
        getPaymentMeansIllustrationList(),
    )
    val paymentMeansIllustrations: StateFlow<List<Int>> = _paymentMeansIllustrations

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
        selectedPaymentType?.let { paymentMethodUseCase.setPayment(it) }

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
                PAYPAL -> R.string.payment_type_desc_paypal
                null -> R.string.empty
            },
        )

        paymentMethodDescVisible.set(selectedPaymentType != null && selectedPaymentType != ONLINE)
        val selectedPaymentMethods = paymentMethodUseCase.getSelectedPaymentOption()?.methods
            ?: emptyList()

        paymentMethodDesc.set(
            when {
                selectedPaymentMethods.containsAll(listOf(CARD, CHECK)) ->
                    R.string.payment_method_desc_payment_card_check
                CARD in selectedPaymentMethods -> R.string.payment_method_desc_payment_card
                CHECK in selectedPaymentMethods -> R.string.payment_method_desc_check
                else -> R.string.empty
            },
        )
    }

    private fun updateIsValid() {
        isValid.value = selectedPaymentType != null
    }

    private fun getPaymentMeansIllustrationList(): List<Int> {
        return paymentMethodUseCase.paymentCards.map {
            when (it) {
                AMEX -> R.drawable.ic_amex
                CB -> R.drawable.ic_cb
                VISA -> R.drawable.ic_visa
                MASTERCARD -> R.drawable.ic_mastercard
                else -> R.drawable.ic_cb
            }
        }.toMutableList().also {
            if (
                paymentMethodUseCase.paymentTypes.contains(TERMINAL) ||
                paymentMethodUseCase.paymentTypes.contains(PICKUP) ||
                paymentMethodUseCase.paymentTypes.contains(DELIVERY)
            ) {
                it += R.drawable.ic_tpe
            }
            if (paymentMethodUseCase.isPaypalAvailable) {
                it += R.drawable.ic_paypal
            }
        }
    }
}

@BindingAdapter("bindPaymentMeans", requireAll = false)
fun bindPaymentMeans(
    view: View?,
    viewModel: PaymentMethodViewModel?,
) {
    if (view is ComposeView && viewModel != null) {
        view.setContent {
            MonInterTheme {
                val paymentMeansIcons = viewModel.paymentMeansIllustrations
                    .collectAsStateWithLifecycle()
                PaymentMeansIllustration(
                    modifier = Modifier.fillMaxWidth(),
                    icons = paymentMeansIcons.value,
                )
            }
        }
    }
}
