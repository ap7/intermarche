@file:OptIn(ExperimentalTextApi::class)

package com.intermarche.moninter.ui.product.productcell

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.ExperimentalTextApi
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.utils.highLightPromotionBackground

@Composable
fun CellPrice(
    priceModel: ProductPriceModel,
    cellRenderingMode: CellProductCartRendering,
) {
    val isCartRendering = cellRenderingMode == CellProductCartRendering.CART
    Column(
        modifier = Modifier,
        horizontalAlignment = Alignment.End,
    ) {
        MainPriceText(
            isHighlighted = priceModel.isPriceHighlighted,
            priceText = priceModel.price,
            cellRenderingMode = cellRenderingMode,
        )
        priceModel.strikeThroughPrice?.let {
            Text(
                text = stringResource(R.string.old_price_prefix, it),
                style = if (isCartRendering) oldPriceCart else oldPrice,
            )
        }

        priceModel.pricePerUnit?.let {
            Text(
                text = it,
                style = priceByUnit,
            )
        }
    }
}

@Composable
private fun MainPriceText(
    isHighlighted: Boolean,
    priceText: String,
    cellRenderingMode: CellProductCartRendering,
) {
    val isCartRendering = cellRenderingMode == CellProductCartRendering.CART
    val modifier = if (isHighlighted) {
        Modifier.highLightPromotionBackground(ItmColors.benefitColor)
    } else {
        Modifier
    }

    Text(
        priceText,
        modifier = modifier,
        style = if (isCartRendering) priceCart else price,
    )
}
