package com.intermarche.moninter.ui.cart

import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.SimpleDelegate

class FilledCartView(private val view: RecyclerView, modifyItemQuantity: (UiCartItem) -> Unit) {

    private val adapter by lazy {
        val itemViewCallbacks = object : CartItemView.Callbacks {
            override fun onQuantityClick(item: UiCartItem) = modifyItemQuantity(item)
        }
        ArrayAdapter(SimpleDelegate<UiCartItem>(
                R.layout.shopping_cart_list_item,
                { view -> CartItemView(view, itemViewCallbacks) }
        )).also { view.adapter = it }
    }

    init {
        view.apply {
            layoutManager = LinearLayoutManager(view.context)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }
    }

    fun hide() {
        view.visibility = View.INVISIBLE
    }

    fun show() {
        view.visibility = View.VISIBLE
    }

    fun setData(items: Collection<UiCartItem>) {
        adapter.setItems(items.toList())
    }
}
