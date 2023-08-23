package com.intermarche.moninter.ui.product.productcell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.utils.ComposePackagePrivate
import com.intermarche.moninter.utils.PriceFormatter

@Composable
fun CellProductForDialogs(item: ShoppingCart.Item) {
    CellProductForDialogs(
        item.product.toCellProductUiState(
            cartRendering = CellProductCartRendering.NONE,
            quantityLabel = item.getQuantityLabel(),
            quantity = item.quantityIncrementCount,
            strikeThroughPrice = null,
            price = PriceFormatter.itmPriceFormat(price = item.price),
        ),
    )
}

@OptIn(ComposePackagePrivate::class)
@Composable
fun CellProductForDialogs(model: CellProductUiState) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .background(color = Color.White)
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(vertical = 8.dp, horizontal = 16.dp),
    ) {
        CartProductImage(
            imageUrl = model.imageUrl,
            size = 64.dp,
        )

        Column(
            modifier = Modifier.weight(1f),
        ) {
            Description(
                brand = model.brand,
                label = model.label,
                conditioning = model.conditioning,
                isAvailable = true,
            )
            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 8.dp),
            )
            QuantityOrdered(
                quantityLabel = model.quantityLabel,
                modifier = Modifier.align(Alignment.End),
            )
        }
    }
}
