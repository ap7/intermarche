package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.shared.entities.DialogUIState

data class ShoppingCartUiState(
    val dialogState: DialogUIState? = null,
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
    val sellerId: String = "",
    val cartHeaderUiState: CartHeaderUiState = CartHeaderUiState(),
    val uiBenefit: UiCartBenefits? = null,
    val userAcceptsGlobalSubstitution: Boolean? = null,
    val itemsByUniverse: List<Pair<ProductCategory, List<ShoppingCart.Item>>> = emptyList(),
    val unavailableItems: List<ShoppingCart.Item>? = null,
    val unavailableItemsExpanded: Boolean = false,
    val onClickExpandUnvailableItems: (Boolean, String) -> Unit
)

val uncategorized = ProductCategory(
    id = -1,
    name = "",
    imageUrl = null,
    productCount = 0,
    hasSubCategories = false
)

data class CartHeaderUiState(
    val sellerId: String = "",
    val sellerName: String = "",
    val price: String = "",
    val cartsIndex: LabelHolder? = null,
    val productsCount: Int = 0,
    val onClickClearCart: ((String, String?) -> Unit)? = null,
    val remainingAmountForFreeDelivery: LabelHolder? = null,
    val onClickRemaingAmountForFreeDelivery: (() -> Unit)? = null

)
