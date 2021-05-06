package com.intermarche.moninter.ui.cart.view

import android.content.Context
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.layout
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.cart.ShoppingCartAnimationsViewModel
import com.intermarche.moninter.ui.cart.ShoppingCartBenefitsViewModel
import com.intermarche.moninter.ui.cart.UiCart
import com.intermarche.moninter.ui.cart.UiCartBenefits
import com.intermarche.moninter.ui.cart.UiCartItem
import com.intermarche.moninter.ui.cart.view.BaseFilledCartView.Header
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.DatabindingMixedDelegateItem
import com.intermarche.moninter.ui.shared.widget.DatabindingViewHolderDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.widget.AlcoholBannerViewModel
import com.intermarche.moninter.utils.unsafeLazy

class FilledCartView(
        private val view: RecyclerView,
        modifyItemQuantity: (ShoppingCart.Item) -> Unit,
        deleteItem: (ShoppingCart.Item) -> Unit,
        showProductCategory: (ProductCategory) -> Unit,
        replaceItem: (ShoppingCart.Item) -> Unit,
        onSubstitutionClicked: () -> Unit,
        addCommentClicked: (ShoppingCart.Item) -> Unit,
        deleteUnavailableItems: () -> Unit,
        onProductClicked: (Product) -> Unit,
        val typeCart: CartType
) : BaseFilledCartView(view,
                       modifyItemQuantity,
                       deleteItem,
                       showProductCategory,
                       replaceItem,
                       onSubstitutionClicked,
                       addCommentClicked,
                       deleteUnavailableItems,
                       onProductClicked) {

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
                ) { view -> DatabindingViewHolderDelegate(view) },
                Binder<Item, DatabindingMixedDelegateItem>(
                        R.layout.alcohol_banner_layout,
                        R.layout.alcohol_banner_layout
                ) { view -> DatabindingViewHolderDelegate(view) }
        )).also { view.adapter = it }
    }

    override fun getCartItem(position: Int): Item {
        return cartAdapter.getItem(position)
    }

    override fun getCartItems(): List<Item> {
        return cartAdapter.getItems()
    }

    override fun removeCartItem(position: Int) {
        cartAdapter.removeItemAt(position)
    }

    fun setData(
            shoppingCart: UiCart,
            universes: List<ProductCategory>,
            uiBenefit: UiCartBenefits?,
            animations: ShoppingCartAnimationsViewModel?,
            isAlcoholPresent : Boolean = false
    ) {
        processList(shoppingCart, universes, view.context, uiBenefit, animations, typeCart, isAlcoholPresent).let { list ->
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
        scrollToProduct()
    }
}


internal fun processList(
        shoppingCart: UiCart,
        universes: List<ProductCategory>,
        context: Context,
        uiBenefit: UiCartBenefits?,
        animations: ShoppingCartAnimationsViewModel?,
        typeCart: CartType,
        isAlcoholPresent: Boolean = false
): List<Item> {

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
                result.add(Header(id = universe.name, text = context.computeAvailableHeaderLabel(universe.name, universeItems.size), productCategory = universe, isAvailable = true, actionLabel = context.getString(string.go_to_rayon)))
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
                result.add(Header(id = BaseFilledCartView.HEADER_UNAVAILABLE_ID, text = context.computeUnavailableHeaderLabel(this), productCategory = null, isAvailable = false, actionLabel = context.getString(string.delete_all), eventLabel = notAvailable.map { it.id }.joinToString("::")))
                result.addAll(notAvailable)
            }
        }

        if (isAlcoholPresent && FeatureFlippingConfig.isMlAlcoolEnabled()) {
            result.add(DatabindingMixedDelegateItem(AlcoholBannerViewModel(layout.alcohol_banner_layout)))
        }

        return result
    }
}

