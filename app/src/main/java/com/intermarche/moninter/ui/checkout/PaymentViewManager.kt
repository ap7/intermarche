package com.intermarche.moninter.ui.checkout

import android.support.constraint.Group
import android.support.v7.widget.GridLayout
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.ONLINE
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.ONLINE_PAYMENT
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.widget.AutoCompleteSpinner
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
                         model: UiPaymentSummary,
                         defaultPaymentOption: UiPaymentOption? = null,
                         paymentSelectionAction: (pickedPaymentOption: UiPaymentOption) -> Unit,
                         private val paymentCardSelectionAction: (paymentCard: PaymentCard?) -> Unit) {

    private val paymentScrollView by view.bindView<ScrollView>(R.id.payment_scroll_view)
    private val paymentMethodSpinner by view.bindView<AutoCompleteSpinner>(R.id.payment_method_spinner)
    private val paymentMethodLayout by view.bindView<FormTextInputLayout>(R.id.payment_method_input_layout)
    private val paymentCardGroup by view.bindView<Group>(R.id.payment_card_group)
    private val paymentCardsLayout by view.bindView<GridLayout>(R.id.payment_cards_layout)
    private val paymentCardSeeMoreSecurityView by view.bindView<TextView>(R.id.payment_security_3d_secure_see_more)
    private val paymentCardSeeMoreSecurityContentView by view.bindView<TextView>(R.id.payment_security_3d_secure_desc)
    private val paymentInfoDesc by view.bindView<TextView>(R.id.payment_info_desc)
    private val paymentCardError by view.bindView<TextView>(R.id.payment_card_error)

    private val cardsView = mutableListOf<ImageView>()

    private var paymentType: PaymentOption.Type? = null
    private var isCashbackActive: Boolean = false

    init {
        val paymentModesAdapter = if (!LocalFeatureFlipping.isFeatureActivated(ONLINE_PAYMENT)) {
            val payments = model.paymentOptions.filter { it.value.type != PaymentOption.Type.ONLINE }
            ArrayAdapter<UiPaymentOption>(view.context,
                                          android.R.layout.simple_spinner_item,
                                          payments)
        }
        else {
            ArrayAdapter<UiPaymentOption>(view.context,
                                          android.R.layout.simple_spinner_item,
                                          model.paymentOptions)
        }

        paymentMethodSpinner.setAdapter(paymentModesAdapter)
        paymentMethodSpinner.setOnItemClickListener { _, _, position, _ ->
            paymentModesAdapter.getItem(position).apply {
                paymentSelectionAction(this)
                paymentType = value.type
            }
            paymentMethodLayout.error = null
            updatePaymentCardsVisibility()
            updatePaymentInfoDescription()
        }
        paymentType = defaultPaymentOption?.value?.type
        paymentMethodSpinner.setText(defaultPaymentOption?.label)
        updatePaymentCardsVisibility()
        updatePaymentInfoDescription()
        handlePaymentCardsDisplay(model.paymentOptions)
    }

    fun updatePaymentCardsVisibility() {
        if (paymentType == ONLINE) {
            paymentCardGroup.visibility = View.VISIBLE
        } else {
            paymentCardGroup.visibility = View.GONE
            clearPaymentCardSelection()
        }
    }

    fun showCardSelectionError(show: Boolean) {
        if (show) {
            paymentScrollView.smoothScrollTo(0, paymentCardGroup.top - 50)
            paymentCardError.show(animated = true)
        } else {
            paymentCardError.go(animated = true)
        }
    }

    fun updateCashbackActivation(isActive: Boolean) {
        isCashbackActive = isActive
        updatePaymentInfoDescription()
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
        if (paymentType == PaymentOption.Type.ONLINE && isCashbackActive) {
            paymentInfoDesc.text = view.resources.getString(R.string.payment_info_online_and_cashback).toHtmlSpanned()
        }
        else if (paymentType == PaymentOption.Type.ONLINE) {
            paymentInfoDesc.text = view.resources.getString(R.string.payment_info_online).toHtmlSpanned()
        }
        else {
            paymentInfoDesc.text = view.resources.getString(R.string.payment_info).toHtmlSpanned()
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
