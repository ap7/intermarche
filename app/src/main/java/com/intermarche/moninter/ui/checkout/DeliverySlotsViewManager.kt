package com.intermarche.moninter.ui.checkout

import android.support.annotation.DrawableRes
import android.support.annotation.StringRes
import android.support.constraint.Group
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.store.delivery.TimeSlotsView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.unsafeLazy

open class DeliverySlotsViewManager(private val view: View,
                                    private val timeSlotView: TimeSlotsView,
                                    private val emptyView: EmptyDeliveryView) {

    private val iconView by unsafeLazy { view.findViewById<ImageView>(R.id.delivery_icon) }
    private val subtitleView by unsafeLazy { view.findViewById<TextView>(R.id.delivery_subtitle) }
    private val detailView by unsafeLazy { view.findViewById<TextView>(R.id.delivery_detail) }
    private val filledViewGroup by unsafeLazy { view.findViewById<Group>(R.id.delivery_filled_view_group) }

    fun setSubtitle(subtitle: String) {
        subtitleView.text = subtitle
    }

    fun showEmptyView() {
        filledViewGroup.go()
        emptyView.show()
    }

    fun setDetail(@StringRes titleRes: Int) {
        detailView.setText(titleRes)
    }

    fun setImage(@DrawableRes imageRes: Int) {
        iconView.setImageResource(imageRes)
    }
}