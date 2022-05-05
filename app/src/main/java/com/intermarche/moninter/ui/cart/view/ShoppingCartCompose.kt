import androidx.compose.runtime.Composable
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.cart.CartUiState
import com.intermarche.moninter.ui.designsystem.organisms.DialogProductList
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource

@Composable
fun ShoppingCartScreen(
    state: CartUiState,
    footerAction: () -> Unit,
    onExceededItemsViewed: () -> Unit,
    onContinueWithoutServicePromo: () -> Unit,
    onUnavailableServicePromoItemsViewed: () -> Unit,
    onStockChangedViewed: () -> Unit
) {
    state.apply {
        com.intermarche.moninter.ui.cart.view.CartFooter(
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

        when {
            exceededItems != null -> ExceededItemsDialog(exceededItems, onExceededItemsViewed)
            stockChangedItems != null -> StockChangedDialog(stockChangedItems, onStockChangedViewed)
            unavailableServicePromoItems != null ->
                UnavailableServicePromoItemsDialog(
                    unavailableServicePromoItems,
                    onContinueWithoutServicePromo,
                    onUnavailableServicePromoItemsViewed
                )
        }
    }
}

@Composable
fun ExceededItemsDialog(
    exceededItems: List<ShoppingCart.Item>,
    dismiss: () -> Unit
) {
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

@Composable
fun UnavailableServicePromoItemsDialog(
    products: List<ShoppingCart.Item>,
    primaryAction: () -> Unit,
    cancel: () -> Unit
) {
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

@Composable
fun StockChangedDialog(
    products: List<ShoppingCart.Item>,
    dismiss: () -> Unit
) {
    DialogProductList(
        onDismissRequest = dismiss,
        title = quantityStringResource(R.plurals.stock_changed_dialog_title, products.size),
        message = quantityStringResource(R.plurals.stock_changed_dialog_message, products.size),
        products = products,
        primaryActionLabel = R.string.stock_changed_dialog_button
    )
}
