package com.intermarche.moninter.ui.checkout.payment

import androidx.constraintlayout.widget.Group
import androidx.gridlayout.widget.GridLayout
import android.view.View
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.ONLINE
import com.intermarche.moninter.feature_flipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.checkout.UiPaymentOption
import com.intermarche.moninter.ui.checkout.UiPaymentSummary
import com.intermarche.moninter.ui.shared.views.OptionalSpinner
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.addView
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.collapse
import com.intermarche.moninter.utils.expand
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.setContentDescription
import com.intermarche.moninter.utils.setDrawableRight
import com.intermarche.moninter.utils.show


class PaymentViewManager(val view: View,
                         val model: UiPaymentSummary,
                         defaultPaymentOption: UiPaymentOption? = null,
                         val paymentSelectionAction: (pickedPaymentOption: UiPaymentOption) -> Unit,
                         private val paymentCardSelectionAction: (paymentCard: PaymentCard?) -> Unit) {

    private val paymentScrollView by view.bindView<ScrollView>(R.id.payment_scroll_view)
    private val paymentMethodView by view.bindView<OptionalSpinner>(R.id.payment_method_spinner)
    private val paymentCardGroup by view.bindView<Group>(R.id.payment_card_group)
    private val paymentCardsLayout by view.bindView<GridLayout>(R.id.payment_cards_layout)
    private val paymentCardSecurityGroup by view.bindView<Group>(R.id.payment_card_security_group)
    private val paymentCardSeeMoreSecurityView by view.bindView<TextView>(R.id.payment_security_3d_secure_see_more)
    private val paymentCardSeeMoreSecurityContentView by view.bindView<TextView>(R.id.payment_security_3d_secure_desc)
    private val paymentTypeDesc by view.bindView<TextView>(R.id.payment_type_desc)
    private val paymentMethodDesc by view.bindView<TextView>(R.id.payment_method_desc)
    private val paymentCardError by view.bindView<TextView>(R.id.payment_card_error)
    private val paymentCashBack by view.bindView<View>(R.id.payment_cashback)

    private val cardsView = mutableListOf<ImageView>()

    private var selectedPaymentType: PaymentOption.Type? = null
    private var selectedPaymentMethods = listOf<PaymentOption.Method?>()

    init {
        paymentMethodView.apply {
            values = model.paymentOptions
                    .distinctBy { it.label } // if PICKUP with check or card payment, we'll only show one pickup payment
                    .map { it to it.label }
            addOnValueChangeListener { value ->
                (value as UiPaymentOption?)?.let { onPaymentSelection(it) }
            }
            defaultPaymentOption?.let { selectedValue = it }
        }

        selectedPaymentType = defaultPaymentOption?.value?.type
        updatePaymentCardsVisibility()
        updatePaymentInfoDescription()
        handlePaymentCardsDisplay(model.paymentOptions)
    }

    fun showCardSelectionError(show: Boolean) {
        if (show) {
            scrollToTopOfPaymentCards()
            paymentCardError.show(animated = true)
        } else {
            paymentCardError.go(animated = true)
        }
    }

    private fun onPaymentSelection(selectedPaymentOption: UiPaymentOption) {
        paymentSelectionAction(selectedPaymentOption)
        selectedPaymentType = selectedPaymentOption.value.type
        selectedPaymentMethods = model.paymentOptions.filter { it.value.type == selectedPaymentType }.map { it.value.method }

        if (FeatureFlippingConfig.isPaylineIdEnabled()){
            paymentScrollView.post { paymentScrollView.fullScroll(View.FOCUS_DOWN) }
        }

        updatePaymentCardsVisibility()
        updatePaymentInfoDescription()
    }

    private fun updatePaymentCardsVisibility() {

        if (FeatureFlippingConfig.isPaylineIdEnabled() && selectedPaymentType == ONLINE ){
            paymentCardGroup.go()
            paymentCardSecurityGroup.show()
        } else if (selectedPaymentType == ONLINE){
            paymentCardGroup.show()
            paymentCardSecurityGroup.show()
            scrollToTopOfPaymentCards()
        } else {
            paymentCardGroup.go()
            paymentCardSecurityGroup.go()
            clearPaymentCardSelection()
        }
    }

    private fun scrollToTopOfPaymentCards() {
        paymentScrollView.post({ paymentScrollView.smoothScrollTo(0, paymentMethodView.bottom - 50) })
    }

    fun scrollToCashBack() {
        paymentScrollView.post { paymentScrollView.smoothScrollTo(0, paymentCashBack.top) }
    }

    private fun handlePaymentCardsDisplay(paymentOptions: List<UiPaymentOption>) {
        val paymentCardsList = paymentOptions.firstOrNull { it.value.type == PaymentOption.Type.ONLINE }?.value?.paymentCardsList

        // Payment Cards GridLayout
        paymentCardsLayout.apply {
            columnCount = computePaymentCardsColumnCount(paymentCardsList)

            paymentCardsList?.forEach { addPaymentCardToLayout(it) }
        }

        // Payment Card Security
        paymentCardSeeMoreSecurityView.setOnClickListener {
            when (paymentCardSeeMoreSecurityContentView.visibility) {
                View.VISIBLE -> {
                    paymentCardSeeMoreSecurityContentView.collapse({})
                    paymentCardSeeMoreSecurityView.setDrawableRight(R.drawable.ic_keyboard_arrow_down)
                }
                View.GONE, View.INVISIBLE -> {
                    paymentCardSeeMoreSecurityContentView.expand({})
                    paymentCardSeeMoreSecurityView.setDrawableRight(R.drawable.ic_keyboard_arrow_up)
                }
            }
        }
    }

    private fun updatePaymentInfoDescription() {
        paymentTypeDesc.wording = when (selectedPaymentType) {
            PaymentOption.Type.ONLINE -> view.resources.getString(R.string.payment_type_desc_online).toHtmlSpanned()
            PaymentOption.Type.TERMINAL -> view.resources.getString(R.string.payment_type_desc_terminal).toHtmlSpanned()
            PaymentOption.Type.PICKUP -> view.resources.getString(R.string.payment_type_desc_pickup).toHtmlSpanned()
            PaymentOption.Type.DELIVERY -> view.resources.getString(R.string.payment_type_desc_delivery).toHtmlSpanned()
            else -> ""
        }

        if (selectedPaymentType != null && selectedPaymentType != PaymentOption.Type.ONLINE) {
            paymentMethodDesc.wording = when {
                selectedPaymentMethods.containsAll(listOf(PaymentOption.Method.CARD, PaymentOption.Method.CHECK)) -> view.resources.getString(R.string.payment_method_desc_payment_card_check).toHtmlSpanned()
                selectedPaymentMethods.contains(PaymentOption.Method.CARD) -> view.resources.getString(R.string.payment_method_desc_payment_card).toHtmlSpanned()
                selectedPaymentMethods.contains(PaymentOption.Method.CHECK) -> view.resources.getString(R.string.payment_method_desc_check).toHtmlSpanned()
                else -> ""
            }
            paymentMethodDesc.show(animated = true)
            paymentScrollView.post({ paymentScrollView.smoothScrollTo(0, paymentScrollView.bottom) })
        } else {
            paymentMethodDesc.go(animated = true)
        }
    }

    private fun computePaymentCardsColumnCount(paymentCardsList: List<PaymentCard>?) =
            if (paymentCardsList?.size == 3) 3 else 2

    private fun GridLayout.addPaymentCardToLayout(paymentCard: PaymentCard) {
        addView(R.layout.payment_activity_card)
                .findViewById<ImageView>(R.id.payment_card)
                .apply {
                    cardsView.add(this)
                    setImageResource(paymentCard.paymentCardResId())
                    setContentDescription(paymentCard.contentDescResId())
                    setOnClickListener {
                        clearPaymentCardSelection()
                        paymentCardSelectionAction(paymentCard)
                        paymentCardError.go(animated = true)
                        isSelected = true
                        paymentScrollView.post({ paymentScrollView.fullScroll(View.FOCUS_DOWN) })
                    }
                }
    }

    private fun clearPaymentCardSelection() {
        paymentCardSelectionAction(null)
        paymentCardError.go(animated = true)
        cardsView.forEach {
            it.isSelected = false
        }
    }

    private fun PaymentCard.paymentCardResId() = when (this) {
        PaymentCard.CB -> R.drawable.img_logo_cb
        PaymentCard.VISA -> R.drawable.img_logo_visa
        PaymentCard.MASTERCARD -> R.drawable.img_logo_mastercard
        PaymentCard.AMEX -> R.drawable.img_logo_amex
    }

    private fun PaymentCard.contentDescResId() = when (this) {
        PaymentCard.CB -> R.string.payment_cb_content_desc
        PaymentCard.VISA -> R.string.payment_visa_content_desc
        PaymentCard.MASTERCARD -> R.string.payment_mastercard_content_desc
        PaymentCard.AMEX -> R.string.payment_amex_content_desc
    }
}
