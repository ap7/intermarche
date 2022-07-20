package com.intermarche.moninter.ui.cart

import androidx.annotation.DrawableRes
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel

data class ShoppingCartUiState(
    val dialogState: DialogUiState? = null,
    val exceededItems: List<ShoppingCart.Item>? = null,
    val unavailableServicePromoItems: List<ShoppingCart.Item>? = null,
    val stockChangedItems: List<ShoppingCart.Item>? = null,
    val emptyState: EmptyStateModel? = null,
    val totalProductsCount: Int = 0,
    val totalPrice: Double = 0.0,
    val savings: Double? = null,
    val cartsCount: Int = 0,
    val loading: Boolean = false,
    val footerActionLabel: Int = R.string.op_cart_footer_validate,
    val showNewLayout: Boolean = false,
    val carts: List<CartUiState> = emptyList(),
    val animationsViewModel: ShoppingCartAnimationsViewModel? = null,
    val isAlcoholPresent: Boolean = false,
    val eCommerceAvailable: Boolean = false,
    val isUserConnected: Boolean = false,
    val isRefreshing: Boolean = false,
    val tagScreenName: String? = null
)

data class CartUiState(
    val cartHeaderViewModel: CartHeaderViewModel,
    val uiBenefit: UiCartBenefits? = null,
    val userAcceptsGlobalSubstitution: Boolean? = null,
    val itemsByUniverse: List<Pair<ProductCategory, List<ShoppingCart.Item>>> = emptyList(),
    val unavailableItems: List<ShoppingCart.Item>? = null,
    val unavailableItemsExpanded: Boolean = false,
    val onClickExpandUnvailableItems: (Boolean) -> Unit
)

val uncategorized = ProductCategory(
    id = -1,
    name = "",
    imageUrl = null,
    productCount = 0,
    hasSubCategories = false
)

data class DialogUiState(
    val onDismissRequest: () -> Unit,
    val title: Any?,
    val message: Any,
    @DrawableRes val iconRes: Int? = null,
    val primaryActionLabel: Any = R.string.ok,
    val primaryAction: (() -> Unit) = onDismissRequest,
    val secondaryActionLabel: Any? = null,
    val secondaryAction: (() -> Unit)? = null,
)
