package com.intermarche.moninter.ui.shared.views.benefitsrecap

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.utils.PriceFormatter

data class BenefitUiState(
    val iconUrl: String? = null,
    @DrawableRes val iconRes: Int? = null,
    val color: Color,
    val value: String,
    val label: LabelHolder,
    val enabled: Boolean,
    val clickable: Boolean = false,
)

fun mapBenefits(
    valuations: SynchronizedItems.Valorization,
    userProfile: UserProfile,
): List<BenefitUiState> {
    val list = mutableListOf<BenefitUiState>()

    valuations.totalLoyaltyCardBenefit?.takeUnless { userProfile.getAccount()?.isPro == true }?.let {
        list.add(
            BenefitUiState(
                iconRes = R.drawable.ic_cart_loyalty,
                color = ItmColors.loyaltyColor,
                value = PriceFormatter.format(price = it, round = true),
                enabled = userProfile.hasLoyaltyCard(),
                label = stringRes(R.string.shopping_cart_benefit_loyalty_text),
                clickable = !userProfile.hasLoyaltyCard(),
            ),
        )
    }

    valuations.totalDiscount?.let {
        list.add(
            BenefitUiState(
                iconRes = R.drawable.ic_cart_wallet,
                color = ItmColors.primary,
                value = PriceFormatter.format(price = it, round = true),
                label = stringRes(R.string.shopping_cart_benefit_discount_text),
                enabled = true,
            ),
        )
    }

    valuations.collectors.forEach { collector ->
        list.add(
            BenefitUiState(
                iconUrl = collector.collectorPictoUrl,
                color = ItmColors.defaultTextColor,
                value = "+${collector.collectorNumber}",
                label = LabelHolder.StringData(collector.collectorLibelle),
                enabled = true,
            ),
        )
    }
    return list
}
