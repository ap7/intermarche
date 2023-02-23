package com.intermarche.moninter.utils

import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

@Suppress("TooGenericExceptionCaught", "SwallowedException")
fun LocalDate.formatTodayTomorrowDate(): String {
    val today = LocalDate.now().toEpochDay()

    return try {
        when (toEpochDay()) {
            today -> MonInterApplication.getStringI18N(R.string.delivery_card_timeslots_date_today)
            today + 1 -> MonInterApplication.getStringI18N(R.string.delivery_card_timeslots_date_tomorrow)
            else -> format(
                DateTimeFormatter.ofPattern(
                    MonInterApplication.getStringI18N(R.string.delivery_card_timeslots_date_formatter)
                )
            )
        }
    } catch (e: Exception) {
        toString()
    }
}

@Suppress("TooGenericExceptionCaught", "SwallowedException")
fun ZonedDateTime.formatTime(): String {
    return try {
        format(
            DateTimeFormatter.ofPattern(
                MonInterApplication.getStringI18N(R.string.delivery_card_timeslots_time_formatter)
            )
        )
    } catch (e: Exception) {
        toLocalTime().toString()
    }
}

@Suppress("TooGenericExceptionCaught", "SwallowedException")
fun ZonedDateTime.formatDateTimeWeekDay(): String {
    return try {
        format(
            DateTimeFormatter.ofPattern(
                MonInterApplication.getStringI18N(R.string.timeslots_drive24_datetime_formatter)
            )
        )
    } catch (e: Exception) {
        toString()
    }
}
