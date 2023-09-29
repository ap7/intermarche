package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.advantages.BenefitsAdvantages
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.isFrFlavor
import com.intermarche.moninter.ui.account.management.discount.FidelityActions

@Suppress("MagicNumber")
enum class AdvantageTileTypeUI(
    val pos: Int,
    val action: FidelityActions,
    val titleId: Int,
    val subtitleId: Int?,
    val iconId: Int,
) {
    EVOUCHERS(
        1,
        FidelityActions.EvouchersLink,
        R.string.advantages_tile_evouchers,
        R.string.advantages_tile_evouchers_text,
        R.drawable.ic_evouchers,
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFrFlavor() && FeatureFlippingConfig.isEvouchersEnabled() &&
                loyaltyStatus is LoyaltyStatus.Card
    },
    WINNING_CHALLENGES(
        2,
        FidelityActions.WinningChallengesLink,
        R.string.advantages_tile_challenges,
        R.string.advantages_tile_challenges_text,
        R.drawable.ic_winning_challenges,
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFrFlavor() && loyaltyStatus != LoyaltyStatus.Pro
    },
    SAVINGS(
        20,
        FidelityActions.SavingsLink,
        R.string.conso_mieux_saved,
        null,
        R.drawable.ic_conso_savings,
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFrFlavor()
    },
    STICKERS(
        40,
        FidelityActions.StickersLink,
        R.string.advantages_tile_sticker_none,
        null,
        R.drawable.ic_tile_stickers,
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFrFlavor() && benefits?.operationSticker ?: false &&
                FeatureFlippingConfig.isCardVignettesEnabled()
    },
    COMMUNITIES(
        50,
        FidelityActions.SeeCommunitiesLink,
        R.string.advantages_tile_communities,
        null,
        R.drawable.ic_community_family,
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFrFlavor() && FeatureFlippingConfig.isCardCommunautesEnabled() &&
                loyaltyStatus is LoyaltyStatus.Card
    },
    COMMUNITY_BUDGET(
        51,
        FidelityActions.SeeCommunityLowBudgetLink,
        R.string.advantages_tile_low_budget,
        null,
        R.drawable.ic_tile_low_budget,
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFrFlavor() && loyaltyStatus is LoyaltyStatus.Card
    },
    VOUCHERS(
        60,
        FidelityActions.VouchersLink,
        R.string.advantages_tile_voucher_none,
        null,
        R.drawable.ic_tile_vouchers,
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFrFlavor() && benefits?.voucher ?: true
    },
    DISCOUNT_CODES(
        61,
        FidelityActions.DiscountLink,
        R.string.advantages_tile_discount_none,
        null,
        R.drawable.ic_tile_discount,
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFrFlavor() && benefits?.discountCodes ?: true
    },
    CUSTOM_OFFERS(
        30,
        FidelityActions.CustomOffersLink,
        R.string.advantages_tiles_custom_offers_none,
        null,
        R.drawable.ic_tile_custom_offers,
    ) {
        override fun isVisible(benefits: BenefitsAdvantages?, loyaltyStatus: LoyaltyStatus) =
            isFrFlavor() && benefits?.personalizedOffers ?: false &&
                FeatureFlippingConfig.isCardMesOffresPersonnaliseesEnabled()
    }, ;

    abstract fun isVisible(
        benefits: BenefitsAdvantages?,
        loyaltyStatus: LoyaltyStatus = LoyaltyStatus.SignedOut,
    ): Boolean
}
