package com.intermarche.moninter.ui.checkout

import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.addView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

class SlotFeesView(view: View, fees: List<UiFee>) {

    private val feesView by unsafeLazy { view.findViewById<ViewGroup>(R.id.delivery_fees) }
    private val feesHeaderView by unsafeLazy { view.findViewById<View>(R.id.delivery_fees_header) }

    init {
        if (fees.isNotEmpty()) {
            feesHeaderView.show()
            fees.forEach { fee ->
                if (fee.hasLegend()) feesView.addView(R.layout.delivery_methods_fee_expandable).also { ExpandableFeeViewManager(it).bindFee(fee) }
                else feesView.addView(R.layout.delivery_methods_fee).also { FeeViewManager(it).bindFee(fee) }
            }
        }
    }

    /*fun clear() {
        clearFees()
    }

    private fun clearFees() {
        feesHeaderView.go()
        feesView.removeAllViews()
    }*/
}