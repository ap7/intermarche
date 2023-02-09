package com.intermarche.moninter.ui.checkout.delivery

import android.graphics.Rect
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.checkout.UiDeliverySlotDesc
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.collapse
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.expand
import com.intermarche.moninter.utils.go
import kotlinx.android.synthetic.main.delivery_slot_desc.view.*

class DeliverySlotDescView(override val view: View) : ViewHolderDelegate<UiDeliverySlotDesc> {

    override fun bindItem(item: UiDeliverySlotDesc) {
        view.delivery_slot_desc_icon.setImageResource(item.imgRes)
        view.delivery_slot_desc_title.wording = item.title

        if (item.accessMode == Store.AccessMode.SHIPPING &&
            FeatureFlippingConfig.isLadEnabled() &&
            item.shippingExtraCostViewModel?.isServiceProviderAvailable() == true
        ) {
            item.price?.let {
                view.delivery_slot_desc_content.wording = view.context.getString(
                    item.getShippingNewDescRes(true),
                    PriceFormatter.format(
                        locale = countryLocale,
                        currency = currency,
                        price = item.price ?: 0.0
                    )
                )

                view.delivery_slot_fee_more_info.wording =
                    item.getShippingExtraCostLabel(view.context.resources)
                view.delivery_slot_expand_btn.setupExpandableView(view.delivery_slot_fee_more_info)
            } ?: run {
                showOldView(item)
            }
        } else {
            showOldView(item)
        }
    }

    private fun TextView.setupExpandableView(targetView: View) {
        setOnClickListener {
            when (targetView.visibility) {
                View.VISIBLE -> {
                    targetView.collapse {
                        setCompoundDrawablesWithIntrinsicBounds(
                            R.drawable.ic_help,
                            0,
                            R.drawable.ic_keyboard_arrow_down,
                            0
                        )
                    }
                }
                View.GONE -> {
                    targetView.expand {
                        setCompoundDrawablesWithIntrinsicBounds(
                            R.drawable.ic_help,
                            0,
                            R.drawable.ic_keyboard_arrow_up,
                            0
                        )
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

    private fun showOldView(item: UiDeliverySlotDesc) {
        view.delivery_slot_more_container.go()
        view.delivery_slot_desc_content.setText(item.descRes)
    }
}
