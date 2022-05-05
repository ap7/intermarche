package com.intermarche.moninter.ui.designsystem.organisms

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.molecules.InfoHeader
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialogCustomContent
import com.intermarche.moninter.ui.designsystem.utils.toNullableAnnotatedString
import com.intermarche.moninter.ui.product.productcell.CellProductForDialogs

@Composable
fun DialogProductList(
    onDismissRequest: () -> Unit,
    title: Any? = null,
    message: Any? = null,
    products: List<ShoppingCart.Item>,
    primaryActionLabel: Any? = R.string.ok,
    primaryAction: (() -> Unit)? = onDismissRequest,
    secondaryActionLabel: Any? = null,
    secondaryAction: (() -> Unit)? = null,
) {
    ItmDialogCustomContent(
        onDismissRequest = onDismissRequest,
        title = title,
        primaryActionLabel = primaryActionLabel,
        primaryAction = primaryAction,
        secondaryActionLabel = secondaryActionLabel,
        secondaryAction = secondaryAction,
        horizontalPadding = 16.dp
    ) {
        DialogContentProductList(
            message = message,
            products = products
        )
    }
}

// 164 =
// other dialog element height : 104dp
// + dialog top and bottom margin : ~60dp
private const val OtherComponentsHeightDp = 164

@Composable
internal fun DialogContentProductList(
    message: Any?,
    products: List<ShoppingCart.Item>
) {
    Column(
        modifier = Modifier.heightIn(
            0.dp,
            // Limit height of this view, to give space for Dialog's buttons en margins.
            // available height (no status or navigation bar)
            LocalConfiguration.current.screenHeightDp.minus(OtherComponentsHeightDp).dp
        )
    ) {
        toNullableAnnotatedString(message)?.let { InfoHeader(it) }
        LazyColumn {
            itemsIndexed(products) { index, product ->
                CellProductForDialogs(product)
                if (index < products.lastIndex) {
                    Divider(color = ItmColors.shadeBlack14)
                }
            }
        }
    }
}
