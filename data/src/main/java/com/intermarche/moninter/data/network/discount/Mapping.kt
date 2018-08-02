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
            BenefitCode.DiscountBenefit(code = code,
                                        startDate = startDate,
                                        endDate = endDate,
                                        label = label,
                                        minCartAmount = minCartAmount?.let { it } ?: 0.0,
                                        termsOfUse = termsOfUse?.toTermsOfUse()
                                                ?: TermsOfUse(accessMode = TermsOfUse.AccessMode.ALL),
                                        isImmediate = isImmediate,
                                        deferredDiscountEndDate = deferredDiscountEndDate,
                                        discountAmount = discountAmount?.let { it } ?: 0.0,
                                        type = type.toType())
        }
        "CADEAU" -> BenefitCode.GiftBenefit(code = code,
                                            startDate = startDate,
                                            endDate = endDate,
                                            label = label,
                                            minCartAmount = minCartAmount?.let { it } ?: 0.0,
                                            termsOfUse = termsOfUse?.toTermsOfUse()
                                                    ?: TermsOfUse(accessMode = TermsOfUse.AccessMode.ALL), //TODO: To delete - Default value due to uncertainty of service interface contract
                                            description = description?.let { it }
                                                    ?: "Code de réduction valide : Un cadeau offert")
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