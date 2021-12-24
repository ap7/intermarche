package com.intermarche.moninter.data.cache

import com.google.common.truth.Truth
import org.junit.Test
import org.threeten.bp.Duration
import org.threeten.bp.temporal.ChronoUnit

abstract class CommonCacheTests {

    open lateinit var cache: Cache<Long>

    @Test
    fun should_get_null_when_nothing_was_stored() {
        // Given

        // When
        val value = cache.get("anyKey")

        // Then
        Truth.assertThat(value).isNull()
    }

    @Test
    fun should_retrieve_value_when_it_was_put_with_high_TTL() {
        // Given
        cache.put("myLong", 153, TTL.expiringAfter(Duration.of(1, ChronoUnit.MINUTES)))

        // When
        val value = cache.get("myLong")

        // Then
        Truth.assertThat(value).isEqualTo(153)
    }

    @Test
    fun should_retrieve_nothing_when_something_was_stored_with_another_key() {
        // Given
        cache.put("myLong", 153, TTL.expiringAfter(Duration.of(1, ChronoUnit.MINUTES)))

        // When
        val value = cache.get("myOtherLong")

        // Then
        Truth.assertThat(value).isNull()
    }

    @Test
    fun should_retrieve_nothing_when_TTL_has_expired() {
        // Given
        cache.put("myLong", 153, TTL.expiringAfter(Duration.of(1, ChronoUnit.MILLIS)))
        Thread.sleep(100)

        // When
        val value = cache.get("myLong")

        // Then
        Truth.assertThat(value).isNull()
    }

    @Test
    fun should_use_default_timeout_when_nothing_is_specified() {
        // Given
        val cache =
            InMemoryCache<Long>(defaultTtl = TTL.expiringAfter(Duration.of(1, ChronoUnit.SECONDS)))
        cache.put("myLong", 153)

        // When 1
        val value = cache.get("myLong")

        // Then 1
        Truth.assertThat(value).isEqualTo(153)

        // When 2
        Thread.sleep(1001)

        // Then 2
        val newValue = cache.get("myLong")
        Truth.assertThat(newValue).isNull()
    }

    @Test
    fun should_delete_an_entry_when_it_was_inserted() {
        // Given
        cache.put("myLong", 153, TTL.expiringAfter(Duration.of(1, ChronoUnit.HOURS)))

        // When
        cache.drop("myLong")

        val data = cache.get("myLong")

        // Then
        Truth.assertThat(data).isNull()
    }
}
