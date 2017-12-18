package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale


fun DeliveryMethod.minAmountLabel(locale: Locale = Locale.getDefault()) = PriceFormatter.format(Locale.getDefault(), currency, minAmount)