package com.intermarche.moninter.ui.cart.view

import android.content.Context
import android.support.v7.util.DiffUtil
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.helper.ItemTouchHelper
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.cart.UiCartItem
import com.intermarche.moninter.ui.cart.UiUniverse
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.SwipeDismissCallbacks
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
            ItemTouchHelper(SwipeDismissCallbacks(
                    context = context,
                    isDismissable = { position -> cartAdapter.getItem(position) is UiCartItem },
                    deleteItem = { position ->
                        deleteItem((cartAdapter.getItem(position) as UiCartItem).cartItem)
                        cartAdapter.removeItemAt(position)
                    }
            )).attachToRecyclerView(this)
        }
    }


    fun hide() {
        view.hide(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }

    fun setData(items: Collection<UiCartItem>,
                universes: List<UiUniverse>) {
        processData(items, universes, view.context).let { list ->
            cartAdapter.apply {
                val diff = DiffUtil.calculateDiff(DiffUtilCallback(getItems(), list))
                setItems(list, notifyChanges = false)
                diff.dispatchUpdatesTo(this)
            }
        }
    }
}

internal fun processData(items: Collection<UiCartItem>,
                         universes: List<UiUniverse>,
                         context: Context): List<Item> = items.partition { it.isAvailable }.run {
    val availableItems = first.groupBy { it.cartItem.product.universeId }
    universes.fold(mutableListOf<Item>()) { acc, universe ->
        // list all available products grouped by universe
        acc.apply {
            availableItems[universe.id]?.let {
                add(Header(universe.name, context.computeAvailableHeaderLabel(universe.name, it.size)))
                addAll(it)
            }
        }
    }.apply {
        with(second.size) {
            if (this > 0) {
                add(Header(HEADER_UNAVAILABLE_ID, context.computeUnavailableHeaderLabel(this)))
                addAll(second)
            }
        }
    }
}

private class DiffUtilCallback(private val oldItems: List<Item>,
                               private val newItems: List<Item>) : DiffUtil.Callback() {

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        val oldItem = oldItems[oldItemPosition]
        val newItem = newItems[newItemPosition]

        if (oldItem is Header && newItem is Header) {
            return oldItem.id == newItem.id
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

/* ***************** */
/*       Header      */
/* ***************** */

internal fun Context.computeAvailableHeaderLabel(universe: String, count: Int) = getString(R.string.shopping_cart_list_header_available, universe, count)

internal fun Context.computeUnavailableHeaderLabel(count: Int) = getString(R.string.shopping_cart_list_header_unavailable, count)

data class Header(val id: String,
                  val text: CharSequence) : Item {
    override val viewType = R.id.type_shopping_cart_header
}

class HeaderView(override val view: View) : ViewHolderDelegate<Header> {
    private val textView = view as TextView
    override fun bindItem(item: Header) {
        textView.text = item.text
    }
}

private const val HEADER_UNAVAILABLE_ID = "x-unavailable_products"
