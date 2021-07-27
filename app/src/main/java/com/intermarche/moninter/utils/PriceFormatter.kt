package com.intermarche.moninter.utils

import java.math.RoundingMode.HALF_UP
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object PriceFormatter {

    fun format(locale: Locale = Locale.getDefault(), currency: Currency? = com.intermarche.moninter.core.currency, price: Double, round: Boolean = false) = itmPriceFormat(locale,
                                                                                                                                                                           currency,
                                                                                                                                                                           price,
                                                                                                                                                                           if (round && price.isInt()) 0 else 2)


    val dfCache: MutableMap<Locale, NumberFormat> = ConcurrentHashMap()
    var nbsp = "\u00a0"

    fun itmPriceFormat(
            locale: Locale = Locale.getDefault(),
            currency: Currency? = com.intermarche.moninter.core.currency,
            price: Double,
            fractionDigits: Int = 2): String {
        return currency?.let {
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
                    this.format(price).replace("\u00a0", " ")
                }
            }
        } ?: kotlin.run {
            // Decimal format is NOT cached
            val numberFormat = dfCache.getOrPut(locale) {
                DecimalFormat.getInstance(locale).apply {
                    maximumFractionDigits = 2
                    minimumFractionDigits = 2
                    roundingMode = HALF_UP
                }
            }
            synchronized(numberFormat) {
                price.let {
                    numberFormat.run {
                        format(price).replace("\u00a0", " ")
                    }
                } ?: ""

            }
        }

    }


}

