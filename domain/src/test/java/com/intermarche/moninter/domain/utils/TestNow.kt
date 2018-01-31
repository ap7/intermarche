package com.intermarche.moninter.domain.utils

import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime

class TestNow(private val zonedDateTime: ZonedDateTime = ZonedDateTime.now()) : Now {

    override fun zonedDateTime(): ZonedDateTime = zonedDateTime
    override fun localDate(): LocalDate = zonedDateTime.toLocalDate()
    override fun localTime(): LocalTime = zonedDateTime.toLocalTime()
    override fun localDateTime(): LocalDateTime = zonedDateTime.toLocalDateTime()
}

