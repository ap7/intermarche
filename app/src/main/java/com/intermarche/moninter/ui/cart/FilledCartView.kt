package com.intermarche.moninter.ui.cart

import android.support.v7.util.DiffUtil
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ViewHolder
import android.support.v7.widget.helper.ItemTouchHelper
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.cart.FilledCartView.Header
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

class FilledCartView(private val view: RecyclerView,
                     modifyItemQuantity: (ShoppingCart.Item) -> Unit,
                     deleteItem: (ShoppingCart.Item) -> Unit) {

    private val cartAdapter by unsafeLazy {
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
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
            ItemTouchHelper(ItemTouchCallbacks(cartAdapter, deleteItem)).attachToRecyclerView(this)
        }
    }

    fun hide() {
        view.hide(animated = true)
    }

    fun show() {
        view.show(animated = true)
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
                cartAdapter.let {
                    val diff = DiffUtil.calculateDiff(DiffUtilCallback(it.getItems(), this))
                    it.setItems(this, notifyChanges = false)
                    diff.dispatchUpdatesTo(it)
                }
            }
        }
    }

    /* *********************************************
     * Item Touch Helper
     * *********************************************/

    private class ItemTouchCallbacks(private val adapter: ArrayAdapter<MixedDelegate.Item>,
                                     private val deleteItem: (ShoppingCart.Item) -> Unit) : ItemTouchHelper.Callback() {

        override fun getMovementFlags(recyclerView: RecyclerView?, viewHolder: ViewHolder): Int {
            return if (adapter.getItem(viewHolder.adapterPosition) is UiCartItem) {
                makeMovementFlags(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT)
            } else {
                makeMovementFlags(0, 0)
            }
        }

        override fun onMove(recyclerView: RecyclerView?, viewHolder: ViewHolder?, target: ViewHolder?): Boolean = false // Not handled

        override fun onSwiped(viewHolder: ViewHolder, direction: Int) {
            val item = adapter.getItem(viewHolder.adapterPosition) as UiCartItem
            deleteItem(item.cartItem)
            adapter.removeItemAt(viewHolder.adapterPosition)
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
        override fun bindItem(item: Header) {
            textView.text = item.text
        }
    }
}

private class DiffUtilCallback(private val oldItems: List<Item>,
                               private val newItems: List<Item>) : DiffUtil.Callback() {

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        val oldItem = oldItems[oldItemPosition]
        val newItem = newItems[newItemPosition]

        if (oldItem is Header && newItem is Header) {
            return oldItem == newItem
        }
        if (oldItem is UiCartItem && newItem is UiCartItem) {
            return oldItem.id == newItem.id
        }
        return false
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int) = oldItems[oldItemPosition] == newItems[newItemPosition]

    // Fake value to force redraw instead of rebind (including view recycling)
    override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int) = Any()

    override fun getOldListSize() = oldItems.size

    override fun getNewListSize() = newItems.size
}
