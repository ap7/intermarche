package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.R
import com.intermarche.moninter.data.util.isFRFlavor
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.advantages.BenefitsAdvantages
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.account.management.discount.FidelityActions

@Suppress("MagicNumber")
enum class AdvantageTileTypeUI(
    val pos: Int,
    val action: FidelityActions,
    val titleId: Int,
    val subtitleId: Int?,
    val iconId: Int
) {
    EVOUCHERS(
        1,
        FidelityActions.EvouchersLink,
        R.string.advantages_tile_evouchers,
        R.string.advantages_tile_evouchers_text,
        R.drawable.ic_evouchers
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFRFlavor() && FeatureFlippingConfig.isEvouchersEnabled() &&
                loyaltyStatus is LoyaltyStatus.Card
    },
    SAVINGS(
        20,
        FidelityActions.SavingsLink,
        R.string.conso_mieux_saved,
        null,
        R.drawable.ic_conso_savings
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFRFlavor()
    },
    STICKERS(
        30,
        FidelityActions.StickersLink,
        R.string.advantages_tile_sticker_none,
        null,
        R.drawable.ic_tile_stickers
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFRFlavor() && benefits?.operationSticker ?: false &&
                FeatureFlippingConfig.isCardVignettesEnabled()
    },
    COMMUNITIES(
        40,
        FidelityActions.SeeCommunitiesLink,
        R.string.advantages_tile_communities,
        null,
        R.drawable.ic_community_family
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFRFlavor() && FeatureFlippingConfig.isCardCommunautesEnabled() &&
                loyaltyStatus is LoyaltyStatus.Card
    },
    COMMUNITY_BUDGET(
        41,
        FidelityActions.SeeCommunityLowBudgetLink,
        R.string.advantages_tile_low_budget,
        null,
        R.drawable.ic_tile_low_budget
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFRFlavor() && loyaltyStatus is LoyaltyStatus.Card
    },
    VOUCHERS(
        50,
        FidelityActions.VouchersLink,
        R.string.advantages_tile_voucher_none,
        null,
        R.drawable.ic_tile_vouchers
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFRFlavor() && benefits?.voucher ?: true
    },
    DISCOUNT_CODES(
        51,
        FidelityActions.DiscountLink,
        R.string.advantages_tile_discount_none,
        null,
        R.drawable.ic_tile_discount
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFRFlavor() && benefits?.discountCodes ?: true
    },
    CUSTOM_OFFERS(
        60,
        FidelityActions.CustomOffersLink,
        R.string.advantages_tiles_custom_offers_none,
        null,
        R.drawable.ic_tile_custom_offers
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFRFlavor() && benefits?.personalizedOffers ?: false &&
                FeatureFlippingConfig.isCardMesOffresPersonnaliseesEnabled()
    };

    abstract fun isVisible(
        benefits: BenefitsAdvantages?,
        loyaltyStatus: LoyaltyStatus = LoyaltyStatus.SignedOut
    ): Boolean
}
