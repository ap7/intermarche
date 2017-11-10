package com.intermarche.moninter.utils

import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

object QuantityFormatter {
    private var currentLocale: Locale = Locale.getDefault()
    private var numberFormat: NumberFormat = DecimalFormat.getInstance(currentLocale)


    fun format(locale: Locale, quantity: Int, minQuantity: Int,
               ratio: Int, unit: String?): String {

        return synchronized(this) {
            if (locale != currentLocale) numberFormat = DecimalFormat.getInstance(locale)
            numberFormat.maximumFractionDigits = 2

            if (quantity > minQuantity) {
                "${numberFormat.format(quantity.toDouble() / ratio)}k$unit"
            } else {
                "${numberFormat.format(quantity.toDouble())}$unit"
            }
        }

    }
}
