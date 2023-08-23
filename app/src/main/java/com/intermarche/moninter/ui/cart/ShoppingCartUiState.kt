package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.checkout.delivery.CheckoutFooterUiState
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.shared.views.benefitsrecap.BenefitUiState

data class ShoppingCartUiState(
    val dialogState: DialogUIState? = null,
    val exceededItems: List<ShoppingCart.Item>? = null,
    val unavailableServicePromoItems: List<ShoppingCart.Item>? = null,
    val stockChangedItems: List<ShoppingCart.Item>? = null,
    val emptyState: EmptyStateModel? = null,
    val footerUiState: CheckoutFooterUiState = CheckoutFooterUiState(),
    val cartsCount: Int = 0,
    val carts: List<CartUiState> = emptyList(),
    val animationsViewModel: ShoppingCartAnimationsViewModel? = null,
    val isAlcoholPresent: Boolean = false,
    val eCommerceAvailable: Boolean = false,
    val isUserConnected: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMain: Boolean = false,
    val isRecommendationScreen: Boolean = false,
    val tagScreenName: String? = null,
)

data class CartUiState(
    val sellerId: String = "",
    val cartHeaderUiState: CartHeaderUiState = CartHeaderUiState(),
    val benefits: List<BenefitUiState>? = null,
    val userAcceptsGlobalSubstitution: Boolean? = null,
    val itemsByUniverse: List<Pair<ProductCategory, List<ShoppingCart.Item>>> = emptyList(),
    val unavailableItems: List<ShoppingCart.Item>? = null,
    val unavailableItemsExpanded: Boolean = false,
    val onClickExpandUnvailableItems: (Boolean, String) -> Unit,
)

val uncategorized = ProductCategory(
    id = -1,
    name = "",
    imageUrl = null,
    productCount = 0,
    hasSubCategories = false,
)

data class CartHeaderUiState(
    val sellerId: String = "",
    val sellerName: String = "",
    val price: String = "",
    val cartsIndex: LabelHolder? = null,
    val productsCount: Int = 0,
    val onClickClearCart: ((String, String?) -> Unit)? = null,
    val remainingAmountForFreeDelivery: MessageWithMoreInfoUiState? = null,
)

data class MessageWithMoreInfoUiState(
    val message: LabelHolder,
    val moreInfosTitle: LabelHolder,
    val moreInfosMessage: LabelHolder,
)
