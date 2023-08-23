package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.organisms.DialogContentProductList
import com.intermarche.moninter.ui.designsystem.organisms.DialogProductList
import com.intermarche.moninter.ui.product.productcell.previewProduct1
import com.intermarche.moninter.ui.product.productcell.previewProduct2

private fun buildItem(product: Product) = ShoppingCart.Item(
    product = product,
    quantityIncrementCount = 1,
    acceptsSubstitution = false,
    isSynced = false,
    price = 0.0,
)

@Composable
@Preview
fun PresentDialogProductList() {
    val dialog1Visible = remember { mutableStateOf(false) }

    val dismiss = { dialog1Visible.value = false }

    MonInterTheme {
        if (dialog1Visible.value) {
            DialogProductList(
                onDismissRequest = dismiss,
                products = listOf(
                    buildItem(previewProduct1.copy(isAvailableInStore = false)),
                    buildItem(previewProduct2.copy(isAvailableInStore = false)),
                ),

                titleString = "Lorem ipsum",
                messageString = "dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod " +
                    "tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua.",
                primaryActionLabelString = "OK",
                primaryAction = dismiss,
                secondaryActionLabelString = "Cancel",
                secondaryAction = dismiss,
            )
        }
        Column(Modifier.padding(16.dp)) {
            ItmFilledButton(
                labelString = "Choix sur liste de produits",
                onClick = { dialog1Visible.value = true },
            )
        }
    }
}

@Composable
@Preview
private fun DialogContentProductListPreview() {
    MonInterTheme {
        DialogContentProductList(
            message = AnnotatedString("Lorem ipsum"),
            products = listOf(
                buildItem(previewProduct1.copy(isAvailableInStore = false)),
                buildItem(previewProduct2.copy(isAvailableInStore = false)),
            ),
        )
    }
}
