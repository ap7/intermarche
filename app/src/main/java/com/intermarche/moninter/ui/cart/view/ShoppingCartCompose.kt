package com.intermarche.moninter.ui.cart.exceededitems

import androidx.compose.runtime.Composable
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.cart.CartUiState
import com.intermarche.moninter.ui.cart.view.CartFooter
import com.intermarche.moninter.ui.shared.composable.DialogProductList
import com.intermarche.moninter.ui.shared.composable.quantityStringResource

@Composable
fun ShoppingCartScreen(
    state: CartUiState,
    footerAction: () -> Unit,
    onExceededItemsViewed: () -> Unit,
    onContinueWithoutServicePromo: () -> Unit,
    onUnavailableServicePromoItemsViewed: () -> Unit
) {
    state.apply {
        CartFooter(
            price = totalPrice,
            cartsCount = cartsCount,
            productCount = totalProductsCount,
            savings = savings,
            actionLabel = footerActionLabel,
            isLoading = loading,
            enabled = true,
            onClick = footerAction,
            showNewLayout = showNewLayout
        )

        ExceededItemsDialog(state.exceededItems, onExceededItemsViewed)
        UnavailableServicePromoItemsDialog(
            state.unavailableServicePromoItems,
            onContinueWithoutServicePromo,
            onUnavailableServicePromoItemsViewed
        )
    }
}

@Composable
fun ExceededItemsDialog(
    exceededItems: List<Product>,
    dismiss: () -> Unit
) {
    if (exceededItems.isNotEmpty()) {
        DialogProductList(
            onDismissRequest = dismiss,
            title = quantityStringResource(
                R.plurals.exceededitems_products_count,
                exceededItems.size,
                exceededItems.size
            ),
            message = quantityStringResource(R.plurals.exceededitems_message, exceededItems.size),
            products = exceededItems,
            primaryActionLabel = R.string.understood
        )
    }
}

@Composable
fun UnavailableServicePromoItemsDialog(
    products: List<Product>,
    primaryAction: () -> Unit,
    cancel: () -> Unit
) {
    if (products.isNotEmpty()) {
        DialogProductList(
            onDismissRequest = cancel,
            title = R.string.shopping_cart_unavailable_service_promo_title,
            message = quantityStringResource(
                R.plurals.shopping_cart_unavailable_service_promo_message,
                products.size
            ),
            products = products,
            primaryActionLabel = quantityStringResource(
                R.plurals.shopping_cart_unavailable_service_promo_cta,
                products.size
            ),
            primaryAction = primaryAction,
            secondaryActionLabel = R.string.shopping_cart_unavailable_service_promo_cancel,
            secondaryAction = cancel
        )
    }
}
