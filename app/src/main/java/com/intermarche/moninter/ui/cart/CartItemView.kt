package com.intermarche.moninter.ui.cart

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.utils.cancelUrlLoading
import com.intermarche.moninter.utils.loadUrl
import com.intermarche.moninter.utils.removeOnClickListener

class CartItemView(override val view: View, private val callbacks: Callbacks) : ViewHolderDelegate<UiCartItem> {

    private val descriptionView = view.findViewById<TextView>(R.id.cart_item_description)
    private val conditioningView = view.findViewById<TextView>(R.id.cart_item_conditioning)
    private val imageView = view.findViewById<ImageView>(R.id.cart_item_image)
    private val volumeView = view.findViewById<TextView>(R.id.cart_item_volume)
    private val productPriceView = view.findViewById<TextView>(R.id.cart_item_product_price)
    private val totalPriceView = view.findViewById<TextView>(R.id.cart_item_total_price)
    private val quantityView = view.findViewById<TextView>(R.id.cart_item_quantity)

    override fun bindItem(item: UiCartItem, withPosition: Int) {
        item.apply {
            descriptionView.text = description
            conditioningView.text = conditioning
            volumeView.apply {
                text = volume
                visibility = if (volume == null) View.INVISIBLE else View.VISIBLE
            }
            productPriceView.text = productPrice
            totalPriceView.text = totalPrice
            quantityView.apply {
                text = quantity.toString()
                setOnClickListener { callbacks.onQuantityClick(item) }
            }
            imageUrl?.let { imageView.loadUrl(it) }
        }
    }

    override fun unbindItem() {
        imageView.cancelUrlLoading()
        quantityView.removeOnClickListener()
    }

    interface Callbacks {
        fun onQuantityClick(item: UiCartItem)
    }
}