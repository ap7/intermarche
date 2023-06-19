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
    priceModel: ProductPriceModel
) {
    Column(
        modifier = Modifier,
        horizontalAlignment = Alignment.End
    ) {
        MainPriceText(isHighlighted = priceModel.isPriceHighlighted, priceText = priceModel.price)
        priceModel.strikeThroughPrice?.let {
            Text(
                text = stringResource(R.string.old_price_prefix, it),
                style = oldPrice
            )
        }

        priceModel.pricePerUnit?.let {
            Text(
                text = it,
                style = priceByUnit
            )
        }
    }
}

@Composable
private fun MainPriceText(isHighlighted: Boolean, priceText: String) {
    val modifier = if (isHighlighted) {
        Modifier.highLightPromotionBackground(ItmColors.benefitColor)
    } else Modifier

    Text(
        priceText,
        modifier = modifier,
        style = price
    )
}
