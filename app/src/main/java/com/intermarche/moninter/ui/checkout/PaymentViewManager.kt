package com.intermarche.moninter.ui.checkout

import android.support.constraint.Group
import android.support.v7.widget.GridLayout
import android.support.v7.widget.GridLayout.LayoutParams
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.widget.AutoCompleteSpinner
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.collapse
import com.intermarche.moninter.utils.expand
import com.intermarche.moninter.utils.setDrawableRight

class PaymentViewManager(val view: View,
                         model: UiPaymentSummary,
                         defaultPaymentOption: UiPaymentOption? = null,
                         paymentSelectionAction: (pickedPaymentOption: UiPaymentOption) -> Unit) {

    private val slotFeesGroupView by view.bindView<Group>(R.id.payment_group_fees_slot)
    private val slotFeesView by view.bindView<TextView>(R.id.payment_fees_slot_value)
    private val slotFeesLabelView by view.bindView<TextView>(R.id.payment_fees_slot)
    private val floorFeesView by view.bindView<TextView>(R.id.payment_fees_floor_value)
    private val floorFeesGroupView by view.bindView<Group>(R.id.payment_group_fees_floor)
    private val liquidFeesView by view.bindView<TextView>(R.id.payment_fees_liquid_value)
    private val liquidFeesGroupView by view.bindView<Group>(R.id.payment_group_fees_liquid)
    private val totalCartView by view.bindView<TextView>(R.id.payment_total_cart_value)
    private val totalPayableView by view.bindView<TextView>(R.id.payment_total_payable_value)
    private val paymentMethodSpinner by view.bindView<AutoCompleteSpinner>(R.id.payment_method_spinner)
    private val paymentMethodLayout by view.bindView<FormTextInputLayout>(R.id.payment_method_input_layout)
    private val paymentCardGroup by view.bindView<Group>(R.id.payment_card_group)
    private val paymentCardsLayout by view.bindView<GridLayout>(R.id.payment_cards_layout)
    private val paymentCardSeeMoreSecurityView by view.bindView<TextView>(R.id.payment_security_3d_secure_see_more)
    private val paymentCardSeeMoreSecurityContentView by view.bindView<TextView>(R.id.payment_security_3d_secure_desc)
    private val paymentCardInfoDesc by view.bindView<TextView>(R.id.payment_card_info_desc)

    init {
        model.fees.takeUnless { it.isEmpty() }?.let {
            it.forEach {
                when (it.type) {
                    Fee.Type.PREPARATION -> {
                        slotFeesLabelView.setText(R.string.payment_fees_preparation)
                        slotFeesView.text = it.value
                        slotFeesGroupView.visibility = View.VISIBLE
                    }
                    Fee.Type.DELIVERY -> {
                        slotFeesLabelView.setText(R.string.payment_fees_shipping)
                        slotFeesView.text = it.value
                        slotFeesGroupView.visibility = View.VISIBLE
                    }
                    Fee.Type.VOLUME -> {
                        liquidFeesGroupView.visibility = View.VISIBLE
                        liquidFeesView.text = it.value
                    }
                    Fee.Type.LOCATION -> {
                        floorFeesView.text = it.value
                        floorFeesGroupView.visibility = View.VISIBLE
                    }
                }
            }
        }
        totalCartView.text = model.totalCartLabel
        totalPayableView.text = model.totalPayableLabel

        val paymentModesAdapter = ArrayAdapter<UiPaymentOption>(view.context,
                                                                android.R.layout.simple_spinner_item,
                                                                model.paymentOptions)
        paymentMethodSpinner.setAdapter(paymentModesAdapter)
        paymentMethodSpinner.setOnItemClickListener { _, _, position, _ ->
            paymentSelectionAction(paymentModesAdapter.getItem(position))
            paymentMethodLayout.error = null
            if (paymentModesAdapter.getItem(position).value.type == PaymentOption.Type.ONLINE) {
                paymentCardGroup.visibility = View.VISIBLE
            } else {
                paymentCardGroup.visibility = View.GONE
            }
        }
        paymentMethodSpinner.setText(defaultPaymentOption?.label)
        handlePaymentCardsDisplay(model)
    }

    private fun handlePaymentCardsDisplay(model: UiPaymentSummary) {
        val paymentCardsList = model.paymentOptions.firstOrNull { it.value.type == PaymentOption.Type.ONLINE }?.value?.paymentCardsList

        // Payment Cards GridLayout
        paymentCardsLayout.apply {
            columnCount = computePaymentCardsColumnCount(paymentCardsList)

            if (paymentCardsList?.contains(PaymentCard.CB) == true) addPaymentCardToLayout(R.drawable.img_logo_cb)
            if (paymentCardsList?.contains(PaymentCard.VISA) == true) addPaymentCardToLayout(R.drawable.img_logo_visa)
            if (paymentCardsList?.contains(PaymentCard.MASTERCARD) == true) addPaymentCardToLayout(R.drawable.img_logo_mastercard)
            if (paymentCardsList?.contains(PaymentCard.AMEX) == true) addPaymentCardToLayout(R.drawable.img_logo_amex)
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
        paymentCardInfoDesc.text = view.resources.getString(R.string.payment_card_info_desc).toHtmlSpanned()
    }

    // 3 columns to displays payment cards if we have 3 cards else we'll display it with a 2 columns layout
    private fun computePaymentCardsColumnCount(paymentCardsList: List<PaymentCard>?) =
            if (paymentCardsList?.size == 3) 3 else 2

    // Add a payment card image view to cards gridlayout with weight = 1, top and bottom padding
    private fun GridLayout.addPaymentCardToLayout(paymentCardResId: Int) {
        addView(ImageView(view.context).apply {
            setImageResource(paymentCardResId)
            layoutParams = LayoutParams().apply {
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                val padding = resources.getDimensionPixelSize(R.dimen.value_16dp)
                setPadding(0, padding, 0, padding)
            }
        })
    }
}
