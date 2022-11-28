package com.intermarche.moninter.ui.account.loyalty

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont

@Composable
fun VisitLoyaltyItem(selected: Boolean, index: Int) {
    if (selected) {
        Surface(
            shape = RoundedCornerShape(50),
            color = ItmColors.loyaltyColor,
            modifier = Modifier
                .width(43.dp)
                .height(43.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(4.dp, 0.dp)
            ) {
                Text(
                    text = "$index.",
                    color = ItmColors.white,
                    fontFamily = intermarcheFont,
                    fontWeight = FontWeight.Bold
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_cadis),
                    contentDescription = "",
                    colorFilter = ColorFilter.tint(
                        ItmColors.white,
                        BlendMode.SrcAtop
                    ),
                    modifier = Modifier
                        .width(27.dp)
                        .height(27.dp)
                )
            }
        }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(4.dp, 0.dp)
        ) {
            Text(
                text = "$index.",
                color = ItmColors.defaultTextColor,
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Bold
            )
            Image(
                painter = painterResource(id = R.drawable.ic_cadis),
                contentDescription = "",
                colorFilter = ColorFilter.tint(
                    ItmColors.defaultTextColor,
                    BlendMode.SrcAtop
                ),
                modifier = Modifier
                    .width(27.dp)
                    .height(27.dp)
            )
        }
    }
}

@Composable
fun VisitLoyaltyCounter(visitInProgress: Int, totalVisitToBonus: Int) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically

    ) {
        items(totalVisitToBonus) { index ->
            VisitLoyaltyItem(selected = index < visitInProgress, index = index + 1)
        }
    }
}

@ExperimentalMaterialApi
@Composable
fun LoyaltyInfo(
    viewModel: LoyaltyInfoViewModel,
    onClickDiscount: () -> Unit,
    onLowBudgetClicked: () -> Unit
) {
    val visitInProgress = viewModel.nbVisits.observeAsState()
    val discount = viewModel.loyaltyDiscountPercent.observeAsState()
    val numberVisitToBonus = viewModel.numberVisitToBonus.observeAsState()
    val isOnError = viewModel.isLoyaltyInfoOnError.observeAsState()

    val visitInProgressValue = visitInProgress.value
    val numberVisitToBonusValue = numberVisitToBonus.value
    val discountValue = discount.value
    val isOnErrorValue = isOnError.value ?: false
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (visitInProgressValue != null && numberVisitToBonusValue != null && !isOnErrorValue) {
            Text(
                text = MonInterApplication.getStringI18N(
                    R.string.home_loyltiy_title_optim_fid,
                    MonInterApplication.getCurrentMonthLabel().lowercase()
                ),
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Bold
            )
            VisitLoyaltyCounter(
                visitInProgress = visitInProgressValue,
                totalVisitToBonus = numberVisitToBonusValue
            )
            Text(
                text = getLoyaltyMessageByVisitRemaining(
                    if (numberVisitToBonusValue - visitInProgressValue < 0) 0 else {
                        numberVisitToBonusValue - visitInProgressValue
                    },
                    color = ItmColors.loyaltyColor
                )
            )
        }
        if (discountValue != null) {
            DiscountLoyalty(discount = discountValue, onClick = onClickDiscount)
        }
        ItmDivider()
        Text(
            text = MonInterApplication.getStringI18N(R.string.loylty_low_budget_title_optim_fid),
            fontFamily = intermarcheFont,
            fontWeight = FontWeight.Bold
        )
        Image(
            painter = painterResource(id = R.drawable.bg_low_budget_loyalty),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .aspectRatio(1.9F)
                .clickable {
                    onLowBudgetClicked()
                },
            contentDescription = "",
            contentScale = ContentScale.Crop
        )
    }
}

@ExperimentalMaterialApi
@Composable
fun DiscountLoyalty(discount: Int, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier
            .fillMaxWidth(),
        elevation = 0.dp,
        onClick = onClick
    ) {
        ConstraintLayout(Modifier.fillMaxWidth().wrapContentHeight()) {
            val (row, image) = createRefs()
            Image(
                painter = painterResource(id = R.drawable.bg_craft_texture),
                contentDescription = "",
                modifier = Modifier.constrainAs(image) {
                    top.linkTo(row.top)
                    end.linkTo(row.end)
                    start.linkTo(row.start)
                    bottom.linkTo(row.bottom)
                },
                contentScale = ContentScale.FillWidth
            )
            Row(
                modifier = Modifier
                    .constrainAs(row) {
                        parent
                    }
                    .padding(16.dp)
            ) {
                Row(modifier = Modifier.align(Alignment.CenterVertically)) {
                    Text(
                        text = "$discount%",
                        fontFamily = intermarcheFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 55.sp,
                        color = ItmColors.defaultTextColor
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.loyalty_discounts_description),
                        fontFamily = intermarcheFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = ItmColors.defaultTextColor,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = stringResource(id = R.string.loyalty_discounts_contents_optim_fid),
                        color = ItmColors.defaultTextColor,
                        fontSize = 13.sp
                    )
                    Text(
                        text = stringResource(
                            id = R.string.loyalty_discounts_contents_optim_fid_desc
                        ),
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Normal,
                        color = ItmColors.defaultTextColor,
                        fontSize = 10.sp,
                        fontStyle = FontStyle.Italic
                    )
                    Text(
                        text = stringResource(id = R.string.loyalty_visits_show_more),
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Bold,
                        color = ItmColors.defaultTextColor,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(top = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun getLoyaltyMessageByVisitRemaining(remainingVisit: Int, color: Color): AnnotatedString {
    return when (remainingVisit) {
        0 -> {
            val text = stringResource(id = R.string.home_loyalty_desc_bravo_optim_fid_compose)
            buildAnnotatedString {
                append(text)
                addStyle(
                    SpanStyle(
                        color = color,
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Bold
                    ),
                    start = 8,
                    end = 54
                )
            }
        }
        1 -> {
            val text =
                stringResource(R.string.home_loyalty_desc_remaining_one_visit_optim_fid_compose)
            buildAnnotatedString {
                append(text)
                addStyle(
                    SpanStyle(
                        color = color,
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Bold
                    ),
                    start = 14,
                    end = 78
                )
            }
        }
        else -> {
            val text = stringResource(
                R.string.home_loyalty_desc_remaining_more_then_one_visit_optim_fid_compose,
                remainingVisit
            )
            buildAnnotatedString {
                append(text)
                addStyle(
                    SpanStyle(
                        color = color,
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Bold
                    ),
                    start = 0,
                    end = 27
                )
            }
        }
    }
}

@ExperimentalMaterialApi
@Composable
@Preview
fun DiscountLoyaltyPreview() {
    DiscountLoyalty(10) {}
}
