package com.intermarche.moninter.utils

import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

object QuantityFormatter {
    private var currentLocale: Locale = Locale.getDefault()
    private var numberFormat: NumberFormat = DecimalFormat.getInstance(currentLocale)


    fun format(locale: Locale,
               quantity: Int,
               ratio: Int,
               unitLabel: String?): String {

        return synchronized(this) {
            if (locale != currentLocale) numberFormat = DecimalFormat.getInstance(locale)
            numberFormat.maximumFractionDigits = 2

            if (quantity >= ratio) {
                "${numberFormat.format(quantity.toDouble() / ratio)} k$unitLabel"
            } else {
                "${numberFormat.format(quantity.toDouble())} $unitLabel"
            }
        }

    }
}
