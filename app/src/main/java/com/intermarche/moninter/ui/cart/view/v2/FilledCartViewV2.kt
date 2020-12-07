package com.intermarche.moninter.ui.cart.view.v2

import android.content.Context
import android.view.View
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.cart.ShoppingCartBenefitsViewModel
import com.intermarche.moninter.ui.cart.UiCartItem
import com.intermarche.moninter.ui.cart.view.BaseFilledCartView
import com.intermarche.moninter.ui.cart.view.CartItemView
import com.intermarche.moninter.ui.cart.view.computeAvailableHeaderLabel
import com.intermarche.moninter.ui.cart.view.computeUnavailableHeaderLabel
import com.intermarche.moninter.ui.cart.view.generateGlobalBenefitsList
import com.intermarche.moninter.ui.cart.view.v2.FilledCartViewV2.CartHeader.OnClearCartListener
import com.intermarche.moninter.ui.cart.view.v2.ShoppingCartViewV2.SellerCartViewData
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.DatabindingMixedDelegateItem
import com.intermarche.moninter.ui.shared.widget.DatabindingViewHolderDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import kotlinx.android.synthetic.main.cart_header.view.*
import java.util.Locale

class FilledCartViewV2(private val view: RecyclerView,
                       modifyItemQuantity: (ShoppingCart.Item) -> Unit,
                       deleteItem: (ShoppingCart.Item) -> Unit,
                       showProductCategory: (ProductCategory) -> Unit,
                       replaceItem: (ShoppingCart.Item) -> Unit,
                       onSubstitutionClicked: () -> Unit,
                       addCommentClicked: (ShoppingCart.Item) -> Unit,
                       deleteUnavailableItems: () -> Unit,
                       onProductClicked: (Product) -> Unit,
                       private val onClearCart: (String) -> Unit) : BaseFilledCartView(view,
                                                                                       modifyItemQuantity,
                                                                                       deleteItem,
                                                                                       showProductCategory,
                                                                                       replaceItem,
                                                                                       onSubstitutionClicked,
                                                                                       addCommentClicked,
                                                                                       deleteUnavailableItems,
                                                                                       onProductClicked) {

    private val cartAdapter by unsafeLazy {
        ArrayAdapter(MixedDelegate(
                Binder(R.id.type_shopping_cart_item,
                       R.layout.shopping_cart_list_item
                ) { view -> CartItemView(view, getItemCallbacks(), ITM) },
                Binder(R.id.type_shopping_cart_header,
                       R.layout.shopping_cart_list_header) {
                    HeaderView(it, getHeaderCallbacks())
                },
                Binder(R.id.type_shopping_cart_header_v2,
                       R.layout.cart_header
                ) { view -> CartHeader(view, getDeleteCallbacks()) },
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

    override fun getCartItem(position: Int): Item {
        return cartAdapter.getItem(position)
    }

    override fun getCartItems(): List<Item> {
        return cartAdapter.getItems()
    }

    override fun removeCartItem(position: Int) {
        cartAdapter.removeItemAt(position)
    }


    fun getDeleteCallbacks(): OnClearCartListener {
        return object : OnClearCartListener {
            override fun onClearCart(sellerId: String) {
                onClearCart.invoke(sellerId)
            }

        }
    }


    fun setData(cartViewData: List<SellerCartViewData>) {
        processList(view.context, cartViewData).let { list ->
            cartAdapter.apply {
                val diff = DiffUtil.calculateDiff(DiffUtilCallback(getItems(), list))
                setItems(list, notifyChanges = false)
                diff.dispatchUpdatesTo(this)
            }
        }
        scrollToProduct()

    }

    private fun processList(context: Context, shoppingCartDatas: List<SellerCartViewData>): List<Item> {

        val result = mutableListOf<Item>()


        shoppingCartDatas.forEachIndexed { index, data ->


            if (data.uiShoppingCart.items.isEmpty()) {
                return@forEachIndexed
            }

            data.uiShoppingCart.items.partition { it.isAvailable }.let { (available, notAvailable) ->

                // Animations
                if (data.animations?.hasAnimations == true) {
                    // Glue to make Databinding fit into MixedDelegate code
                    result.add(DatabindingMixedDelegateItem(data.animations))
                }

                val title = context.resources.getString(R.string.op_cart_header_title_prefix) + " " + data.sellerName

                result.add(CartHeaderData(data.sellerId, title, shoppingCartDatas.size, index + 1, data.uiShoppingCart.items.size, data.uiShoppingCart.totalPrice))

                val universeById = data.universes.associateBy { it.id }
                val availableItems: Map<ProductCategory?, List<UiCartItem>> = available.groupBy {
                    universeById[it.cartItem.product.universeId]
                }


                // Benefit
                data.uiBenefit?.let {
                    val globalBenefitsList = generateGlobalBenefitsList(it, context)
                    result.add(DatabindingMixedDelegateItem(ShoppingCartBenefitsViewModel(globalBenefitsList)))
                }

                // Substitution
                data.uiShoppingCart.uiSubstitution?.let {
                    if (it.containsAvailableItems) {
                        result.add(it)
                    }
                }

                // Products per universe
                data.universes.forEach { universe ->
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
                        result.add(Header(id = HEADER_UNAVAILABLE_ID, text = context.computeUnavailableHeaderLabel(this), productCategory = null, isAvailable = false, actionLabel = context.getString(R.string.delete_all), eventLabel = notAvailable.map { it.id }.joinToString("::")))
                        result.addAll(notAvailable)
                    }
                }

            }
        }
        return result
    }

    class CartHeaderData(val sellerId: String, val title: String, val totalCartsNumber: Int, val cartNumber: Int, val productCount: Int, val price: Double) : MixedDelegate.Item {
        override val viewType: Int
            get() = R.id.type_shopping_cart_header_v2
    }

    class CartHeader(override val view: View, val onClearCartListener: OnClearCartListener) : ViewHolderDelegate<CartHeaderData> {

        override fun bindItem(item: CartHeaderData) {
            setTitle(item.title)
            setPrice(item.price)
            setCartNumber(item.cartNumber, item.totalCartsNumber)
            setTotalProducts(item.productCount)

            val headerOptionMenuView = view.cart_header_option_menu

            val headerMenu = PopupMenu(headerOptionMenuView.context, headerOptionMenuView).apply {
                setOnMenuItemClickListener { menuItem ->
                    when (menuItem?.itemId) {

                        R.id.empty_shop_cart -> {
                            onClearCartListener.onClearCart(item.sellerId)
                            true
                        }
                        else -> false
                    }
                }
                inflate(R.menu.cart_header_more_menu)
            }

            headerOptionMenuView.setOnClickListener {
                headerMenu.show()
            }
        }

        fun setTitle(title: String) {
            view.cart_header_title.text = title
        }

        private fun setPrice(price: Double) {
            view.cart_header_price.text = PriceFormatter.format(Locale.getDefault(), currency, price)
        }

        private fun setCartNumber(position: Int, totalCarts: Int) {
            if (totalCarts == 1) {
                view.cart_header_cart_number.go()
            } else {
                view.cart_header_cart_number.show()
                view.cart_header_cart_number.text = view.context.resources.getString(R.string.op_cart_header_cart_number) + "$position/$totalCarts"
            }
        }

        private fun setTotalProducts(products: Int) {
            view.cart_header_size.text = view.context.resources.getString(R.string.op_cart_header_product_number) + products
        }


        interface OnClearCartListener {
            fun onClearCart(sellerId: String)
        }

    }
}



