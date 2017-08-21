package com.intermarche.moninter.utils

import java.math.RoundingMode.HALF_UP
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object PriceFormatter {
    private var currentLocale: Locale = Locale.getDefault()
    private var currencyFormat: NumberFormat = NumberFormat.getCurrencyInstance(currentLocale)
    private var numberFormat: NumberFormat = DecimalFormat.getInstance(currentLocale)

    fun format(locale: Locale, currency: Currency, price: Double): String {
        return synchronized(this) {
            if (locale != currentLocale) currencyFormat = NumberFormat.getCurrencyInstance(locale)
            currencyFormat.run {
                roundingMode = HALF_UP
                setCurrency(currency)
                format(price)
            }
        }
    }

    //FIXME Should be removed
    fun format(locale: Locale, price: Double): String {
        return synchronized(this) {
            if (locale != currentLocale) numberFormat = DecimalFormat.getInstance(locale)
            numberFormat.run {
                maximumFractionDigits = 2
                minimumFractionDigits = 2
                roundingMode = HALF_UP
                format(price)
            }
        }
    }
}
