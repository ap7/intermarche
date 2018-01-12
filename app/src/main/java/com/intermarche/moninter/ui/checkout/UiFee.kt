package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.checkout.Amount
import com.intermarche.moninter.domain.checkout.Fee
import com.intermarche.moninter.system.StringResource
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale

data class UiFee(val label: String, val value: String, val legend: String? = null)

fun UiFee.hasLegend() = legend != null

fun Fee.toUiFee(stringResource: StringResource, locale: Locale = Locale.getDefault()): UiFee = when (type) {
    Fee.Type.PREPARATION -> UiFee(stringResource.getValue(R.string.delivery_methods_fee_preparation_label), value.toLabel(stringResource, locale))
    Fee.Type.DELIVERY -> UiFee(stringResource.getValue(R.string.delivery_methods_fee_delivery_label), value.toLabel(stringResource, locale))
    Fee.Type.VOLUME -> UiFee(stringResource.getValue(R.string.delivery_methods_fee_volume_label), value.toLabel(stringResource, locale), stringResource.getValue(R.string.delivery_methods_fee_volume_legend))
    Fee.Type.LOCATION -> UiFee(stringResource.getValue(R.string.delivery_methods_fee_location_label), value.toLabel(stringResource, locale), stringResource.getValue(R.string.delivery_methods_fee_location_legend))
}

fun Amount.toLabel(stringResource: StringResource, locale: Locale = Locale.getDefault()): String = if (isFree) stringResource.getValue(R.string.free)
else "+${PriceFormatter.format(locale, currency, this.value)}"

