package com.intermarche.moninter.ui.product.productcell

import androidx.compose.foundation.layout.Column
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont

@Composable
fun Price(
    priceModel: ProductPriceModel
) {
    val redItmCart = ItmColors.red500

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

        val colorPrice = if (priceModel.hasBenefit) redItmCart else ItmColors.grey900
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
