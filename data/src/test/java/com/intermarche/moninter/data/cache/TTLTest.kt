package com.intermarche.moninter.data.cache

import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.junit.Test
import org.threeten.bp.Duration
import org.threeten.bp.Instant
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.temporal.ChronoUnit

class TTLTest {

    @Test
    fun should_get_tomorrow_at_midnight() {
        // Given

        // When
        val ttl = TTL.expiringTomorrow()

        // Then
        val tomorrow = ZonedDateTime.ofInstant(ttl.expiration(), ZONE_ID_PARIS)
        Truth.assertThat(tomorrow.toLocalDate().minusDays(1)).isEqualTo(LocalDate.now())
        Truth.assertThat(tomorrow.toLocalTime()).isEqualTo(LocalTime.of(0, 0, 0, 0))

    }

    @Test
    fun should_get_instant_plus_duration_when_using_expiresAfter() {
        // Given

        // When
        val ttl = TTL.expiringAfter(Duration.of(1, ChronoUnit.SECONDS))

        // Then
        assertThat(ttl.expirationEpochMillis() - System.currentTimeMillis()).apply {
            isLessThan(1001)
            isGreaterThan(900)
        }

    }

    @Test
    fun should_get_instant_when_using_frorInstant() {
        // Given
        val instant = Instant.now()

        // When
        val expiringAt = TTL.expiringAt(instant)

        // Then
        assertThat(expiringAt.expiration()).isEqualTo(instant)

    }

    @Test
    fun should_next_hour_when_using_onNextHour() {
        // Given

        // When
        val expiringAt = TTL.expiringOnNextHour()

        // Then
        val expiration = ZonedDateTime.ofInstant(expiringAt.expiration(), ZONE_ID_PARIS)
        assertThat(Duration.between(ZonedDateTime.now(), expiration).toMinutes()).apply {
            isGreaterThan(0)
            isLessThan(60)
        }

    }
}