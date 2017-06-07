package com.intermarche.moninter.utils

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object PriceFormatter {
    private var currentLocale: Locale = Locale.getDefault()
    private var numberFormat: NumberFormat = NumberFormat.getCurrencyInstance(currentLocale)

    fun format(locale: Locale, currency: Currency, price: Double): String {
        return synchronized(this) {
            if (locale != currentLocale) numberFormat = NumberFormat.getCurrencyInstance(locale)
            numberFormat.run {
                setCurrency(currency)
                format(price)
            }
        }
    }
}