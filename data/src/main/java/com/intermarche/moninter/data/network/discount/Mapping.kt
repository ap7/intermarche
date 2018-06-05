package com.intermarche.moninter.data.network.discount

import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.InvalidBenefitCodeException
import com.intermarche.moninter.domain.discount.TermsOfUse
import com.intermarche.moninter.domain.discount.Type


internal fun DiscountCodeResponse.toDiscountCode(): BenefitCode {
    return when (type) {
        "EURO",
        "POURCENTAGE" -> {
            val isImmediate: Boolean = deferredDiscountEndDate == null
            BenefitCode.DiscountBenefit(id = id?.let { it } ?: 0,
                                        code = code,
                                        termsOfUse = termsOfUse?.toTermsOfUse()
                                                ?: TermsOfUse(accessMode = TermsOfUse.AccessMode.ALL),
                                        startDate = startDate,
                                        endDate = endDate,
                                        deferredDiscountEndDate = deferredDiscountEndDate,
                                        label = label,
                                        minCartAmount = minCartAmount?.let { it } ?: 0.0,
                                        discountAmount = discountAmount?.let { it } ?: 0.0,
                                        type = type.toType(),
                                        isImmediate = isImmediate)
        }
        "CADEAU" -> BenefitCode.GiftBenefit(id = id?.let { it } ?: 0,
                                            code = code,
                                            termsOfUse = termsOfUse?.toTermsOfUse()
                                                    ?: TermsOfUse(accessMode = TermsOfUse.AccessMode.ALL),
                                            startDate = startDate,
                                            endDate = endDate,
                                            description = description?.let { it }
                                                    ?: "Un cadeau offert", //TODO: To delete - Default value due to uncertainty of service interface contract
                                            label = label,
                                            minCartAmount = minCartAmount?.let { it } ?: 0.0)
        else -> throw IllegalArgumentException("Discount code not known $this")
    }
}

internal fun DiscountCodeResponse.TermsOfUseJson.toTermsOfUse() = TermsOfUse(
        minAmount = minAmount,
        products = products,
        accessMode = accessMode.toAccessMode()
)

internal fun String.toType() = when (this) {
    "EURO" -> Type.AMOUNT
    "POURCENTAGE" -> Type.PERCENTAGE
    else -> throw IllegalArgumentException("Discount code not known $this")
}

internal fun String.toAccessMode() = when (this) {
    "TOUS" -> TermsOfUse.AccessMode.ALL
    "DOMICILE" -> TermsOfUse.AccessMode.SHIPPING
    "DRIVEPIETON" -> TermsOfUse.AccessMode.PICKUP
    "DRIVE" -> TermsOfUse.AccessMode.DRIVE
    "DRIVELIGHT" -> TermsOfUse.AccessMode.DRIVELIGHT
    "DRIVESOLO" -> TermsOfUse.AccessMode.DRIVESOLO
    "DRIVE24" -> TermsOfUse.AccessMode.DRIVE24
    else -> throw IllegalArgumentException("Access mode not known $this")
}

internal fun InvalidDiscountCodeJson.toInvalidDiscountCodeException() = InvalidBenefitCodeException(code = code, message = message)