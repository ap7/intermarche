package com.intermarche.moninter.data.utils

import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

fun String.toZonedDateTime(formatter: DateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME): ZonedDateTime = ZonedDateTime.parse(this, formatter)