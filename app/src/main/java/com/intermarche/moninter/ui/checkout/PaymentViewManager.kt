package com.intermarche.moninter.ui.checkout

import android.support.constraint.Group
import android.view.View
import android.widget.ArrayAdapter
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.widget.AutoCompleteSpinner
import com.intermarche.moninter.utils.bindView

class PaymentViewManager(view: View,
                         model: UiPaymentSummary,
                         defaultPaymentOption: UiPaymentOption? = null,
                         paymentSelectionAction: (pickedPaymentOption: UiPaymentOption) -> Unit) {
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

    init {
        model.fees.forEach {
            when (it.type) {
                Fee.Type.PREPARATION -> {
                    slotFeesLabelView.setText(R.string.payment_fees_preparation)
                    slotFeesView.text = it.value
                }
                Fee.Type.DELIVERY -> {
                    slotFeesLabelView.setText(R.string.payment_fees_shipping)
                    slotFeesView.text = it.value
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
        totalCartView.text = model.totalCartLabel
        totalPayableView.text = model.totalPayableLabel

        val paymentModesAdapter = ArrayAdapter<UiPaymentOption>(view.context,
                                                                android.R.layout.simple_spinner_item,
                                                                model.paymentOptions)
        paymentMethodSpinner.setAdapter(paymentModesAdapter)
        paymentMethodSpinner.setOnItemClickListener { _, _, position, _ ->
            paymentSelectionAction(paymentModesAdapter.getItem(position))
            paymentMethodLayout.error = null
        }

        paymentMethodSpinner.setText(defaultPaymentOption?.label)
    }
}