package com.intermarche.moninter.ui.discount

import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.TermsOfUse
import com.intermarche.moninter.domain.discount.Type
import com.intermarche.moninter.utils.now

class Data {

    val discountBenefit = BenefitCode.DiscountBenefit(code = "benefit1",
                                                      startDate = now(),
                                                      endDate = now(),
                                                      label = "A discount code",
                                                      minCartAmount = 10.0,
                                                      termsOfUse = TermsOfUse(accessMode = TermsOfUse.AccessMode.ALL),
                                                      isImmediate = true,
                                                      deferredDiscountEndDate = null,
                                                      discountAmount = 5.0,
                                                      type = Type.AMOUNT)

    val giftBenefit = BenefitCode.GiftBenefit(code = "benefit2",
                                              startDate = now(),
                                              endDate = now(),
                                              label = "A discount code",
                                              minCartAmount = 10.0,
                                              termsOfUse = TermsOfUse(accessMode = TermsOfUse.AccessMode.ALL),
                                              description = "A teddy bear")
}


