package com.intermarche.moninter.ui.checkout.payment

import android.view.View
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.MutableLiveData

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.PaymentMethodUseCase
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Method.CARD
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Method.CHECK
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.*
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class PaymentMethodViewModel(
        private val parentViewModel: PaymentViewModel,
        private val paymentMethodUseCase: PaymentMethodUseCase
        ): AutobindedViewModel {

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

    val paymentCards: List<PaymentCardViewModel>? = paymentMethodUseCase.getPaymentCards()?.map {
        PaymentCardViewModel(this, it)
    }
    val paymentCardsColumnCount: Int = if (paymentCards?.size == 3) 3 else 2

    val cardListVisible = ObservableBoolean(false)
    val cardSecurityVisible = ObservableBoolean(false)

    val paymentTypeDesc = ObservableInt()
    val paymentMethodDesc = ObservableInt()
    val paymentMethodDescVisible = ObservableBoolean(false)

    val isSeeMoreSecurityVisible = ObservableBoolean(false)

    val selectedPaymentCardId = ObservableInt(-1)
    val cardErrorVisible = ObservableBoolean(false)

    fun onClickSeeMoreSecurity(view: View?) {
        isSeeMoreSecurityVisible.set(!isSeeMoreSecurityVisible.get())
    }

    fun validate(): Boolean {
        if (!formValidator.validateForm() ||selectedPaymentType == null) return false

        return if (isCardSelectionError()) {
            cardErrorVisible.set(true)
            parentViewModel.scrollToPaymentMethod()
            false
        } else {
            true
        }
    }

    // *********************************************
    // * Internal
    // *********************************************


    private fun onPaymentSelection(selectedPaymentType: DeliveryMethod.PaymentOption.Type?) {
        paymentMethodUseCase.setPayment(selectedPaymentType)

        updatePaymentCardsVisibility()
        updatePaymentInfoDescription()
        updateIsValid()

        // Scroll to the next step
        if (selectedPaymentType == ONLINE && !FeatureFlippingConfig.isPelCheckoutEnabled()) {
            // scroll to the card type selection.
            parentViewModel.scrollToPaymentMethod()
        } else if (selectedPaymentType != null) {
            parentViewModel.scrollToBottom()
        }
    }

    fun selectPaymentCard(paymentCardViewModel: PaymentCardViewModel?) {
        paymentMethodUseCase.setPayment(selectedPaymentType, paymentCardViewModel?.paymentCard)
        selectedPaymentCardId.set(paymentCardViewModel?.id?: -1)
        cardErrorVisible.set(false)

        if (paymentCardViewModel != null) {
            parentViewModel.scrollToBottom()
        }
        updateIsValid()
    }

    private fun updatePaymentCardsVisibility() {
        cardSecurityVisible.set(selectedPaymentType == ONLINE)
        isSeeMoreSecurityVisible.set(false)
        cardListVisible.set(selectedPaymentType == ONLINE
                && !FeatureFlippingConfig.isPelCheckoutEnabled())

        if (selectedPaymentType != ONLINE) {
            selectPaymentCard(null)
        }
    }

    private fun updatePaymentInfoDescription() {
        paymentTypeDesc.set(when(selectedPaymentType) {
            ONLINE -> R.string.payment_type_desc_online
            TERMINAL -> R.string.payment_type_desc_terminal
            PICKUP -> R.string.payment_type_desc_pickup
            DELIVERY -> R.string.payment_type_desc_delivery
            null -> R.string.empty
        })

        paymentMethodDescVisible.set(selectedPaymentType != null && selectedPaymentType != ONLINE)
        val selectedPaymentMethods = paymentMethodUseCase.getPaymentMethods(selectedPaymentType)
        paymentMethodDesc.set(when {
            selectedPaymentMethods.containsAll(listOf(CARD, CHECK)) ->
                R.string.payment_method_desc_payment_card_check
            CARD in selectedPaymentMethods -> R.string.payment_method_desc_payment_card
            CHECK in selectedPaymentMethods -> R.string.payment_method_desc_check
            else -> R.string.empty
        })
    }

    private fun isCardSelectionError(): Boolean {
        return selectedPaymentType == null ||
            selectedPaymentType == ONLINE
            && !FeatureFlippingConfig.isPelCheckoutEnabled()
            && selectedPaymentCardId.get() < 0
    }

    private fun updateIsValid() {
        isValid.value = selectedPaymentType != null && !isCardSelectionError()
    }
}

class PaymentCardViewModel(
    private val parentViewModel: PaymentMethodViewModel,
    val paymentCard: PaymentCard): AutobindedViewModel {

    override val layout: Int = R.layout.payment_activity_card
    override val variable: Int = BR.viewModel
    val id: Int = paymentCard.ordinal
    val imageRes = when (paymentCard) {
        PaymentCard.CB -> R.drawable.img_logo_cb
        PaymentCard.VISA -> R.drawable.img_logo_visa
        PaymentCard.MASTERCARD -> R.drawable.img_logo_mastercard
        PaymentCard.AMEX -> R.drawable.img_logo_amex
    }

    val contentDescRes = when (paymentCard) {
        PaymentCard.CB -> R.string.payment_cb_content_desc
        PaymentCard.VISA -> R.string.payment_visa_content_desc
        PaymentCard.MASTERCARD -> R.string.payment_mastercard_content_desc
        PaymentCard.AMEX -> R.string.payment_amex_content_desc
    }

    fun onClick(view: View?) {
        parentViewModel.selectPaymentCard(this)
    }
}
