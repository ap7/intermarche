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
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.cart.BenefitItemView
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.CARD_BENEFIT
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.COLLECTOR
import com.intermarche.moninter.ui.cart.BenefitItemView.BenefitType.DISCOUNT
import com.intermarche.moninter.ui.cart.UiCartBenefits
import com.intermarche.moninter.ui.cart.UiCartItem
import com.intermarche.moninter.ui.cart.UiSubstitution
import com.intermarche.moninter.ui.cart.view.BaseFilledCartView.HeaderView.Callbacks
import com.intermarche.moninter.ui.shared.widget.DatabindingMixedDelegateItem
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.SwipeDismissCallbacks
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.GATagTextView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show

abstract class BaseFilledCartView(private val view: RecyclerView,
                                  private val modifyItemQuantity: (ShoppingCart.Item) -> Unit,
                                  private val deleteItem: (ShoppingCart.Item) -> Unit,
                                  private val showProductCategory: (ProductCategory) -> Unit,
                                  private val replaceItem: (ShoppingCart.Item) -> Unit,
                                  private val onSubstitutionClicked: () -> Unit,
                                  private val addCommentClicked: (ShoppingCart.Item) -> Unit,
                                  private val deleteUnavailableItems: () -> Unit,
                                  private val onProductClicked: (Product) -> Unit) {

    companion object {
        const val HEADER_UNAVAILABLE_ID = "x-unavailable_products"
    }

    private var deferredScrollTo: String? = null

    var firstScrolled = true

    init {
        view.apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
            ItemTouchHelper(SwipeDismissCallbacks(
                    context = context,
                    isDismissable = { position -> getCartItem(position) is UiCartItem },
                    deleteItem = { position ->
                        deleteItem((getCartItem(position) as UiCartItem).cartItem)
                        removeCartItem(position)
                    }
            )).attachToRecyclerView(this)
        }
    }

    abstract fun getCartItem(position: Int): Item
    abstract fun getCartItems(): List<Item>
    abstract fun removeCartItem(position: Int)

    fun hide() {
        view.go()
    }

    fun show() {
        view.show(animated = true)
    }

    fun scrollToProduct() {
        deferredScrollTo?.let { ean13 ->
            scrollToProduct(ean13)
            deferredScrollTo = null
        }

    }

    internal fun scrollToProduct(ean13: String) {
        val indexOfProduct = getCartItems().indexOfFirst { it is UiCartItem && it.cartItem.product.idProduit == ean13 }
        if (indexOfProduct > -1) {
            deferredScrollTo = null
            view.smoothScrollToPosition(indexOfProduct)
        } else {
            deferredScrollTo = ean13
        }
    }

    fun getItemCallbacks(): CartItemView.Callbacks {
        return object : CartItemView.Callbacks {
            override fun onAddCommentClick(item: ShoppingCart.Item) = addCommentClicked(item)
            override fun onQuantityClick(item: ShoppingCart.Item) = modifyItemQuantity(item)
            override fun onDeleteClick(item: ShoppingCart.Item) = deleteItem(item)
            override fun onReplaceClick(item: ShoppingCart.Item) = replaceItem(item)
            override fun onProductClick(item: ShoppingCart.Item) = onProductClicked(item.product)
        }
    }

    fun getHeaderCallbacks(): Callbacks {
        return object : HeaderView.Callbacks {
            override fun deleteAllUnavailableItems() {
                deleteUnavailableItems()
            }

            override fun onShowProductCategory(productCategory: ProductCategory) {
                showProductCategory(productCategory)
            }

        }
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
}


fun Context.computeAvailableHeaderLabel(universe: String, count: Int) = getString(R.string.shopping_cart_list_header_available, universe, count)

fun Context.computeUnavailableHeaderLabel(count: Int) = getString(R.string.shopping_cart_list_header_unavailable, count)

fun generateGlobalBenefitsList(uiCartBenefits: UiCartBenefits, context: Context, onlyWallet: Boolean = false): List<BenefitItemView> {
    val benefitsList: MutableList<BenefitItemView> = mutableListOf()

    if (!onlyWallet && uiCartBenefits.totalLoyaltyCardBenefit != null) {
        benefitsList.add(BenefitItemView(CARD_BENEFIT, uiCartBenefits.totalLoyaltyCardBenefit,
                                         context.getString(string.shopping_cart_benefit_loyalty_text),
                                         drawable.ic_cart_loyalty,
                                         isCardEnabled = uiCartBenefits.userHasLoyaltyCard))
    }
    benefitsList.add(BenefitItemView(DISCOUNT, uiCartBenefits.totalDiscount,
                                     context.getString(string.shopping_cart_benefit_discount_text),
                                     drawable.ic_cart_wallet))
    uiCartBenefits.collectors.map {
        benefitsList.add(BenefitItemView(COLLECTOR, it.collectorNumber.toString(), it.collectorLibelle, collectorPictoUrl = it.collectorPictoUrl))
    }
    return benefitsList
}
