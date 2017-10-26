package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.domain.Product
import com.intermarche.moninter.ui.cart.ShoppingCartView.State.EMPTY
import com.intermarche.moninter.ui.cart.ShoppingCartView.State.FILLED
import com.intermarche.moninter.utils.UndoableCommand

class ShoppingCartView(private val filledView: FilledCartView,
                       private val emptyView: EmptyCartView,
                       private val onStateChange: (State) -> Unit) {

    var state = State.UNDEFINED

    fun setData(items: Collection<UiCartItem>) {
        updateViews(items)
    }

    fun removeItem(product: Product): UndoableCommand<Boolean> = filledView.removeItem(product)

    private fun updateViews(items: Collection<UiCartItem>) {
        if (items.isEmpty()) {
            emptyView.show()
            filledView.hide()
            changeState(EMPTY)
        } else {
            emptyView.hide()
            filledView.show()
            changeState(FILLED)
        }
        filledView.setData(items)
    }

    private fun changeState(newState: State) {
        if (newState != state) {
            state = newState
            onStateChange(state)
        }
    }

    enum class State { UNDEFINED, EMPTY, FILLED }
}