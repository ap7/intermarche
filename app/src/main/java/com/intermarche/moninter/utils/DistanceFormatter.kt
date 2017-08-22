package com.intermarche.moninter.utils

import java.math.RoundingMode.HALF_UP
import java.text.DecimalFormat
import java.text.NumberFormat

object DistanceFormatter {
    private var numberFormat: NumberFormat = DecimalFormat("#.0");

    fun formatDistance(distance: Int): String {
        return synchronized(this) {
            if (distance > 1000)
                "${numberFormat.apply {
                    roundingMode = HALF_UP
                }
                        .format(distance.toDouble() / 1000)} km"
            else
                "$distance m"
        }

    }
}