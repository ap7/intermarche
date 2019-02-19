package com.intermarche.moninter.ui.cart.view

import android.content.Context
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.cart.ShoppingCartAnimationsViewModel
import com.intermarche.moninter.ui.cart.UiCart
import com.intermarche.moninter.ui.cart.UiCartBenefits
import com.intermarche.moninter.ui.cart.UiCartItem
import com.intermarche.moninter.ui.cart.UiSubstitution
import com.intermarche.moninter.ui.cart.UiUniverse
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.DatabindingMixedDelegateItem
import com.intermarche.moninter.ui.shared.widget.DatabindingViewHolderDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.SwipeDismissCallbacks
import com.intermarche.moninter.utils.drawableLeft
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.tint
import com.intermarche.moninter.utils.unsafeLazy

class FilledCartView(private val view: RecyclerView,
                     modifyItemQuantity: (ShoppingCart.Item) -> Unit,
                     deleteItem: (ShoppingCart.Item) -> Unit,
                     showLoyaltyDialog: () -> Unit,
                     replaceItem: (ShoppingCart.Item) -> Unit,
                     onSubstitutionClicked: () -> Unit,
                     addCommentClicked: (ShoppingCart.Item) -> Unit) {

    private val cartAdapter by unsafeLazy {
        val itemViewCallbacks = object : CartItemView.Callbacks {
            override fun onAddCommentClick(item: ShoppingCart.Item) = addCommentClicked(item)

            override fun onQuantityClick(item: ShoppingCart.Item) = modifyItemQuantity(item)
            override fun onDeleteClick(item: ShoppingCart.Item) = deleteItem(item)
            override fun onReplaceClick(item: ShoppingCart.Item) = replaceItem(item)
        }
        ArrayAdapter<Item>(MixedDelegate(
                Binder<Item, UiCartItem>(R.id.type_shopping_cart_item,
                                         R.layout.shopping_cart_list_item,
                                         { view -> CartItemView(view, itemViewCallbacks) }),
                Binder<Item, Header>(R.id.type_shopping_cart_header,
                                     R.layout.shopping_cart_list_header,
                                     ::HeaderView),
                Binder<Item, UiCartBenefits>(R.id.type_shopping_cart_benefits,
                                             R.layout.shopping_cart_list_benefits,
                                             { view -> BenefitsView(view, showLoyaltyDialog) }),
                Binder<Item, UiSubstitution>(R.id.type_shopping_cart_substitution,
                                             R.layout.shopping_cart_list_substitution,
                                             { view -> SubstitutionView(view, onSubstitutionClicked) }),
                Binder<Item, DatabindingMixedDelegateItem>(
                        R.layout.shopping_cart_animations,
                        R.layout.shopping_cart_animations,
                        { view -> DatabindingViewHolderDelegate(view) }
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

    private var deferredScrollTo: String? = null

    fun setData(shoppingCart: UiCart,
                universes: List<UiUniverse>,
                uiBenefit: UiCartBenefits?,
                animations: ShoppingCartAnimationsViewModel?) {
        processList(shoppingCart, universes, view.context, uiBenefit, animations).let { list ->
            cartAdapter.apply {
                val diff = DiffUtil.calculateDiff(DiffUtilCallback(getItems(), list))
                setItems(list, notifyChanges = false)
                diff.dispatchUpdatesTo(this)
            }
        }
        deferredScrollTo?.let { ean13 ->
            scrollToProduct(ean13)
            deferredScrollTo = null
        } ?: uiBenefit?.let { view.smoothScrollToPosition(0) }
    }

    fun scrollToProduct(ean13: String) {
        val indexOfProduct = cartAdapter.getItems().indexOfFirst { it is UiCartItem && it.cartItem.product.ean13 == ean13 }
        if (indexOfProduct > -1) {
            deferredScrollTo = null
            view.smoothScrollToPosition(indexOfProduct)
        } else {
            deferredScrollTo = ean13
        }
    }

}

internal fun processList(shoppingCart: UiCart,
                         universes: List<UiUniverse>,
                         context: Context,
                         uiBenefit: UiCartBenefits?,
                         animations: ShoppingCartAnimationsViewModel?): List<Item> {

    shoppingCart.items.partition { it.isAvailable }.let { (available, notAvailable) ->

        val universeById = universes.associateBy { it.id }
        val availableItems: Map<UiUniverse?, List<UiCartItem>> = available.groupBy {
            universeById[it.cartItem.product.universeId]
        }

        val result = mutableListOf<Item>()

        // Animations
        if (animations?.hasAnimations == true) {
            // Glue to make Databinding fit into MixedDelegate code
            result.add(DatabindingMixedDelegateItem(animations))
        }

        // Benefit
        uiBenefit?.let { result.add(it) }

        // Substitution
        shoppingCart.uiSubstitution?.let { result.add(it) }

        // Products per universe
        universes.forEach { universe ->
            availableItems[universe]?.let { universeItems ->
                result.add(Header(universe.name, context.computeAvailableHeaderLabel(universe.name, universeItems.size)))
                result.addAll(universeItems)
            }
        }

        // Products without universe
        availableItems[null]?.let {
            val otherTitle = context.getString(R.string.universe_unclassified)
            result.add(Header(otherTitle, context.computeAvailableHeaderLabel(otherTitle, it.size)))
            result.addAll(it)
        }

        with(notAvailable.size) {
            if (this > 0) {
                result.add(Header(HEADER_UNAVAILABLE_ID, context.computeUnavailableHeaderLabel(this)))
                result.addAll(notAvailable)
            }
        }
        return result
    }
}

private class DiffUtilCallback(private val oldItems: List<Item>,
                               private val newItems: List<Item>) : DiffUtil.Callback() {

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        val oldItem = oldItems[oldItemPosition]
        val newItem = newItems[newItemPosition]

        return when {
            oldItem is Header && newItem is Header -> oldItem.id == newItem.id
            oldItem is UiSubstitution && newItem is UiSubstitution -> true
            oldItem is UiCartItem && newItem is UiCartItem -> oldItem.id == newItem.id
            oldItem is UiCartBenefits && newItem is UiCartBenefits -> true
            oldItem is DatabindingMixedDelegateItem && newItem is DatabindingMixedDelegateItem -> true
            else -> false
        }
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int) = oldItems[oldItemPosition] == newItems[newItemPosition]

    // Fake value to force redraw instead of rebind (including view recycling)
    override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int) = Any()

    override fun getOldListSize() = oldItems.size

    override fun getNewListSize() = newItems.size
}

/* ********************* */
/*      Substitution     */
/* ********************* */

class SubstitutionView(override val view: View,
                       private val onUpdateRequested: () -> Unit) : ViewHolderDelegate<UiSubstitution> {

    private val labelView = view.findViewById<TextView>(R.id.shopping_cart_list_substitution_label)
    private val updateButton = view.findViewById<Button>(R.id.shopping_cart_list_substitution_update_button)

    override fun bindItem(item: UiSubstitution) {
        if (item.isAccepted) {
            labelView.text = view.context.getString(R.string.shopping_cart_list_accepts_substitution, item.substitutableCount)
        } else {
            labelView.text = view.context.getString(R.string.shopping_cart_list_refuses_substitution)
        }
        updateButton.setOnClickListener {
            onUpdateRequested()
        }
    }

}

/* ***************** */
/*      Benefits     */
/* ***************** */

class BenefitsView(override val view: View,
                   showLoyaltyDialog: () -> Unit) : ViewHolderDelegate<UiCartBenefits> {

    private val loyaltyCardView = view.findViewById<View>(R.id.cart_benefit_loyalty_card) // .apply { setOnClickListener { showLoyaltyDialog() } }  TODO later
    private val priceLoyaltyCardView = loyaltyCardView.findViewById<TextView>(R.id.cart_benefit_loyalty_card_price)
    private val discountView = view.findViewById<View>(R.id.cart_benefit_discount).apply { isEnabled = false }
    private val priceDiscountView = discountView.findViewById<TextView>(R.id.cart_benefit_discount_price)
    private val spacerView = view.findViewById<View>(R.id.cart_benefit_spacer)

    override fun bindItem(item: UiCartBenefits) {
        item.totalLoyaltyCardBenefit?.let {
            priceLoyaltyCardView.text = it
            loyaltyCardView.show()
        } ?: loyaltyCardView.go()

        item.totalDiscount?.let {
            priceDiscountView.text = it
            discountView.show()
        } ?: discountView.go()

        if (item.userHasLoyaltyCard) {
            loyaltyCardView.apply {
                isEnabled = false
                // isClickable = false  TODO later
            }
            priceLoyaltyCardView.apply {
                drawableLeft = drawableLeft?.tint(context.getColorCompat(R.color.shopping_cart_benefit_loyalty))
                // setDrawableRight(null)  TODO later
            }
        } else {
            loyaltyCardView.apply {
                isEnabled = true
                // isClickable = true  TODO later
            }

            priceLoyaltyCardView.apply {
                drawableLeft = drawableLeft?.tint(context.getColorCompat(R.color.grey_shade))
                // setDrawableRight(R.drawable.ic_info_loyalty)  TODO later
            }
        }

        spacerView.apply { if (item.totalLoyaltyCardBenefit == null || item.totalDiscount == null) go() else show() }
    }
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
