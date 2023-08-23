package com.intermarche.moninter.utils

import java.math.RoundingMode.HALF_UP
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

object DistanceFormatter {
    private var currentLocale: Locale = countryLocale
    private var numberFormat: NumberFormat =
        DecimalFormat.getInstance(DistanceFormatter.currentLocale)

    fun formatDistance(locale: Locale, distance: Int): String {
        return synchronized(this) {
            if (locale != DistanceFormatter.currentLocale) {
                DistanceFormatter.numberFormat =
                    DecimalFormat.getInstance(locale)
            }
            if (distance > 1000) {
                "${
                    numberFormat.apply {
                        maximumFractionDigits = 1
                        roundingMode = HALF_UP
                    }
                        .format(distance.toDouble() / 1000)
                } km"
            } else {
                "$distance m"
            }
        }
    }

    fun formatDistanceInKm(locale: Locale, distance: Int): String {
        if (locale != currentLocale) numberFormat = DecimalFormat.getInstance(locale)
        return numberFormat.apply {
            maximumFractionDigits = 2
            roundingMode = HALF_UP
        }.format(distance.toDouble() / 1000)
    }
}
