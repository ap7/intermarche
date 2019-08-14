package com.intermarche.moninter.utils

import java.math.RoundingMode.HALF_UP
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object PriceFormatter {

    fun format(locale: Locale = Locale.getDefault(), currency: Currency, price: Double, round: Boolean) = format(locale,
                                                                                                                 currency,
                                                                                                                 price,
                                                                                                                 if (round && price.isInt()) 0 else 2)

    fun format(locale: Locale = Locale.getDefault(), currency: Currency, price: Double, fractionDigits: Int = 2): String {
        val currencyNumberFormat = NumberFormat.getCurrencyInstance(locale)
        // Currency instance is NOT thread safe, AND instance is shared and can't be helped...
        return synchronized(currencyNumberFormat) {
            currencyNumberFormat.run {
                this.currency = currency
                this.roundingMode = HALF_UP
                fractionDigits.let {
                    this.maximumFractionDigits = it
                    this.minimumFractionDigits = it
                }
                this.format(price)
            }
        }
    }

    /**
     * Local cache for decimal format.
     */
    val dfCache: MutableMap<Locale, NumberFormat> = ConcurrentHashMap()

    //FIXME Should be removed
    fun format(locale: Locale, price: Double?): String {
        // Decimal format is NOT cached
        val numberFormat = dfCache.getOrPut(locale) {
            DecimalFormat.getInstance(locale).apply {
                maximumFractionDigits = 2
                minimumFractionDigits = 2
                roundingMode = HALF_UP
            }
        }
        return synchronized(numberFormat) {
            price?.let {
                numberFormat.run {
                    format(price)
                }
            } ?: ""

        }
    }
}

//TODO: Test
fun Double.formatPrice(locale: Locale = Locale.getDefault(),
                       currency: Currency = com.intermarche.moninter.core.currency,
                       round: Boolean = false) = PriceFormatter.format(
        locale = locale,
        currency = currency,
        price = this,
        round = round
)
