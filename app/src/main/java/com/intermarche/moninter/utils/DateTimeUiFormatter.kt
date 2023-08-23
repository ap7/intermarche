package com.intermarche.moninter.utils

import com.intermarche.moninter.R
import com.intermarche.moninter.system.AndroidResources
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

@Suppress("TooGenericExceptionCaught", "SwallowedException")
fun LocalDate.formatTodayTomorrowDate(resources: AndroidResources): String {
    val today = LocalDate.now().toEpochDay()

    return try {
        when (toEpochDay()) {
            today -> resources.getString(R.string.delivery_card_timeslots_date_today)
            today + 1 -> resources.getString(R.string.delivery_card_timeslots_date_tomorrow)
            else -> format(
                DateTimeFormatter.ofPattern(
                    resources.getString(R.string.delivery_card_timeslots_date_formatter),
                ),
            )
        }
    } catch (e: Exception) {
        toString()
    }
}

@Suppress("TooGenericExceptionCaught", "SwallowedException")
fun ZonedDateTime.formatTime(resources: AndroidResources): String {
    return try {
        format(
            DateTimeFormatter.ofPattern(
                resources.getString(R.string.delivery_card_timeslots_time_formatter),
            ),
        )
    } catch (e: Exception) {
        toLocalTime().toString()
    }
}

@Suppress("TooGenericExceptionCaught", "SwallowedException")
fun ZonedDateTime.formatTimeStandalone(resources: AndroidResources): String {
    return try {
        format(
            DateTimeFormatter.ofPattern(
                resources.getString(R.string.time_standalone_formatter),
            ),
        )
    } catch (e: Exception) {
        toLocalTime().toString()
    }
}

@Suppress("TooGenericExceptionCaught", "SwallowedException")
fun ZonedDateTime.formatDateTimeWeekDay(resources: AndroidResources): String {
    return try {
        format(
            DateTimeFormatter.ofPattern(
                resources.getString(R.string.timeslots_drive24_datetime_formatter),
            ),
        )
    } catch (e: Exception) {
        toString()
    }
}
