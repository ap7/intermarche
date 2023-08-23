package com.intermarche.moninter.ui.product.productcell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

// -X% sur le 2eme (LotVirtuel PourCenTage)
val benefitLvPct = BundleDiscount(
    type = BundleDiscount.Type.PERCENTAGE,
    value = 88.0,
    amount = 0.23,
    bundleSize = 8,
    maxAllowedCount = 99,
    expirationDate = null, // 2050 ....
    flashSale = null,
    startDate = null, // 2016 ...
)

// -X€ sur le 2eme
val benefitLvDevise = BundleDiscount(
    type = BundleDiscount.Type.AMOUNT,
    value = 8.88,
    amount = 8.88,
    bundleSize = 3,
    maxAllowedCount = 99,
    expirationDate = null, // 2050 ....
    flashSale = null,
    startDate = null, // 2016 ...
)

// - lot 2+1 LotVirtuelsUnite
val benefitLvUnite = BundleDiscount(
    type = BundleDiscount.Type.UNIT,
    value = null,
    amount = 1.0,
    bundleSize = 3,
    maxAllowedCount = 99,
    expirationDate = null, // 2050 ....
    flashSale = null,
    startDate = null, // 2016 ...
)

// - RI € RemiseImmediate
val benefitRiDevise = ImmediateReduction(
    type = BenefitType.AMOUNT,
    value = null,
    amount = 8.88,
    maxAllowedCount = 99,
    expirationDate = null, // 2050 ....
)

// - RI % Remise Immediate PourCenTage
val benefitRIPct = ImmediateReduction(
    type = BenefitType.PERCENTAGE,
    value = 88.8,
    amount = 8.88,
    maxAllowedCount = 99,
    expirationDate = null, // 2050 ....
)

// - en ce moment
val benefitNow = CurrentlyBenefit(
    maxAllowedCount = 99,
    expirationDate = null, // 2050 ....
)

// - AC %
val benefitAcPct = LoyaltyCardBenefit(
    type = BenefitType.PERCENTAGE,
    value = 88.8,
    amount = 0.154,
    maxAllowedCount = 99,
    expirationDate = null, // 2050 ....
)

// - AC €
val benefitAcDevice = LoyaltyCardBenefit(
    type = BenefitType.AMOUNT,
    value = null,
    amount = 8.88,
    maxAllowedCount = 99,
    expirationDate = null, // 2050 ....
)

@Composable
@Preview
fun PresentBenefits() {
    MonInterTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            listOf(
                benefitLvPct,
                benefitLvDevise,
                benefitLvUnite,
                benefitRIPct,
                benefitRiDevise,
                benefitNow,
                benefitAcPct,
                benefitAcDevice,
            ).forEach {
                BenefitCardOld(it)
            }
        }
    }
}

@Composable
@Preview(name = "Fragmented")
private fun PresentBenefitsV2Fragmented() {
    MonInterTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            listOf(
                benefitLvPct,
                benefitLvDevise,
                benefitLvUnite,
                benefitRIPct,
                benefitRiDevise,
                benefitNow,
                benefitAcPct,
                benefitAcDevice,
            ).forEach {
                BenefitCard(benefit = it, productQuantity = 1)
            }
        }
    }
}

@Composable
@Preview(name = "Compact")
private fun PresentBenefitsV2Compact() {
    MonInterTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            listOf(
                benefitLvPct,
                benefitLvDevise,
                benefitLvUnite,
                benefitRIPct,
                benefitRiDevise,
                benefitNow,
                benefitAcPct,
                benefitAcDevice,
            ).forEach {
                BenefitCard(benefit = it, isCartRendering = true, productQuantity = 1)
            }
        }
    }
}
