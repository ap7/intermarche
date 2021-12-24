package com.intermarche.moninter.data.cache

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.Duration
import org.threeten.bp.temporal.ChronoUnit

@RunWith(MockitoJUnitRunner::class)
class NoCacheTest {

    @Test
    fun should_get_nothing_when_data_was_inserted() {
        // Given
        val noCache = noCache<Long>()

        noCache.put("anyKey", 18L, TTL.expiringAfter(Duration.of(1, ChronoUnit.HOURS)))

        // When
        val result = noCache.get("anyKey")

        // Then
        assertThat(result).isNull()
    }
}
