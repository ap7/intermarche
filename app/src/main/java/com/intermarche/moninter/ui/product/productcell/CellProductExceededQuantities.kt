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
import com.intermarche.moninter.core.formatQuantity
import com.intermarche.moninter.domain.product.Product
import java.util.Locale

@Composable
fun CellProductExceededQuantities(product: Product) {
    CellProductExceededQuantities(
        product.toCellProductModelV2(
            cartRendering = CellProductCartRendering.QUANTITY_ERROR,
            quantityLabel = product.formatQuantity(product.quantityIncrement, Locale.getDefault()),
            quantity = product.quantityIncrement,
            strikeThroughPrice = null
        )
    )
}

@Composable
fun CellProductExceededQuantities(model: CellProductModelV2) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .background(color = Color.White)
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(vertical = 8.dp, horizontal = 16.dp)
    ) {
        ProductImage(
            imageUrl = model.imageUrl,
            size = 64.dp
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Description(
                brand = model.brand,
                label = model.label,
                conditioning = model.conditioning,
                isAvailable = true
            )
            Spacer(modifier = Modifier.weight(1f).defaultMinSize(minHeight = 8.dp))
            QuantityOrdered(
                quantityLabel = model.quantityLabel,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}
