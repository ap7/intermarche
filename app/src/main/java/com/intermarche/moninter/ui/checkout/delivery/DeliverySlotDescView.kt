package com.intermarche.moninter.ui.checkout.delivery

import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.databinding.DeliverySlotDescBinding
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

class DeliverySlotDescView(override val view: View) : ViewHolderDelegate<UiDeliverySlotDesc> {

    val binding = DeliverySlotDescBinding.inflate(LayoutInflater.from(view.context))

    override fun bindItem(item: UiDeliverySlotDesc) {
        binding.deliverySlotDescIcon.setImageResource(item.imgRes)
        binding.deliverySlotDescTitle.wording = item.title

        if (item.accessMode == Store.AccessMode.SHIPPING &&
            FeatureFlippingConfig.isLadEnabled() &&
            item.shippingExtraCostViewModel?.isServiceProviderAvailable() == true
        ) {
            item.price?.let {
                binding.deliverySlotDescContent.wording =
                    view.context.getString(
                        item.getShippingNewDescRes(true),
                        PriceFormatter.format(
                            locale = countryLocale,
                            currency = currency,
                            price = item.price ?: 0.0
                        )
                    )

                binding.deliverySlotFeeMoreInfo.wording =
                    item.getShippingExtraCostLabel(view.context.resources)
                binding.deliverySlotExpandBtn.setupExpandableView(binding.deliverySlotFeeMoreInfo)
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
        binding.deliverySlotMoreContainer.go()
        binding.deliverySlotDescContent.setText(item.descRes)
    }
}
