@file:OptIn(ExperimentalTextApi::class)

package com.intermarche.moninter.ui.product.productcell

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont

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
        Modifier.drawBehind {
            drawRect(
                color = ItmColors.benefitColor,
                topLeft = Offset(0F, size.height / 2),
                size = Size(size.width, size.height / 2)
            )
        }
    } else Modifier

    Text(
        priceText,
        modifier = modifier,
        style = price
    )
}

@Composable
fun CartPrice(
    priceModel: ProductPriceModel
) {
    val redItmCart = ItmColors.primary

    Column(
        modifier = Modifier,
        horizontalAlignment = Alignment.End
    ) {
        priceModel.strikeThroughPrice?.let {
            Text(
                buildAnnotatedString {
                    append(it)
                    addStyle(
                        SpanStyle(
                            textDecoration = TextDecoration.LineThrough,
                            fontSize = 12.sp,
                            fontFamily = intermarcheFont,
                            fontWeight = FontWeight.Bold
                        ),
                        0,
                        it.length
                    )
                }
            )
        }

        val colorPrice = if (priceModel.hasBenefit) redItmCart else ItmColors.defaultTextColor
        Text(
            text = priceModel.price,
            fontSize = 18.sp,
            color = colorPrice,
            fontFamily = intermarcheFont,
            fontWeight = FontWeight.Bold
        )

        priceModel.pricePerUnit?.let {
            Text(
                text = it,
                fontSize = 10.sp,
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Normal
            )
        }
    }
}
