package com.intermarche.moninter.ui.account.management.discount

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.conifer500
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey900
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.white
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource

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
            VisitLoyaltyMessage(visitData),
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.padding(vertical = 16.dp, horizontal = 16.dp)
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
fun VisitLoyaltyMessage(visitInfo: VisitDiscountUIData): AnnotatedString {
    return if (FeatureFlippingConfig.isWordingAvantagesCarteEnabled()) {
        LoyaltyMessageV2(visitInfo)
    } else {
        LoyaltyMessageLegacy(visitInfo)
    }
}

@Composable
fun LoyaltyMessageV2(visitInfo: VisitDiscountUIData): AnnotatedString {
    val visitsRemaining = visitInfo.remainingVisitStore
    val textBrandBold =
        stringResource(R.string.advantages_v2_explanation_benefit_brands, visitInfo.maxVisitBonus)
    var remainingVisitsBold: String? = null

    val baseString = when {
        (visitsRemaining <= 0) -> {
            stringResource(R.string.advantages_v2_explanation_benefit_achieved)
        }
        (visitsRemaining == 1) -> {
            stringResource(R.string.advantages_v2_explanation_benefit_before)
        }
        else -> {
            val offsetVisit = visitsRemaining - 1
            remainingVisitsBold = quantityStringResource(
                R.plurals.advantages_v2_explanation_remaining_visits_nb,
                offsetVisit,
                offsetVisit
            )
            stringResource(
                R.string.advantages_v2_explanation_generic,
                quantityStringResource(
                    R.plurals.advantages_v2_explanation_remaining_visits_formatter,
                    offsetVisit,
                    quantityStringResource(
                        R.plurals.advantages_v2_explanation_remaining_visits,
                        offsetVisit,
                        offsetVisit
                    ),
                    remainingVisitsBold
                ),
                stringResource(R.string.advantages_v2_explanation_benefit_goal)
            )
        }
    }
    val finalString = stringResource(
        R.string.advantages_v2_explanation_generic,
        baseString,
        stringResource(
            R.string.advantages_v2_explanation_generic,
            textBrandBold,
            stringResource(R.string.advantages_v2_explanation_benefit_brand_suffix)
        )
    )
    return buildAnnotatedString {
        val style = SpanStyle(
            color = conifer500,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Bold
        )
        append(finalString)
        remainingVisitsBold?.let {
            val indexVisit = finalString.indexOf(it)
            if (indexVisit != -1) {
                addStyle(
                    style,
                    start = indexVisit,
                    end = indexVisit + it.length
                )
            }
        }
        val indexOnline = finalString.indexOf(textBrandBold)
        if (indexOnline != -1) {
            addStyle(
                style,
                start = indexOnline,
                end = indexOnline + textBrandBold.length
            )
        }
    }
}

@Composable
fun LoyaltyMessageLegacy(visitInfo: VisitDiscountUIData): AnnotatedString {
    val textOnline = quantityStringResource(
        R.plurals.advantages_discount_visit_online,
        visitInfo.remainingOrderOnline,
        visitInfo.remainingOrderOnline
    )

    val textStore = quantityStringResource(
        R.plurals.advantages_discount_visit_store,
        visitInfo.remainingVisitStore,
        visitInfo.remainingVisitStore
    )

    val textBonus = stringResource(
        R.string.advantages_discount_visit_bonus,
        visitInfo.maxVisitBonus
    )

    val fullText = when {
        (visitInfo.currentVisits == 0) -> {
            stringResource(
                id = R.string.advantages_discount_visit_zero,
                textOnline,
                textStore,
                textBonus
            )
        }
        (visitInfo.currentVisits > 0 && visitInfo.currentVisits < visitInfo.maxVisit) -> {
            stringResource(
                id = R.string.advantages_discount_visit_regular,
                textOnline,
                textStore,
                textBonus
            )
        }
        else -> {
            stringResource(
                id = R.string.advantages_discount_visit_full,
                textBonus
            )
        }
    }

    return buildAnnotatedString {
        val style = SpanStyle(
            color = conifer500,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Bold
        )
        append(fullText)
        val indexOnline = fullText.indexOf(textOnline)
        if (indexOnline != -1) {
            addStyle(
                style,
                start = indexOnline,
                end = indexOnline + textOnline.length
            )
        }
        val indexStore = fullText.indexOf(textStore)
        if (indexStore != -1) {
            addStyle(
                style,
                start = indexStore,
                end = indexStore + textStore.length
            )
        }
        val indexBonus = fullText.indexOf(textBonus)
        if (indexBonus != -1) {
            addStyle(
                style,
                start = indexBonus,
                end = indexBonus + textBonus.length
            )
        }
    }
}

@Composable
fun CreateMonthDiscountTile(discountTile: VisitDiscountInfosUIData) {
    val colorInside = if (discountTile.activated) ItmColors.white else ItmColors.grey200
    val colorOutside = if (discountTile.activated) ItmColors.conifer500 else ItmColors.white

    Box(
        modifier = Modifier
            .width(80.dp)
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
                painter = painterResource(id = R.drawable.ic_cart_advantages),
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

@Composable
fun HomeLoyaltyVisitCounter(uiData: VisitDiscountUIData, clickListener: () -> Unit) {
    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { clickListener.invoke() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                painter = painterResource(R.drawable.ic_cadis),
                contentDescription = null,
                tint = grey900,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Text(
                    stringArrayResource(R.array.loyalty_advantages_title)[uiData.month],
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    VisitLoyaltyMessage(uiData),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun HomeLoyaltyNoCard(clickListener: () -> Unit) {
    Card(
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
    ) {
        Box(modifier = Modifier.clickable { clickListener.invoke() }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(conifer500)
                    .padding(top = 12.dp, bottom = 12.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.img_kiwi_home),
                    contentDescription = null,
                    modifier = Modifier.height(32.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                color = white,
                                fontFamily = opensansFont,
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append(stringResource(id = R.string.home_no_loyalty_desc_bold))
                        }
                        withStyle(
                            style = SpanStyle(
                                color = white,
                                fontFamily = opensansFont,
                                fontWeight = FontWeight.Normal
                            )
                        ) {
                            append(" ")
                            append(stringResource(id = R.string.home_no_loyalty_desc_regular))
                        }
                    }
                )
            }
        }
    }
}
