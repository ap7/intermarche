package com.intermarche.moninter.ui.offers

import androidx.compose.ui.graphics.Color
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.advantages.CustomOffer
import com.intermarche.moninter.domain.advantages.CustomOfferDiscount
import com.intermarche.moninter.domain.advantages.CustomOfferType
import com.intermarche.moninter.domain.advantages.CustomOfferUnit
import com.intermarche.moninter.domain.advantages.getFreeBundleQty
import com.intermarche.moninter.domain.advantages.isFreeBundle
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import org.threeten.bp.LocalDateTime
import org.threeten.bp.Period

fun CustomOffer.createUIDataFromOffer(now: Now): CustomOfferUIData {
    return CustomOfferUIData(
        image,
        getDiscountUnit(discount),
        getDiscountType(discount),
        discount.minimumNumberProduct,
        name,
        getEndDays(endDate, now),
        getFormattedEndDate(endDate),
        numberOfRemainingOffers,
        maxAvailableOffers,
        products.size,
        offerId,
        favorite,
        discount.getFreeBundleQty().toInt(),
        this,
        getUnavailabilityType(),
        getMaxUsesReachedEndDate(maxUsesReachedDate),
    )
}

fun CustomOffer.getUnavailabilityType(): CustomOfferUnavailabilityType {
    return when {
        numberOfRemainingOffers == 0L -> CustomOfferUnavailabilityType.PERSONNAL_USES_REACHED
        maxUsesReachedDate != null -> CustomOfferUnavailabilityType.MAX_USES_REACHED
        else -> CustomOfferUnavailabilityType.AVAILABLE
    }
}

fun CustomOfferUIData.isAvailable() = availabilityType == CustomOfferUnavailabilityType.AVAILABLE

fun getEndDays(endDate: LocalDateTime, now: Now): Long {
    return Period.between(now.localDate(), endDate.toLocalDate()).days.toLong()
}

fun getFormattedEndDate(endDate: LocalDateTime): String {
    return DateFormatter.format(endDate.toLocalDate())
}

fun getMaxUsesReachedEndDate(endDate: LocalDateTime?): String? {
    return endDate?.let { DateFormatter.format(it.toLocalDate()) }
}

fun getDiscountUnit(discount: CustomOfferDiscount): Pair<String, Int> {
    if (discount.isFreeBundle()) {
        return Pair(
            (discount.minimumNumberProduct - discount.getFreeBundleQty()).toInt().toString() +
                "+" + discount.getFreeBundleQty().toInt(),
            R.string.custom_offers_discount_value_currency,
        )
    }
    val prefix = if (discount.minimumNumberProduct > 1) "-" else ""
    return when (discount.unit) {
        CustomOfferUnit.PERCENT -> Pair(
            prefix + discount.value.toInt().toString(),
            R.string.custom_offers_discount_value_percentage,
        )
        CustomOfferUnit.CURRENCY -> Pair(
            prefix + PriceFormatter.format(price = discount.value),
            R.string.custom_offers_discount_value_currency,
        )
    }
}

fun getDiscountType(discount: CustomOfferDiscount): Int {
    return if (discount.minimumNumberProduct > 1) {
        if (discount.isFreeBundle()) {
            R.plurals.benefit_loyalty_card_unit_bundle_text
        } else {
            R.string.custom_offers_discount_type_package
        }
    } else {
        when (discount.type) {
            CustomOfferType.IMMEDIATE -> R.string.custom_offers_discount_type_immediate
            CustomOfferType.LOYALTY -> R.string.custom_offers_discount_type_loyalty
        }
    }
}

fun CustomOfferUIData.getRemainingDaysUIInfos(): Pair<Color, Int> {
    val expiresSoon = daysRemaining <= DaysOffersThreshold
    val color = if (expiresSoon) ItmColors.warningColor else ItmColors.loyaltyColor
    val icon = if (expiresSoon) {
        R.drawable.ic_time_orange
    } else {
        R.drawable.ic_time_green
    }
    return Pair(color, icon)
}
