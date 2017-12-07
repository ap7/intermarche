package com.intermarche.moninter.ui.cart

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.ui.shared.views.ImageOption
import com.intermarche.moninter.ui.shared.views.cancelLoading
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.show

class CartItemView(override val view: View, private val callbacks: Callbacks) : ViewHolderDelegate<UiCartItem> {

    private val descriptionView = view.findViewById<TextView>(R.id.cart_item_description)
    private val conditioningView = view.findViewById<TextView>(R.id.cart_item_conditioning)
    private val imageView = view.findViewById<ImageView>(R.id.cart_item_image)
    private val volumeView = view.findViewById<TextView>(R.id.cart_item_volume)
    private val productPriceView = view.findViewById<TextView>(R.id.cart_item_product_price)
    private val totalPriceView = view.findViewById<TextView>(R.id.cart_item_total_price)
    private val quantityView = view.findViewById<TextView>(R.id.cart_item_quantity)
    private val availableView = view.findViewById<View>(R.id.cart_item_available)
    private val unavailableView = view.findViewById<View>(R.id.cart_item_unavailable)
    private val bottomSpacerView = view.findViewById<View>(R.id.bottom)
    private val deleteView = view.findViewById<View>(R.id.cart_item_unavailable_delete)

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
            imageView.apply { imageUrl.let { if (isAvailable) loadUrl(it) else loadUrl(it, ImageOption.disabled()) } }

            if (isAvailable) {
                availableView.show()
                bottomSpacerView.go()
                unavailableView.hide()

                productPriceView.text = productPrice
                totalPriceView.text = totalPrice
                quantityView.apply {
                    text = quantity
                    setOnClickListener { callbacks.onQuantityClick(cartItem) }
                }
            } else {
                availableView.hide()
                bottomSpacerView.show()
                unavailableView.show()
                deleteView.setOnClickListener { callbacks.onDeleteClick(cartItem) }
            }
        }
    }

    override fun unbindItem() {
        imageView.cancelLoading()
        quantityView.removeOnClickListener()
        deleteView.removeOnClickListener()
    }

    interface Callbacks {
        fun onQuantityClick(item: Item)
        fun onDeleteClick(item: Item)
    }
}