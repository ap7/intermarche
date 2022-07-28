package com.intermarche.moninter.ui.designsystem.organisms

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.molecules.InfoHeader
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialogCustomContent
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.toNullableAnnotatedString
import com.intermarche.moninter.ui.product.productcell.CellProductForDialogs

@Composable
fun DialogProductList(
    onDismissRequest: () -> Unit,
    titleString: String? = null,
    @StringRes titleRes: Int? = null,
    titleAnnotatedString: AnnotatedString? = null,
    titleResData: LabelHolder? = null,
    messageString: String? = null,
    @StringRes messageRes: Int? = null,
    messageAnnotatedString: AnnotatedString? = null,
    messageResData: LabelHolder? = null,
    products: List<ShoppingCart.Item>,
    primaryActionLabelString: String? = null,
    @StringRes primaryActionLabelRes: Int? = null,
    primaryActionLabelAnnotatedString: AnnotatedString? = null,
    primaryActionLabelResData: LabelHolder? = null,
    primaryAction: (() -> Unit) = onDismissRequest,
    secondaryActionLabelString: String? = null,
    @StringRes secondaryActionLabelRes: Int? = null,
    secondaryActionLabelAnnotatedString: AnnotatedString? = null,
    secondaryActionLabelResData: LabelHolder? = null,
    secondaryAction: (() -> Unit)? = null,
) {
    ItmDialogCustomContent(
        onDismissRequest = onDismissRequest,
        titleString = titleString,
        titleRes = titleRes,
        titleAnnotatedString = titleAnnotatedString,
        titleResData = titleResData,
        primaryActionLabelString = primaryActionLabelString,
        primaryActionLabelRes = primaryActionLabelRes,
        primaryActionLabelAnnotatedString = primaryActionLabelAnnotatedString,
        primaryActionLabelResData = primaryActionLabelResData,
        primaryAction = primaryAction,
        secondaryActionLabelString = secondaryActionLabelString,
        secondaryActionLabelRes = secondaryActionLabelRes,
        secondaryActionLabelAnnotatedString = secondaryActionLabelAnnotatedString,
        secondaryActionLabelResData = secondaryActionLabelResData,
        secondaryAction = secondaryAction,
        horizontalPadding = 16.dp
    ) {
        DialogContentProductList(
            message = toNullableAnnotatedString(
                messageString, messageRes, messageAnnotatedString, messageResData
            ),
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
    message: AnnotatedString?,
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
        message?.let { InfoHeader(labelAnnotatedString = it) }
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
