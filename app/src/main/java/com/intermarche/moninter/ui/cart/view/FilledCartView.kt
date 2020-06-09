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
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.cart.BenefitItemView
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.CARD_BENEFIT
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.COLLECTOR
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.DISCOUNT
import com.intermarche.moninter.ui.cart.ShoppingCartAnimationsViewModel
import com.intermarche.moninter.ui.cart.ShoppingCartBenefitsViewModel
import com.intermarche.moninter.ui.cart.UiCart
import com.intermarche.moninter.ui.cart.UiCartBenefits
import com.intermarche.moninter.ui.cart.UiCartItem
import com.intermarche.moninter.ui.cart.UiSubstitution
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.DatabindingMixedDelegateItem
import com.intermarche.moninter.ui.shared.widget.DatabindingViewHolderDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.SwipeDismissCallbacks
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.GATagTextView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

class FilledCartView(private val view: RecyclerView,
                     modifyItemQuantity: (ShoppingCart.Item) -> Unit,
                     deleteItem: (ShoppingCart.Item) -> Unit,
                     showProductCategory: (ProductCategory) -> Unit,
                     replaceItem: (ShoppingCart.Item) -> Unit,
                     onSubstitutionClicked: () -> Unit,
                     addCommentClicked: (ShoppingCart.Item) -> Unit,
                     deleteUnavailableItems: () -> Unit,
                     onProductClicked: (Product) -> Unit,
                     val typeCart: CartType) {

    private val cartAdapter by unsafeLazy {
        val itemViewCallbacks = object : CartItemView.Callbacks {
            override fun onAddCommentClick(item: ShoppingCart.Item) = addCommentClicked(item)
            override fun onQuantityClick(item: ShoppingCart.Item) = modifyItemQuantity(item)
            override fun onDeleteClick(item: ShoppingCart.Item) = deleteItem(item)
            override fun onReplaceClick(item: ShoppingCart.Item) = replaceItem(item)
            override fun onProductClick(item: ShoppingCart.Item) = onProductClicked(item.product)
        }
        val headerViewCallback = object : HeaderView.Callbacks {
            override fun deleteAllUnavailableItems() {
                deleteUnavailableItems()
            }

            override fun onShowProductCategory(productCategory: ProductCategory) {
                showProductCategory(productCategory)
            }

        }
        ArrayAdapter(MixedDelegate(
                Binder(R.id.type_shopping_cart_item,
                       R.layout.shopping_cart_list_item
                ) { view -> CartItemView(view, itemViewCallbacks, typeCart) },
                Binder(R.id.type_shopping_cart_header,
                       R.layout.shopping_cart_list_header) {
                    HeaderView(it, headerViewCallback)
                },
                Binder(R.id.type_shopping_cart_substitution,
                       R.layout.shopping_cart_list_substitution
                ) { view -> SubstitutionView(view, onSubstitutionClicked) },
                Binder<Item, DatabindingMixedDelegateItem>(
                        R.layout.shopping_cart_benefits_recycler_layout,
                        R.layout.shopping_cart_benefits_recycler_layout
                ) { view -> DatabindingViewHolderDelegate(view) },
                Binder<Item, DatabindingMixedDelegateItem>(
                        R.layout.shopping_cart_animations,
                        R.layout.shopping_cart_animations
                ) { view -> DatabindingViewHolderDelegate(view) }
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

    var firstScrolled = true

    fun hide() {
        view.go()
    }

    fun show() {
        view.show(animated = true)
    }

    private var deferredScrollTo: String? = null

    fun setData(shoppingCart: UiCart,
                universes: List<ProductCategory>,
                uiBenefit: UiCartBenefits?,
                animations: ShoppingCartAnimationsViewModel?) {
        processList(shoppingCart, universes, view.context, uiBenefit, animations, typeCart).let { list ->
            val needScrollTop = animations?.hasAnimations ?: false && firstScrolled
            cartAdapter.apply {
                val diff = DiffUtil.calculateDiff(DiffUtilCallback(getItems(), list))
                setItems(list, notifyChanges = false)
                diff.dispatchUpdatesTo(this)
                if (needScrollTop) {
                    view.scrollToPosition(0)
                    firstScrolled = false
                }
            }
        }
        deferredScrollTo?.let { ean13 ->
            scrollToProduct(ean13)
            deferredScrollTo = null
        }
    }

    fun scrollToProduct(ean13: String) {
        val indexOfProduct = cartAdapter.getItems().indexOfFirst { it is UiCartItem && it.cartItem.product.idProduit == ean13 }
        if (indexOfProduct > -1) {
            deferredScrollTo = null
            view.smoothScrollToPosition(indexOfProduct)
        } else {
            deferredScrollTo = ean13
        }
    }

}

internal fun processList(shoppingCart: UiCart,
                         universes: List<ProductCategory>,
                         context: Context,
                         uiBenefit: UiCartBenefits?,
                         animations: ShoppingCartAnimationsViewModel?,
                         typeCart: CartType): List<Item> {

    shoppingCart.items.partition { it.isAvailable }.let { (available, notAvailable) ->

        val universeById = universes.associateBy { it.id }
        val availableItems: Map<ProductCategory?, List<UiCartItem>> = available.groupBy {
            universeById[it.cartItem.product.universeId]
        }

        val result = mutableListOf<Item>()

        // Animations
        if (typeCart == ITM) {
            if (animations?.hasAnimations == true) {
                // Glue to make Databinding fit into MixedDelegate code
                result.add(DatabindingMixedDelegateItem(animations))
            }
        }

        // Benefit
        if (typeCart == ITM) {

            uiBenefit?.let {
                val globalBenefitsList = generateGlobalBenefitsList(it, context)
                result.add(DatabindingMixedDelegateItem(ShoppingCartBenefitsViewModel(globalBenefitsList)))
            }
        } else {
            uiBenefit?.let {
                val globalBenefitsList = generateGlobalBenefitsList(it, context, true)
                result.add(DatabindingMixedDelegateItem(ShoppingCartBenefitsViewModel(globalBenefitsList)))
            }
        }

        // Substitution
        if (typeCart == ITM) {
            shoppingCart.uiSubstitution?.let {
                if (it.containsAvailableItems) {
                    result.add(it)
                }
            }
        }

        // Products per universe
        universes.forEach { universe ->
            availableItems[universe]?.let { universeItems ->
                result.add(Header(id = universe.name, text = context.computeAvailableHeaderLabel(universe.name, universeItems.size), productCategory = universe, isAvailable = true, actionLabel = context.getString(R.string.go_to_rayon)))
                result.addAll(universeItems)
            }
        }

        // Products without universe
        availableItems[null]?.let {
            val otherTitle = context.getString(R.string.universe_unclassified)
            result.add(Header(id = otherTitle, text = context.computeAvailableHeaderLabel(otherTitle, it.size), productCategory = null, isAvailable = true, actionLabel = ""))
            result.addAll(it)
        }

        with(notAvailable.size) {
            if (this > 0) {
                result.add(Header(id = HEADER_UNAVAILABLE_ID, text = context.computeUnavailableHeaderLabel(this), productCategory = null, isAvailable = false, actionLabel = context.getString(R.string.delete_all), eventLabel = notAvailable.map { it.id }.joinToString("::")))
                result.addAll(notAvailable)
            }
        }
        return result
    }
}

fun generateGlobalBenefitsList(uiCartBenefits: UiCartBenefits, context: Context, onlyWallet: Boolean = false): List<BenefitItemView> {
    val benefitsList: MutableList<BenefitItemView> = mutableListOf()

    if (!onlyWallet) {
        benefitsList.add(BenefitItemView(CARD_BENEFIT, uiCartBenefits.totalLoyaltyCardBenefit,
                                         context.getString(R.string.shopping_cart_benefit_loyalty_text),
                                         R.drawable.ic_cart_loyalty,
                                         isCardEnabled = uiCartBenefits.userHasLoyaltyCard))
    }
    benefitsList.add(BenefitItemView(DISCOUNT, uiCartBenefits.totalDiscount,
                                     context.getString(R.string.shopping_cart_benefit_discount_text),
                                     R.drawable.ic_cart_wallet))
    uiCartBenefits.collectors.map {
        benefitsList.add(BenefitItemView(COLLECTOR, it.collectorNumber.toString(), it.collectorLibelle, collectorPictoUrl = it.collectorPictoUrl))
    }
    return benefitsList
}

class DiffUtilCallback(private val oldItems: List<Item>,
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
        if (!item.hasASubstitutableItem) {
            updateButton.hide()
            labelView.wording = view.context.getString(R.string.shopping_cart_list_not_availble_substitution)
        } else {
            if (item.isAvailable) {
                labelView.wording = view.context.getString(R.string.shopping_cart_list_accepts_substitution, item.numberOfChosenItems)
            } else {
                labelView.wording = view.context.getString(R.string.shopping_cart_list_refuses_substitution)
            }
            updateButton.show()
            updateButton.setOnClickListener {
                onUpdateRequested()
            }
        }
    }
}


/* ***************** */
/*       Header      */
/* ***************** */

internal fun Context.computeAvailableHeaderLabel(universe: String, count: Int) = getString(R.string.shopping_cart_list_header_available, universe, count)

internal fun Context.computeUnavailableHeaderLabel(count: Int) = getString(R.string.shopping_cart_list_header_unavailable, count)

data class Header(val id: String,
                  val productCategory: ProductCategory?,
                  val text: CharSequence,
                  val isAvailable: Boolean,
                  val actionLabel: String?,
                  var eventLabel: String? = null) : Item {
    override val viewType = R.id.type_shopping_cart_header
}

class HeaderView(override val view: View, val callbacks: Callbacks?) : ViewHolderDelegate<Header> {
    private val labelHeader = view.findViewById<TextView>(R.id.label_header)
    private val action = view.findViewById<GATagTextView>(R.id.action_header)
    override fun bindItem(item: Header) {
        labelHeader.wording = item.text
        action.wording = item.actionLabel
        action.eventLabel = item.eventLabel
        if (!item.isAvailable) {
            action.eventName = action?.context?.getString(R.string.interaction_cart_delete_all_unavailable_products)
            action.setOnClickListener {
                callbacks?.deleteAllUnavailableItems()
            }
        } else {
            item.productCategory?.let { productCategory ->
                action.setOnClickListener {
                    callbacks?.onShowProductCategory(productCategory)
                }
            } ?: action.go()
        }


    }

    interface Callbacks {
        fun onShowProductCategory(productCategory: ProductCategory)
        fun deleteAllUnavailableItems()
    }
}

private const val HEADER_UNAVAILABLE_ID = "x-unavailable_products"
