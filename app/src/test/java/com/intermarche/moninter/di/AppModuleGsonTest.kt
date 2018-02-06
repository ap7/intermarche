package com.intermarche.moninter.di

import com.google.common.truth.Truth
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.mock
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime
import org.threeten.bp.OffsetDateTime
import org.threeten.bp.ZoneOffset
import org.threeten.bp.ZonedDateTime

class AppModuleGsonTest {

    @Test
    fun should_read_zoned_and_offset_date_time_correctly_when_format_matches() {
        // Given
        val gson = AppModule(mock()).provideGson()

        // When
        val zonedDateTime = gson.fromJson("\"2018-02-05T10:56:00+01:00\"", ZonedDateTime::class.java)
        val offsetDateTime = gson.fromJson("\"2018-02-05T10:56:00+01:00\"", OffsetDateTime::class.java)

        // Then
        Truth.assertThat(zonedDateTime.toInstant()).isEqualTo(ZonedDateTime.of(2018, 2, 5, 10, 56, 0, 0, ZONE_ID_PARIS).toInstant())
        Truth.assertThat(offsetDateTime).isEqualTo(OffsetDateTime.of(2018, 2, 5, 10, 56, 0, 0, ZoneOffset.ofHours(1)))
    }

    @Test
    fun should_read_local_date_time_correctly_when_format_matches() {
        // Given
        val gson = AppModule(mock()).provideGson()

        // When
        val localDateTime = gson.fromJson("\"2018-02-05T10:56:00\"", LocalDateTime::class.java)

        // Then
        Truth.assertThat(localDateTime).isEqualTo(LocalDateTime.of(2018, 2, 5, 10, 56, 0))
    }

    @Test
    fun should_read_local_date_correctly_when_format_matches() {
        // Given
        val gson = AppModule(mock()).provideGson()

        // When
        val localDate = gson.fromJson("\"2018-02-05\"", LocalDate::class.java)

        // Then
        Truth.assertThat(localDate).isEqualTo(LocalDate.of(2018, 2, 5))
    }

    @Test
    fun should_read_local_time_correctly_when_format_matches() {
        // Given
        val gson = AppModule(mock()).provideGson()

        // When
        val localTime = gson.fromJson("\"10:56:00\"", LocalTime::class.java)


        // Then
        Truth.assertThat(localTime).isEqualTo(LocalTime.of(10, 56, 0))
    }

    @Test
    fun should_format_offset_and_zonedDateTime_as_offset_time_when_non_null_date_provided() {
        // Given
        val gson = AppModule(mock()).provideGson()

        // When
        val zoneFormatted = gson.toJson(ZonedDateTime.of(2018, 2, 5, 11, 36, 0, 0, ZONE_ID_PARIS))
        val offsetFormatted = gson.toJson(OffsetDateTime.of(2018, 2, 5, 11, 36, 0, 0, ZoneOffset.ofHours(1)))

        // Then
        Truth.assertThat(zoneFormatted).isEqualTo("\"2018-02-05T11:36:00+01:00\"")
        Truth.assertThat(offsetFormatted).isEqualTo("\"2018-02-05T11:36:00+01:00\"")
    }

    @Test
    fun should_format_localDateTime_correctly_when_non_null_date_provided() {
        // Given
        val gson = AppModule(mock()).provideGson()

        // When
        val formatted = gson.toJson(LocalDateTime.of(2018, 2, 5, 11, 36, 0))

        // Then
        Truth.assertThat(formatted).isEqualTo("\"2018-02-05T11:36:00\"")
    }

    @Test
    fun should_format_localDate_correctly_when_non_null_date_provided() {
        // Given
        val gson = AppModule(mock()).provideGson()

        // When
        val formatted = gson.toJson(LocalDate.of(2018, 2, 5))

        // Then
        Truth.assertThat(formatted).isEqualTo("\"2018-02-05\"")
    }

    @Test
    fun should_format_localTime_correctly_when_non_null_date_provided() {
        // Given
        val gson = AppModule(mock()).provideGson()

        // When
        val formatted = gson.toJson(LocalTime.of(11, 36, 0))

        // Then
        Truth.assertThat(formatted).isEqualTo("\"11:36:00\"")
    }


}