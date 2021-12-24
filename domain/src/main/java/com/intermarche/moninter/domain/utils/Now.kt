package com.intermarche.moninter.domain.utils

import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime

interface Now {
    fun zonedDateTime(): ZonedDateTime
    fun localDate(): LocalDate
    fun localTime(): LocalTime
    fun localDateTime(): LocalDateTime
}

class DefaultNow : Now {
    override fun zonedDateTime(): ZonedDateTime = ZonedDateTime.now()
    override fun localDate(): LocalDate = LocalDate.now()
    override fun localTime(): LocalTime = LocalTime.now()
    override fun localDateTime(): LocalDateTime = LocalDateTime.now()
}
