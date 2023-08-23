package com.intermarche.moninter.utils

import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

object CapacityFormatter {
    private var currentLocale: Locale = countryLocale
    private var numberFormat: NumberFormat = DecimalFormat.getInstance(currentLocale)

    private fun format(locale: Locale, quantity: Double): String {
        if (locale != currentLocale) numberFormat = DecimalFormat.getInstance(locale)
        numberFormat.run {
            maximumFractionDigits = 1
            return format(quantity)
        }
    }

    fun formatCapacity(
        locale: Locale,
        quantity: Int,
        ratio: Int,
        baseUnit: String,
        unit: String,
    ): String {
        return synchronized(this) {
            if (quantity >= ratio) {
                "${CapacityFormatter.format(locale, quantity.toDouble() / ratio)}$unit"
            } else {
                "${CapacityFormatter.format(locale, quantity.toDouble())}$baseUnit"
            }
        }
    }
}
