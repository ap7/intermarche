package com.intermarche.moninter.ui.shared.views.benefit

import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import org.threeten.bp.ZonedDateTime

class Data {

    val domain by lazy { Domain() }

    class Domain {
        val immediateReduction = ImmediateReduction(type = BenefitType.PERCENTAGE,
                                                    value = 60.0,
                                                    amount = 6.0,
                                                    expirationDate = ZonedDateTime.now(),
                                                    maxAllowedCount = 3)
        val loyaltyCardBenefit = LoyaltyCardBenefit(type = BenefitType.PERCENTAGE,
                                                    value = 60.0,
                                                    amount = 6.0,
                                                    expirationDate = ZonedDateTime.now(),
                                                    maxAllowedCount = 3)
        val bundleDiscount = BundleDiscount(type = BundleDiscount.Type.PERCENTAGE,
                                            value = 60.0,
                                            amount = 6.0,
                                            bundleSize = 3,
                                            expirationDate = ZonedDateTime.now(),
                                            maxAllowedCount = 3)
        val prospectusBenefit = CurrentlyBenefit(maxAllowedCount = 4,
                                                      expirationDate = ZonedDateTime.now())

    }
}