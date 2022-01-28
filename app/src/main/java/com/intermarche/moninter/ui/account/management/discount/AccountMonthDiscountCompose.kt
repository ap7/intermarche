package com.intermarche.moninter.ui.account.management.discount

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.composable.ItmColors
import com.intermarche.moninter.ui.shared.composable.intermarcheFont
import com.intermarche.moninter.ui.shared.composable.opensansFont

@Suppress("LongMethod")
@Composable
fun CreateMonthDiscount(visitData: VisitDiscountUIData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.blueGrey)
    ) {
        Text(
            stringArrayResource(R.array.loyalty_advantages_title)[visitData.month],
            fontSize = 18.sp,
            fontFamily = intermarcheFont,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp)
        )
        Text(
            buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        fontSize = 12.sp,
                        color = ItmColors.conifer500,
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(
                        stringResource(
                            id = R.string.loyalty_text_advantages_month_highlight,
                            visitData.maxVisit.toString(),
                            visitData.maxVisitBonus.toString()
                        )
                    )
                }
                append(" ")
                withStyle(
                    style = SpanStyle(
                        fontSize = 12.sp,
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Normal
                    )
                ) {
                    append(stringResource(id = R.string.loyalty_text_advantages_month_regular))
                }
            },
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.padding(vertical = 16.dp, horizontal = 24.dp)
            ) {
                LazyRow(modifier = Modifier.height(48.dp)) {
                    itemsIndexed(visitData.listVisits) { index, item ->
                        CreateMonthDiscountTile(item)
                        if (index < visitData.listVisits.lastIndex) {
                            Divider(
                                color = ItmColors.blueGrey,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreateMonthDiscountTile(discountTile: VisitDiscountInfosUIData) {
    val colorInside = if (discountTile.activated) ItmColors.white else ItmColors.grey200
    val colorOutside = if (discountTile.activated) ItmColors.conifer500 else ItmColors.white

    Box(
        modifier = Modifier
            .background(colorOutside)
            .fillMaxHeight()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .width(80.dp)
                .fillMaxHeight()
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_cadis),
                contentDescription = "",
                tint = colorInside
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            fontSize = 24.sp,
                            color = colorInside,
                            fontFamily = intermarcheFont,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(discountTile.discountAmount.toString())
                    }
                    withStyle(
                        style = SpanStyle(
                            fontSize = 16.sp,
                            color = colorInside,
                            fontFamily = intermarcheFont,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append("%")
                    }
                }
            )
        }
    }
}
