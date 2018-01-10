package com.intermarche.moninter.utils

import java.math.RoundingMode.HALF_UP
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object PriceFormatter {

    fun format(locale: Locale, currency: Currency, price: Double): String {
        val currencyInstance = NumberFormat.getCurrencyInstance(locale)
        // Currency instance is NOT thread safe, AND instance is shared and can't be helped...
        return synchronized(currencyInstance) {
            currencyInstance.run {
                this.currency = currency
                this.roundingMode = HALF_UP
                this.format(price)
            }
        }
    }

    /**
     * Local cache for decimal format.
     */
    val dfCache: MutableMap<Locale, NumberFormat> = ConcurrentHashMap()

    //FIXME Should be removed
    fun format(locale: Locale, price: Double): String {
        // Decimal format is NOT cached
        val numberFormat = dfCache.getOrPut(locale) {
            DecimalFormat.getInstance(locale).apply {
                maximumFractionDigits = 2
                minimumFractionDigits = 2
                roundingMode = HALF_UP
            }
        }
        return synchronized(numberFormat) {
            numberFormat.run {
                format(price)
            }
        }
    }
}
