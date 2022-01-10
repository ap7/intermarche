package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import java.util.Locale

fun DeliveryMethod.minAmountLabel(locale: Locale = countryLocale) =
    PriceFormatter.format(locale, currency, minAmount)
