package com.intermarche.moninter.utils

import java.math.RoundingMode.HALF_UP
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object PriceFormatter {

    fun format(locale: Locale, currency: Currency, price: Double): String {
        val currencyFormat = NumberFormat.getCurrencyInstance(locale)
        return currencyFormat.run {
            roundingMode = HALF_UP
            setCurrency(currency)
            format(price)
        }
    }

    //FIXME Should be removed
    fun format(locale: Locale, price: Double): String {
        val numberFormat = DecimalFormat.getInstance(locale)
        return numberFormat.run {
            maximumFractionDigits = 2
            minimumFractionDigits = 2
            roundingMode = HALF_UP
            format(price)
        }
    }
}
