package com.intermarche.moninter.utils

import com.google.common.truth.Truth
import com.intermarche.moninter.utils.DateFormatter.formatStringToDateOrNull
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

class DateTimeExtensionsTest {

    @Test
    fun should_parse_iso_zoned_date_time() {
        Truth.assertThat("2017-12-25T22:30:11+01:00".toZonedDateTime())
            .isEqualTo(
                ZonedDateTime.of(
                    2017,
                    12,
                    25,
                    22,
                    30,
                    11,
                    0,
                    ZoneId.of("+01:00")
                )
            )
    }

    @Test
    fun should_parse_fancy_zoned_date_time() {
        Truth.assertThat(
            "20171225T223011+0100".toZonedDateTime(
                DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmssZ")
            )
        ).isEqualTo(
            ZonedDateTime.of(
                2017,
                12,
                25,
                22,
                30,
                11,
                0,
                ZoneId.of("+01:00")
            )
        )
    }

    @Test
    fun should_parse_iso_local_date() {
        Truth.assertThat("2017-12-25".toLocalDate()).isEqualTo(
            LocalDate.of(2017, 12, 25)
        )
    }

    @Test
    fun should_parse_fancy_local_date() {
        Truth.assertThat(
            "2017/12/25".toLocalDate(
                DateTimeFormatter.ofPattern("yyyy/MM/dd")
            )
        ).isEqualTo(LocalDate.of(2017, 12, 25))
    }

    @Test
    fun should_parse_string_to_local_date() {
        Truth.assertThat(
            formatStringToDateOrNull("20171225")
        ).isEqualTo(LocalDate.of(2017, 12, 25))
    }
}
