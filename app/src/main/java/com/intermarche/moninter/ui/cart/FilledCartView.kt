package com.intermarche.moninter.ui.cart

import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.ShoppingCart
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate

class FilledCartView(private val view: RecyclerView,
                     modifyItemQuantity: (ShoppingCart.Item) -> Unit,
                     deleteItem: (ShoppingCart.Item) -> Unit) {

    private val adapter by lazy {
        val itemViewCallbacks = object : CartItemView.Callbacks {
            override fun onQuantityClick(item: ShoppingCart.Item) = modifyItemQuantity(item)
            override fun onDeleteClick(item: ShoppingCart.Item) = deleteItem(item)

        }
        ArrayAdapter<Item>(MixedDelegate(
                Binder<Item, UiCartItem>(R.id.type_shopping_cart_item,
                                         R.layout.shopping_cart_list_item,
                                         { view -> CartItemView(view, itemViewCallbacks) }
                ),
                Binder<Item, Header>(R.id.type_shopping_cart_header,
                                     R.layout.shopping_cart_list_header,
                                     { view -> HeaderView(view) }
                )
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
        items.partition { it.isAvailable }.apply {
            first.toMutableList<Item>().apply {
                with(second.size) {
                    if (this > 0) {
                        add(Header(computeUnavailableHeaderLabel(this)))
                        addAll(second)
                    }
                }
                adapter.setItems(this)
            }
        }
    }


    /* ***************** */
    /*       Header      */
    /* ***************** */

    private fun computeUnavailableHeaderLabel(count: Int) = view.context.getString(R.string.shopping_cart_list_header_unavailable, count)

    data class Header(val text: CharSequence) : Item {
        override val viewType = R.id.type_shopping_cart_header
    }

    class HeaderView(override val view: View) : ViewHolderDelegate<Header> {
        private val textView = view as TextView
        override fun bindItem(item: Header, withPosition: Int) {
            textView.text = item.text
        }
    }
}
