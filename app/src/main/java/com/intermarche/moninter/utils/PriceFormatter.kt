package com.intermarche.moninter.utils

import java.math.RoundingMode.HALF_UP
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

// Some prices are returned as long, with decimal included.
// We have to divive them by 100 to properly format them
// Example : 15,28€ is returned as 1528
const val DivideOperatorHundred = 100.0

fun Double?.formatPrice() =
    PriceFormatter.itmPriceFormat(price = (this ?: 0.0))

fun Long?.formatPriceFromDecimals() =
    PriceFormatter.itmPriceFormat(price = ((this ?: 0) / DivideOperatorHundred))

fun Int?.formatPriceFromDecimals() =
    PriceFormatter.itmPriceFormat(price = ((this ?: 0) / DivideOperatorHundred))

object PriceFormatter {

    fun format(
        locale: Locale = countryLocale,
        currency: Currency? = com.intermarche.moninter.core.currency,
        price: Double,
        round: Boolean = false,
    ) = itmPriceFormat(
        locale,
        currency,
        price,
        if (round && price.isInt()) 0 else 2,
    )

    fun itmPriceFormat(
        locale: Locale = countryLocale,
        currency: Currency? = com.intermarche.moninter.core.currency,
        price: Double,
        fractionDigits: Int = 2,
    ): String {
        // Avoid negative 0, and -0.00 € displays
        val priceValue = if (price == 0.0) 0.0 else price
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
                    this.format(priceValue)
                }
            }
        } ?: kotlin.run {
            // Decimal format is NOT cached
            val numberFormat = DecimalFormat.getInstance(locale).apply {
                maximumFractionDigits = fractionDigits
                minimumFractionDigits = fractionDigits
                roundingMode = HALF_UP
            }
            synchronized(numberFormat) {
                numberFormat.format(priceValue)
            }
        }
    }
}
