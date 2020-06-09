package com.intermarche.moninter.ui.checkout

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.setContentDescription
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

class ExpandableFeeViewManager(view: View) {
    private val feeViewManager by unsafeLazy { FeeViewManager(view) }
    private val legendView by view.bindView<TextView>(R.id.delivery_fee_legend)

    init {
        view.findViewById<ImageView>(R.id.delivery_fee_toggle).setOnClickListener { imageView ->
            legendView.apply { if (imageView.isSelected) go() else show() }
            imageView.apply {
                setContentDescription(if (isSelected) R.string.delivery_methods_fee_expand_description_close else R.string.delivery_methods_fee_expand_description_open)
                isSelected = !isSelected
            }
        }
    }

    fun bindFee(fee: UiFee) {
        feeViewManager.bindFee(fee)
        legendView.wording = fee.legend
    }
}
