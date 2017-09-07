package com.intermarche.moninter.utils

import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

object QuantityFormatter {
    private var currentLocale: Locale = Locale.getDefault()
    private var numberFormat: NumberFormat = DecimalFormat.getInstance(currentLocale)

    private fun format(locale: Locale, quantity: Double): String {
        if (locale != currentLocale) numberFormat = DecimalFormat.getInstance(locale)
        numberFormat.run {
            maximumFractionDigits = 1
            return format(quantity)
        }
    }

    fun formatQuantity(locale: Locale, quantity: Int, minQuantity: Int,
                       ratio: Int, unit: String?): String {

        return synchronized(this) {
            if (quantity > minQuantity)
                "${QuantityFormatter.format(locale, quantity.toDouble() / ratio)}k$unit"
            else
                "${QuantityFormatter.format(locale, quantity.toDouble())}$unit"
        }

    }
}
