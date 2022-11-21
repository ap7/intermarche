package com.intermarche.moninter.ui.product.productcell

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.GoodDealBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.freeUnits
import com.intermarche.moninter.domain.product.paidUnits
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.utils.fixedTextUnit
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale

fun formatBenefitValue(isAmount: Boolean, value: Double): String {
    return if (isAmount) PriceFormatter.format(
        locale = countryLocale,
        currency = currency,
        price = value,
        round = true
    ) else "${value.toInt()}%"
}

@Composable
fun BenefitCard(benefit: Benefit, modifier: Modifier = Modifier) {
    when (benefit) {
        is CurrentlyBenefit,
        is GoodDealBenefit -> {
        }
        is ImmediateReduction -> {
            val value = benefit.value ?: benefit.amount
            BenefitTwoPart(
                modifier = modifier,
                textRight = stringResource(R.string.benefit_immediate_reduction_text),
                textLeft = formatBenefitValue(benefit.type == BenefitType.AMOUNT, value),
                backgroundColor = ItmColors.yellow500,
                textColor = ItmColors.grey900
            )
        }
        is LoyaltyCardBenefit -> {
            val value = benefit.value ?: benefit.amount
            BenefitTwoPart(
                modifier = modifier,
                textRight = quantityStringResource(
                    R.plurals.benefit_loyalty_card_text_wrapped,
                    benefit.amount.toInt()
                ),
                textLeft = formatBenefitValue(benefit.type == BenefitType.AMOUNT, value),
                backgroundColor = ItmColors.conifer500,
                textColor = ItmColors.white
            )
        }
        is BundleDiscount -> {
            when (benefit.type) {
                BundleDiscount.Type.UNIT -> {
                    BenefitTwoPart(
                        modifier = modifier,
                        textRight = quantityStringResource(
                            R.plurals.benefit_bundle_discount_unit_left,
                            benefit.freeUnits
                        ),
                        textLeft = "${benefit.paidUnits}+${benefit.freeUnits}"
                    )
                }
                else -> {
                    val value = benefit.value ?: benefit.amount

                    BenefitTwoPart(
                        modifier = modifier,
                        textLeft = "-${
                        formatBenefitValue(
                            isAmount = benefit.type == BundleDiscount.Type.AMOUNT,
                            value = value
                        )
                        }",
                        textRight = stringResource(
                            R.string.benefit_bundle_discount_text_right,
                            benefit.bundleSize
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun BenefitTwoPart(
    modifier: Modifier = Modifier,
    textRight: String,
    textLeft: String,
    backgroundColor: Color = ItmColors.yellow500,
    textColor: Color = ItmColors.grey900
) {
    Row(
        modifier = modifier
            .width(NEW_IMAGE_SIZE)
            .wrapContentHeight()
            .defaultMinSize(minHeight = 40.dp)
            .background(shape = RoundedCornerShape(8.dp), color = backgroundColor)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            modifier = Modifier.weight(1F, false),
            maxLines = 2,
            text = textLeft,
            style = riBc19,
            color = textColor,
            textAlign = TextAlign.End
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = textRight,
            style = riBc12,
            color = textColor,
            textAlign = TextAlign.Start,
            maxLines = 2,
            onTextLayout = { it ->
                // redraw here!
                Log.e("Anis", " onTextLayout  $it")
            }
        )
    }
}

@Composable
fun BenefitCardOld(benefit: Benefit) {
    when (benefit) {
        is CurrentlyBenefit,
        is GoodDealBenefit ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .background(color = ItmColors.shadeWhite75, shape = RoundedCornerShape(4.dp))
                    .height(40.dp)
                    .padding(4.dp)
            ) {
                Text(
                    stringResource(R.string.benefit_currently_text_right_no_html),
                    color = ItmColors.red500,
                    fontSize = 12.fixedTextUnit(),
                    fontFamily = intermarcheFont,
                    fontWeight = FontWeight.Bold
                )
            }
        is ImmediateReduction -> {
            BenefitTwoPartsOld(
                backgroundColor = ItmColors.red500,
                leftText = percentageOrAmountLeftText(
                    isAmount = benefit.type == BenefitType.AMOUNT,
                    value = benefit.value ?: benefit.amount
                ),
                rightText = AnnotatedString(
                    stringResource(R.string.benefit_immediate_reduction_text)
                ),
                leftTextWidth = 36.dp
            )
        }
        is LoyaltyCardBenefit -> {
            BenefitTwoPartsOld(
                backgroundColor = ItmColors.conifer500,
                leftText = percentageOrAmountLeftText(
                    isAmount = benefit.type == BenefitType.AMOUNT,
                    value = benefit.value ?: benefit.amount
                ),
                rightText = AnnotatedString(
                    quantityStringResource(
                        R.plurals.benefit_loyalty_card_text,
                        benefit.amount.toInt()
                    )
                ),
                leftTextWidth = 29.dp
            )
        }
        is BundleDiscount -> when (benefit.type) {
            BundleDiscount.Type.UNIT ->
                BenefitTwoPartsOld(
                    backgroundColor = ItmColors.purple500,
                    leftText = buildAnnotatedString {
                        withStyle(SpanStyle(fontSize = 17.fixedTextUnit())) {
                            append(benefit.paidUnits.toString())
                            append("+")
                            withStyle(SpanStyle(color = ItmColors.yellow500)) {
                                append(benefit.freeUnits.toString())
                            }
                        }
                    },
                    rightText = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontSize = 12.fixedTextUnit(),
                                color = ItmColors.yellow500
                            )
                        ) {
                            append(
                                quantityStringResource(
                                    R.plurals.benefit_bundle_discount_unit_left,
                                    benefit.freeUnits
                                )
                            )
                        }
                    },
                    leftTextWidth = 48.dp
                )
            else -> BenefitTwoPartsOld(
                backgroundColor = ItmColors.purple500,
                leftText = percentageOrAmountLeftText(
                    isAmount = benefit.type == BundleDiscount.Type.AMOUNT,
                    value = benefit.value ?: benefit.amount,
                    prefix = "-"
                ),
                rightText = buildAnnotatedString {
                    withStyle(SpanStyle(fontSize = 11.fixedTextUnit())) {
                        append(stringResource(id = R.string.benefit_bundle_discount_right1))
                        withStyle(SpanStyle(color = ItmColors.yellow500)) {
                            append(benefit.bundleSize.toString())
                            append(stringResource(id = R.string.benefit_bundle_discount_right2))
                        }
                    }
                },
                leftTextWidth = 42.dp
            )
        }
    }
}

@Composable
private fun BenefitTwoPartsOld(
    backgroundColor: Color,
    leftText: AnnotatedString,
    rightText: AnnotatedString,
    leftTextWidth: Dp
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = spacedBy(2.dp),
        modifier = Modifier
            .background(color = backgroundColor, shape = RoundedCornerShape(4.dp))
            .height(40.dp)
            .width(96.dp)
            .padding(horizontal = 2.dp)
    ) {
        Text(
            leftText,
            fontSize = 13.fixedTextUnit(),
            lineHeight = 15.fixedTextUnit(),
            fontFamily = intermarcheFont,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = ItmColors.white,
            modifier = Modifier
                .width(leftTextWidth)
        )
        Text(
            rightText,
            fontSize = 10.fixedTextUnit(),
            fontFamily = intermarcheFont,
            fontWeight = FontWeight.Bold,
            color = ItmColors.white,
            lineHeight = 12.fixedTextUnit(),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun percentageOrAmountLeftText(
    isAmount: Boolean,
    value: Double,
    prefix: String? = null
): AnnotatedString {
    return buildAnnotatedString {
        withStyle(SpanStyle(fontSize = if (isAmount) 12.fixedTextUnit() else 17.fixedTextUnit())) {
            prefix?.let { append(prefix) }
            append(
                if (isAmount) PriceFormatter.format(
                    locale = countryLocale,
                    currency = currency,
                    price = value,
                    round = true
                ) else "${value.toInt()}%"
            )
        }
    }
}
