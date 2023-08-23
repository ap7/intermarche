package com.intermarche.moninter.ui.shared.views.benefitsrecap

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes

@Composable
fun BenefitsRecap(
    benefits: List<BenefitUiState>,
    onClickFidelityIncentive: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (benefits.size == 1) {
        BenefitItem(
            state = benefits.first(),
            onClick = onClickFidelityIncentive,
            modifier = modifier,
        )
    } else if (benefits.size == 2) {
        Row(
            modifier = modifier,
            horizontalArrangement = spacedBy(16.dp),
        ) {
            benefits.forEach {
                BenefitItem(
                    state = it,
                    onClick = onClickFidelityIncentive,
                    modifier = Modifier.weight(weight = 1f, fill = true),
                )
            }
        }
    } else {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).then(modifier),
            horizontalArrangement = spacedBy(16.dp),
        ) {
            benefits.forEach {
                BenefitItem(
                    state = it,
                    onClick = onClickFidelityIncentive,
                    modifier = Modifier.requiredWidthIn(min = 136.dp),
                )
            }
        }
    }
}

@Composable
fun BenefitItem(
    state: BenefitUiState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val onClickFidInfo = onClick.takeUnless { state.enabled }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .background(ItmColors.grey50)
            .border(width = 1.dp, color = ItmColors.outline).let { currentModifier ->
                onClick?.let {
                    currentModifier.clickable(enabled = state.clickable) { onClick() }
                } ?: currentModifier
            }
            .padding(4.dp),
    ) {
        Row(
            horizontalArrangement = spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val iconModifier = Modifier.size(24.dp)
            state.iconUrl?.let { iconUrl ->
                LoadImage(imageUrl = iconUrl, modifier = iconModifier)
            } ?: state.iconRes?.let { iconRes ->
                Icon(
                    painterResource(iconRes),
                    null,
                    tint = if (state.enabled) state.color else ItmColors.grey400,
                    modifier = iconModifier,
                )
            }

            TextTitle2(
                labelString = state.value,
                color = if (state.enabled) state.color else ItmColors.grey400,
            )

            onClickFidInfo?.let {
                Icon(
                    painterResource(id = R.drawable.ic_info),
                    null,
                    tint = ItmColors.primary,
                    modifier = Modifier
                        .size(16.dp),
                )
            }
        }
        TextContentSR(
            labelResData = state.label,
            color = if (state.enabled) ItmColors.defaultTextColor else ItmColors.grey400,
        )
    }
}

@Preview
@Composable
fun PreviewBenefitsRecap() {
    MonInterTheme {
        Column() {
            BenefitsRecap(
                benefits = listOf(
                    BenefitUiState(
                        iconRes = R.drawable.ic_cart_wallet,
                        color = ItmColors.loyaltyColor,
                        value = "34 €",
                        label = stringRes(R.string.shopping_cart_benefit_discount_text),
                        enabled = true,
                    ),
                ),
                modifier = Modifier.fillMaxWidth().padding(8.dp),
            )

            BenefitsRecap(
                benefits = listOf(
                    BenefitUiState(
                        iconRes = R.drawable.ic_cart_loyalty,
                        color = ItmColors.loyaltyColor,
                        value = "34 €",
                        label = stringRes(R.string.shopping_cart_benefit_loyalty_text),
                        enabled = false,
                    ),
                    BenefitUiState(
                        iconRes = R.drawable.ic_cart_wallet,
                        color = ItmColors.primary,
                        value = "34 €",
                        label = stringRes(R.string.shopping_cart_benefit_discount_text),
                        enabled = true,
                    ),
                ),
                modifier = Modifier.fillMaxWidth().padding(8.dp),
            )

            BenefitsRecap(
                benefits = listOf(
                    BenefitUiState(
                        iconRes = R.drawable.ic_cart_loyalty,
                        color = ItmColors.loyaltyColor,
                        value = "34 €",
                        label = stringRes(R.string.shopping_cart_benefit_loyalty_text),
                        enabled = false,
                    ),
                    BenefitUiState(
                        iconRes = R.drawable.ic_cart_wallet,
                        color = ItmColors.primary,
                        value = "34 €",
                        label = stringRes(R.string.shopping_cart_benefit_discount_text),
                        enabled = true,
                    ),

                    BenefitUiState(
                        iconRes = R.drawable.ic_cart_loyalty,
                        color = ItmColors.defaultTextColor,
                        value = "+2",
                        label = LabelHolder.StringData("vignette"),
                        enabled = true,
                    ),
                    BenefitUiState(
                        color = ItmColors.defaultTextColor,
                        value = "+3",
                        label = LabelHolder.StringData("vignette"),
                        enabled = true,
                    ),
                ),
                modifier = Modifier.fillMaxWidth().padding(8.dp),
            )
        }
    }
}
