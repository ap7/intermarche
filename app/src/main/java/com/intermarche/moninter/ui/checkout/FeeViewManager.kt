package com.intermarche.moninter.ui.checkout

import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.bindView

class FeeViewManager(view: View) {
    private val nameView by view.bindView<TextView>(R.id.delivery_fee_name)
    private val amountView by view.bindView<TextView>(R.id.delivery_fee_amount)

    fun bindFee(fee: UiFee) {
        nameView.text = fee.label
        amountView.text = fee.value
    }
}