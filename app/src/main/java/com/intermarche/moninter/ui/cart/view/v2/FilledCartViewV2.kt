package com.intermarche.moninter.ui.cart.view.v2

import android.content.Context
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.cart.ShoppingCartBenefitsViewModel
import com.intermarche.moninter.ui.cart.UiCartItem
import com.intermarche.moninter.ui.cart.UiSubstitution
import com.intermarche.moninter.ui.cart.view.BaseFilledCartView
import com.intermarche.moninter.ui.cart.view.CartItemView
import com.intermarche.moninter.ui.cart.view.computeAvailableHeaderLabel
import com.intermarche.moninter.ui.cart.view.computeUnavailableHeaderLabel
import com.intermarche.moninter.ui.cart.view.generateGlobalBenefitsList
import com.intermarche.moninter.ui.cart.view.v2.ShoppingCartViewV2.SellerCartViewData
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.DatabindingMixedDelegateItem
import com.intermarche.moninter.ui.shared.widget.DatabindingViewHolderDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.AlcoholBannerViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

class FilledCartViewV2(
    private val view: RecyclerView,
    modifyItemQuantity: (ShoppingCart.Item) -> Unit,
    deleteItem: (ShoppingCart.Item) -> Unit,
    showProductCategory: (ProductCategory) -> Unit,
    replaceItem: (ShoppingCart.Item) -> Unit,
    onSubstitutionClicked: () -> Unit,
    addCommentClicked: (ShoppingCart.Item) -> Unit,
    deleteUnavailableItems: () -> Unit,
    onProductClicked: (Product) -> Unit,
    private val onFidelityIncentiveClicked: () -> Unit,
    private val onClearCart: (String, String) -> Unit
) : BaseFilledCartView(
    view,
    modifyItemQuantity,
    deleteItem,
    showProductCategory,
    replaceItem,
    onSubstitutionClicked,
    addCommentClicked,
    deleteUnavailableItems,
    onProductClicked
) {

    private val cartAdapter by unsafeLazy {
        ArrayAdapter(
            MixedDelegate(
                Binder(
                    R.id.type_shopping_cart_item,
                    R.layout.shopping_cart_list_item
                ) { view -> CartItemView(view, getItemCallbacks(), ITM) },
                Binder(
                    R.id.type_shopping_cart_header,
                    R.layout.shopping_cart_list_header
                ) {
                    HeaderView(it, getHeaderCallbacks())
                },
                Binder<Item, DatabindingMixedDelegateItem>(
                    R.layout.cart_header,
                    R.layout.cart_header
                ) { view -> DatabindingViewHolderDelegate(view) },
                Binder<Item, DatabindingMixedDelegateItem>(
                    R.layout.alcohol_banner_layout,
                    R.layout.alcohol_banner_layout
                ) { view -> DatabindingViewHolderDelegate(view) },
                Binder(
                    R.id.type_shopping_cart_substitution,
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
            )
        ).also { view.adapter = it }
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

    fun setData(isAlcoholPresent: Boolean, cartViewData: List<SellerCartViewData>) {
        processList(view.context, isAlcoholPresent, cartViewData).let { list ->
            cartAdapter.apply {
                val diff = DiffUtil.calculateDiff(DiffUtilCallback(getItems(), list))
                setItems(list, notifyChanges = false)
                diff.dispatchUpdatesTo(this)
            }
        }
        scrollToProduct()
    }

    private fun processList(
        context: Context,
        isAlcoholPresent: Boolean,
        shoppingCartDatas: List<SellerCartViewData>
    ): List<Item> {

        val result = mutableListOf<Item>()

        shoppingCartDatas.forEachIndexed { index, data ->

            if (data.uiShoppingCart.items.isEmpty()) {
                return@forEachIndexed
            }

            data.uiShoppingCart.items.partition { it.isAvailable }
                .let { (available, notAvailable) ->

                    // Animations
                    if (data.animations?.hasAnimations == true) {
                        // Glue to make Databinding fit into MixedDelegate code
                        result.add(DatabindingMixedDelegateItem(data.animations))
                    }

                    result.add(
                        DatabindingMixedDelegateItem(
                            CartHeaderViewModel(
                                sellerId = data.sellerId,
                                sellerName = data.sellerName,
                                cartNumber = index + 1,
                                cartsCount = shoppingCartDatas.size,
                                productCount = data.uiShoppingCart.items.size,
                                price = data.uiShoppingCart.totalPrice,
                                clearCart = onClearCart
                            )
                        )
                    )

                    val universeById = data.universes.associateBy { it.id }
                    val availableItems: Map<ProductCategory?, List<UiCartItem>> =
                        available.groupBy {
                            universeById[it.cartItem.product.universeId]
                        }

                    // Benefit
                    data.uiBenefit?.let {
                        val globalBenefitsList = generateGlobalBenefitsList(it, context)
                        result.add(
                            DatabindingMixedDelegateItem(
                                ShoppingCartBenefitsViewModel(
                                    globalBenefitsList,
                                    onFidelityIncentiveClicked
                                )
                            )
                        )
                    }

                    // Substitution
                    if (data.sellerId == ITM_SELLER_ID) {
                        (data.uiShoppingCart.uiSubstitution as? UiSubstitution.UiSubstitutionV2)?.let {
                            result.add(it)
                        }
                    }

                    // Products per universe
                    data.universes.forEach { universe ->
                        availableItems[universe]?.let { universeItems ->
                            result.add(
                                Header(
                                    id = universe.name,
                                    text = context.computeAvailableHeaderLabel(
                                        universe.name,
                                        universeItems.size
                                    ),
                                    productCategory = universe,
                                    isAvailable = true,
                                    actionLabel = context.getString(string.go_to_rayon)
                                )
                            )
                            result.addAll(universeItems)
                        }
                    }

                    // Products without universe
                    availableItems[null]?.let {
                        val otherTitle = context.getString(R.string.universe_unclassified)
                        result.add(
                            Header(
                                id = otherTitle,
                                text = context.computeAvailableHeaderLabel(otherTitle, it.size),
                                productCategory = null,
                                isAvailable = true,
                                actionLabel = ""
                            )
                        )
                        result.addAll(it)
                    }

                    with(notAvailable.size) {
                        if (this > 0) {
                            result.add(
                                Header(
                                    id = HEADER_UNAVAILABLE_ID,
                                    text = context.computeUnavailableHeaderLabel(this),
                                    productCategory = null,
                                    isAvailable = false,
                                    actionLabel = context.getString(R.string.delete_all),
                                    eventLabel = notAvailable.map { it.id }.joinToString("::")
                                )
                            )
                            result.addAll(notAvailable)
                        }
                    }
                }
        }

        if (isAlcoholPresent && FeatureFlippingConfig.isMlAlcoolEnabled()) {
            result.add(DatabindingMixedDelegateItem(AlcoholBannerViewModel(R.layout.alcohol_banner_layout)))
        }
        return result
    }
}

class SubstitutionView(
    override val view: View,
    private val onUpdateRequested: () -> Unit
) : ViewHolderDelegate<UiSubstitution.UiSubstitutionV2> {

    private val labelView = view.findViewById<TextView>(R.id.shopping_cart_list_substitution_label)
    private val updateButton =
        view.findViewById<Button>(R.id.shopping_cart_list_substitution_update_button)

    override fun bindItem(item: UiSubstitution.UiSubstitutionV2) {
        if (item.userAcceptsGlobalSubstitution) {
            labelView.wording =
                view.context.getString(R.string.shopping_cart_list_accepts_substitution)
        } else {
            labelView.wording =
                view.context.getString(R.string.shopping_cart_list_refuses_substitution)
        }
        updateButton.show()
        updateButton.setOnClickListener {
            onUpdateRequested()
        }
    }
}
