package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.store.delivery.Amount
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import java.util.Locale

data class UiFee(val label: String, val value: String, val legend: String? = null)

fun UiFee.hasLegend() = legend != null

fun Fee.toUiFee(androidResources: AndroidResources, locale: Locale = countryLocale): UiFee =
    when (type) {
        Fee.Type.PREPARATION -> UiFee(
            androidResources.getString(R.string.delivery_methods_fee_preparation_label),
            amount.toLabel(androidResources, hasPlusPrefix = true, locale = locale)
        )
        Fee.Type.DELIVERY -> UiFee(
            androidResources.getString(if (FeatureFlippingConfig.isLadEnabled()) R.string.delivery_methods_fee_delivery_label else R.string.delivery_methods_fee_delivery_label_legacy),
            amount.toLabel(androidResources, hasPlusPrefix = true, locale = locale)
        )
        Fee.Type.VOLUME -> UiFee(
            androidResources.getString(R.string.delivery_methods_fee_volume_label),
            amount.toLabel(androidResources, hasPlusPrefix = true, locale = locale),
            androidResources.getString(R.string.delivery_methods_fee_volume_legend)
        )
        Fee.Type.LOCATION -> UiFee(
            androidResources.getString(R.string.delivery_methods_fee_location_label),
            amount.toLabel(androidResources, hasPlusPrefix = true, locale = locale),
            androidResources.getString(R.string.delivery_methods_fee_location_legend)
        )
    }

fun Amount.toLabel(
    androidResources: AndroidResources,
    hasPlusPrefix: Boolean = true,
    locale: Locale = countryLocale
): String {
    return if (isFree) {
        androidResources.getString(R.string.free)
    } else {
        val amountLabel = PriceFormatter.format(locale, currency, this.value)
        if (hasPlusPrefix) "+$amountLabel" else amountLabel
    }
}

data class UiPaymentFee(val type: Fee.Type, val value: String)

fun Fee.toUiPaymentFee(
    androidResources: AndroidResources,
    locale: Locale = countryLocale
): UiPaymentFee = when (type) {
    Fee.Type.PREPARATION -> UiPaymentFee(
        type,
        amount.toLabel(androidResources, hasPlusPrefix = false, locale = locale)
    )
    Fee.Type.DELIVERY -> UiPaymentFee(
        type,
        amount.toLabel(androidResources, hasPlusPrefix = false, locale = locale)
    )
    Fee.Type.VOLUME -> UiPaymentFee(
        type,
        amount.toLabel(androidResources, hasPlusPrefix = false, locale = locale)
    )
    Fee.Type.LOCATION -> UiPaymentFee(
        type,
        amount.toLabel(androidResources, hasPlusPrefix = false, locale = locale)
    )
}
