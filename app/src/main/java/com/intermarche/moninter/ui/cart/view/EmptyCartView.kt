package com.intermarche.moninter.ui.cart.view

import android.view.View
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show

class EmptyCartView(private val isUserConnected: Boolean, view: View, onEmptyCartActionButtonClick: () -> Unit) {

    private val actionView = view.findViewById<View>(R.id.empty_action).apply { setOnClickListener { onEmptyCartActionButtonClick() } }
    private val view = view.findViewById<View>(R.id.empty_layout)
    private val descriptionText = view.findViewById<TextView>(R.id.empty_message)
    private val buttonText = view.findViewById<Button>(R.id.empty_action)

    init {
        manageTextDisplayed()
    }

    private fun manageTextDisplayed() {
        descriptionText.text = getEmptyDescription()
        buttonText.text = getButtonText()
    }

    private fun getButtonText(): String {
        return if (!isUserConnected) {
            view.context.getString(R.string.shopping_cart_empty_not_connected_action_label)
        } else {
            if (LocalFeatureFlipping.isFavouriteProductsListEnabled()) {
                view.context.getString(R.string.shopping_cart_empty_action_label)
            } else view.context.getString(R.string.shopping_cart_empty_action_label_legacy)
        }
    }

    private fun getEmptyDescription(): String {
        return if (!isUserConnected) {
            view.context.getString(R.string.shopping_cart_not_connected_empty_message)
        } else {
            if (LocalFeatureFlipping.isFavouriteProductsListEnabled()) {
                view.context.getString(R.string.shopping_cart_empty_message)
            } else view.context.getString(R.string.shopping_cart_empty_message_legacy)
        }
    }

    fun hide() {
        view.go(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }
}
