package com.intermarche.moninter.ui.checkout

import android.graphics.Rect
import android.view.View
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.*
import kotlinx.android.synthetic.main.delivery_slot_desc.view.*
import java.util.*

class DeliverySlotDescView(override val view: View) : ViewHolderDelegate<UiDeliverySlotDesc> {

    override fun bindItem(item: UiDeliverySlotDesc) {
        view.delivery_slot_desc_icon.setImageResource(item.imgRes)
        view.delivery_slot_desc_title.wording = item.title

        if (item.accessMode == Store.AccessMode.SHIPPING && LocalFeatureFlipping.isLadEnabled()) {
            item.moreInfo?.let {

                view.delivery_slot_desc_content.wording = view.context.getString(item.descRes, PriceFormatter.format(
                        locale = Locale.getDefault(),
                        currency = currency,
                        price = it.price))

                if (it.locationFees != 0.0 || it.volumeFees != 0.0) {

                    view.delivery_slot_fee_more_info.wording = view.context.getFeeInfoDeliveryServices(it.volumeFees, it.locationFees)
                    view.delivery_slot_expand_btn.setupExpandableView(view.delivery_slot_fee_more_info)
                } else {
                    view.delivery_slot_more_container.go()
                }

            } ?: run {
                showOldView(item)
            }
        } else {
            showOldView(item)
        }
    }

    private fun Button.setupExpandableView(targetView: View) {



        setOnClickListener {
            when (targetView.visibility) {
                View.VISIBLE -> {
                    targetView.collapse {
                        setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_help, 0, R.drawable.ic_keyboard_arrow_down, 0)
                    }
                }
                View.GONE -> {
                    targetView.expand {
                        setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_help, 0, R.drawable.ic_keyboard_arrow_up, 0)
                        val buttonRect = Rect()
                        getDrawingRect(buttonRect)
                        val targetRect = Rect()
                        targetView.getDrawingRect(targetRect)
                        targetRect.union(buttonRect)
                        requestRectangleOnScreen(targetRect)
                    }
                }
            }
        }
    }

    private fun showOldView(item : UiDeliverySlotDesc){
        view.delivery_slot_more_container.go()
        view.delivery_slot_desc_content.setText(item.descRes)
    }

}
