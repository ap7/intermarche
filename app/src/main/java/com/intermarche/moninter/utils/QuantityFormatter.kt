package com.intermarche.moninter.utils

import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

object QuantityFormatter {
    private var currentLocale: Locale = Locale.getDefault()
    private var numberFormat: NumberFormat = DecimalFormat.getInstance(currentLocale)

    fun format(locale: Locale, quantity: Double): String {
        return synchronized(this) {
            if (locale != currentLocale) numberFormat = DecimalFormat.getInstance(locale)
            numberFormat.run {
                maximumFractionDigits = 1
                format(quantity)
            }
        }
    }
}
