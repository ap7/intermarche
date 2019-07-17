package com.intermarche.moninter.utils

import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

object TimeFormatter {
    private const val TIME_PATTERN_DEFAULT = "HH:mm"

    fun format(dateTime: ZonedDateTime, pattern: String = TIME_PATTERN_DEFAULT): String {
        return synchronized(this) {
            dateTime.withZoneSameInstant(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
        }
    }
}