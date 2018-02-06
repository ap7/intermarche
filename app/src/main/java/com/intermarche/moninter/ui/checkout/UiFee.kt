package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.store.delivery.Amount
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.system.StringResource
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale

data class UiFee(val label: String, val value: String, val legend: String? = null)

fun UiFee.hasLegend() = legend != null

fun Fee.toUiFee(stringResource: StringResource, locale: Locale = Locale.getDefault()): UiFee = when (type) {
    Fee.Type.PREPARATION -> UiFee(stringResource.getValue(R.string.delivery_methods_fee_preparation_label), amount.toLabel(stringResource, hasPlusPrefix = true, locale = locale))
    Fee.Type.DELIVERY -> UiFee(stringResource.getValue(R.string.delivery_methods_fee_delivery_label), amount.toLabel(stringResource, hasPlusPrefix = true, locale = locale))
    Fee.Type.VOLUME -> UiFee(stringResource.getValue(R.string.delivery_methods_fee_volume_label), amount.toLabel(stringResource, hasPlusPrefix = true, locale = locale), stringResource.getValue(R.string.delivery_methods_fee_volume_legend))
    Fee.Type.LOCATION -> UiFee(stringResource.getValue(R.string.delivery_methods_fee_location_label), amount.toLabel(stringResource, hasPlusPrefix = true, locale = locale), stringResource.getValue(R.string.delivery_methods_fee_location_legend))
}

fun Amount.toLabel(stringResource: StringResource, hasPlusPrefix: Boolean = true, locale: Locale = Locale.getDefault()): String {
    return if (isFree) {
        stringResource.getValue(R.string.free)
    } else {
        val amountLabel = PriceFormatter.format(locale, currency, this.value)
        if (hasPlusPrefix) "+$amountLabel" else amountLabel
    }
}

data class UiPaymentFee(val type: Fee.Type, val value: String)

fun Fee.toUiPaymentFee(stringResource: StringResource, locale: Locale = Locale.getDefault()): UiPaymentFee = when (type) {
    Fee.Type.PREPARATION -> UiPaymentFee(type, amount.toLabel(stringResource, hasPlusPrefix = false, locale = locale))
    Fee.Type.DELIVERY -> UiPaymentFee(type, amount.toLabel(stringResource, hasPlusPrefix = false, locale = locale))
    Fee.Type.VOLUME -> UiPaymentFee(type, amount.toLabel(stringResource, hasPlusPrefix = false, locale = locale))
    Fee.Type.LOCATION -> UiPaymentFee(type, amount.toLabel(stringResource, hasPlusPrefix = false, locale = locale))
}