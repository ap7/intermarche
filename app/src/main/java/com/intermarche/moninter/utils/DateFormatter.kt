package com.intermarche.moninter.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DateFormatter {
    private var currentLocale: Locale = Locale.getDefault()
    private var sdf = SimpleDateFormat("dd/MM/yyyy", currentLocale)

    fun format(locale: Locale, calendar: Calendar): String {
        return synchronized(this) {
            if (locale != currentLocale) sdf = SimpleDateFormat("dd/MM/yyyy", locale)
            sdf.format(calendar.time)
        }
    }
}