package com.intermarche.moninter.ui.discount

import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.TermsOfUse
import com.intermarche.moninter.domain.discount.Type
import com.intermarche.moninter.utils.now

class Data {

    val discountBenefit = BenefitCode.DiscountBenefit(id = 12,
                                                      code = "benefit1",
                                                      termsOfUse = TermsOfUse(accessMode = TermsOfUse.AccessMode.ALL),
                                                      startDate = now(),
                                                      endDate = now(),
                                                      deferredDiscountEndDate = null,
                                                      label = "A discount code",
                                                      minCartAmount = 10.0,
                                                      discountAmount = 5.0,
                                                      type = Type.AMOUNT,
                                                      isImmediate = true)

    val giftBenefit = BenefitCode.GiftBenefit(id = 12,
                                              code = "benefit2",
                                              termsOfUse = TermsOfUse(accessMode = TermsOfUse.AccessMode.ALL),
                                              startDate = now(),
                                              endDate = now(),
                                              description = "A teddy bear",
                                              label = "A discount code",
                                              minCartAmount = 10.0)
}


