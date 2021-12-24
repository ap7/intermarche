package com.intermarche.moninter.ui.cart.view

import android.view.View
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show

class EmptyCartView(
    private val isUserConnected: Boolean,
    view: View,
    onEmptyCartActionButtonClick: () -> Unit
) {

    private val actionView = view.findViewById<View>(R.id.empty_action)
        .apply { setOnClickListener { onEmptyCartActionButtonClick() } }
    private val view = view.findViewById<View>(R.id.empty_layout)
    private val descriptionText = view.findViewById<TextView>(R.id.empty_message)
    private val buttonText = view.findViewById<Button>(R.id.empty_action)

    init {
        manageTextDisplayed()
    }

    private fun manageTextDisplayed() {
        descriptionText.wording = getEmptyDescription()
        buttonText.wording = getButtonText()
    }

    private fun getButtonText(): String {
        return if (!isUserConnected) {
            view.context.getString(R.string.shopping_cart_empty_not_connected_action_label)
        } else {
            view.context.getString(R.string.shopping_cart_empty_action_label)
        }
    }

    private fun getEmptyDescription(): String {
        return if (!isUserConnected) {
            view.context.getString(R.string.shopping_cart_not_connected_empty_message)
        } else {
            view.context.getString(R.string.shopping_cart_empty_message)
        }
    }

    fun hide() {
        view.go(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }
}
