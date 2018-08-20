package com.intermarche.moninter.ui.cart.view

import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.ui.cart.UiCartItem
import com.intermarche.moninter.ui.shared.views.ImageOption
import com.intermarche.moninter.ui.shared.views.benefit.BenefitView
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.show

class CartItemView(override val view: View, private val callbacks: Callbacks) : ViewHolderDelegate<UiCartItem> {

    private val descriptionView = view.findViewById<TextView>(R.id.cart_item_description)
    private val conditioningView = view.findViewById<TextView>(R.id.cart_item_conditioning)
    private val benefitView = view.findViewById<BenefitView>(R.id.cart_item_benefit)
    private val imageView = view.findViewById<ImageView>(R.id.cart_item_image)
    private val volumeView = view.findViewById<TextView>(R.id.cart_item_volume)
    private val productPriceView = view.findViewById<TextView>(R.id.cart_item_product_price)
    private val totalPriceView = view.findViewById<TextView>(R.id.cart_item_total_price)
    private val totalInitialPriceView = view.findViewById<TextView>(R.id.cart_item_total_initial_price)
    private val quantityView = view.findViewById<TextView>(R.id.cart_item_quantity)
    private val quantityReadOnlyView = view.findViewById<TextView>(R.id.cart_item_quantity_unavailable)
    private val availableView = view.findViewById<View>(R.id.cart_item_available)
    private val unavailableView = view.findViewById<View>(R.id.cart_item_unavailable)
    private val replaceView = view.findViewById<View>(R.id.cart_item_unavailable_replace)
    private val collectorContainer = view.findViewById<LinearLayout>(R.id.cart_item_collector)
    private val collectorIcon = view.findViewById<ImageView>(R.id.product_collector_icon)
    private val collectorPointNbr = view.findViewById<TextView>(R.id.product_collector_point)
    private val collectorLabel = view.findViewById<TextView>(R.id.product_collector_label)


    override fun bindItem(item: UiCartItem) {
        item.apply {
            descriptionView.apply {
                text = description
                isEnabled = isAvailable
            }
            conditioningView.text = conditioning
            volumeView.apply {
                text = volume
                if (volume == null) hide() else show()
            }
            imageView.apply {
                imageUrl.let {
                    if (isAvailable)
                        loadUrl(it, ImageOption.placeholder(R.drawable.bg_product_placeholder), ImageOption.error(R.drawable.ic_product_no_visual))
                    else
                        loadUrl(it, ImageOption.disabled(), ImageOption.placeholder(R.drawable.bg_product_placeholder), ImageOption.error(R.drawable.ic_product_no_visual))
                }
            }

            collector?.let {
                collectorContainer.apply {
                    show()
                }
                collectorPointNbr.text = collector.pointNbr
                collectorLabel.text = collector.label
                collectorIcon.apply {
                    collector.url.let { url -> loadUrl(url) }
                }
            } ?: collectorContainer.apply { go() }


            if (isAvailable) {
                availableView.show()
                unavailableView.hide()

                productPriceView.text = productPrice
                totalPriceView.text = totalPrice
                quantityView.apply {
                    text = quantity
                    setOnClickListener { callbacks.onQuantityClick(cartItem) }
                }
            } else {
                quantityReadOnlyView.text = quantity
                availableView.hide()
                unavailableView.show()
            }
            benefitView.apply {
                if (benefit == null) {
                    hide()
                } else {
                    bindBenefit(benefit)
                    show()
                }
            }
            totalInitialPriceView.apply {
                if (totalInitialPrice == null) {
                    hide()
                } else {
                    text = totalInitialPrice
                    show()
                }
            }
            replaceView.apply {
                setOnClickListener { callbacks.onReplaceClick(cartItem) }
            }


        }
    }

    override fun unbindItem() {
        quantityView.removeOnClickListener()
    }

    interface Callbacks {
        fun onQuantityClick(item: Item)
        fun onDeleteClick(item: Item)
        fun onReplaceClick(item: Item)
    }
}