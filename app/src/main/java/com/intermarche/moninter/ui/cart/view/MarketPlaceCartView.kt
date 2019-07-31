package com.intermarche.moninter.ui.cart.view



import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.cart.ShoppingCartAnimationsViewModel
import com.intermarche.moninter.ui.cart.UiCart
import com.intermarche.moninter.ui.cart.UiCartBenefits
import com.intermarche.moninter.ui.cart.UiCartItem
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.DatabindingMixedDelegateItem
import com.intermarche.moninter.ui.shared.widget.DatabindingViewHolderDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.utils.SwipeDismissCallbacks
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

class MarketPlaceCartView(private val view: RecyclerView,
                     modifyItemQuantity: (ShoppingCart.Item) -> Unit,
                     deleteItem: (ShoppingCart.Item) -> Unit,
                     showProductCategory: (ProductCategory) -> Unit,
                     replaceItem: (ShoppingCart.Item) -> Unit,
                     onSubstitutionClicked: () -> Unit,
                     addCommentClicked: (ShoppingCart.Item) -> Unit,
                     deleteUnavailableItems: () -> Unit) {

    private val cartAdapter by unsafeLazy {
        val itemViewCallbacks = object : CartItemView.Callbacks {
            override fun onAddCommentClick(item: ShoppingCart.Item) = addCommentClicked(item)
            override fun onQuantityClick(item: ShoppingCart.Item) = modifyItemQuantity(item)
            override fun onDeleteClick(item: ShoppingCart.Item) = deleteItem(item)
            override fun onReplaceClick(item: ShoppingCart.Item) = replaceItem(item)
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
                ) { view -> CartItemView(view, itemViewCallbacks) },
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

    fun hide() {
        view.hide(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }

    private var deferredScrollTo: String? = null

    fun setData(shoppingCart: UiCart,
                universes: List<ProductCategory>,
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


