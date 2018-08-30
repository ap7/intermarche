package com.intermarche.moninter.data.cache

import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.threeten.bp.Instant
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.temporal.TemporalAmount

/**
 * A key-value store where data can be stored and retrieved with a time-to-live (ttl).
 */
interface Cache<T> {

    val defaultTtl: TTL

    /**
     * Get the stored value if available.
     */
    fun get(key: String): T?

    /**
     * Put the stored value in cache with the given ttl
     * @param key the key to store the value
     * @param value the value to be stored
     * @param expiration the time at which the value expires
     */
    fun put(key: String, value: T, ttl: TTL = defaultTtl)

    /**
     * Drop an entry from the cache.
     */
    fun drop(key: String)
}

/**
 * Represents the time to live of a cache.
 */
class TTL private constructor(val expiration: Instant) {

    fun expirationEpochMillis() = expiration.toEpochMilli()

    companion object {
        /**
         * Creates a TTL that expires tomorrow at midnight (French Timezone)
         */
        fun expiringTomorrow(): TTL = TTL(ZonedDateTime.now(ZONE_ID_PARIS)
                                                  .plusDays(1)
                                                  .withHour(0)
                                                  .withMinute(0)
                                                  .withSecond(0)
                                                  .withNano(0)
                                                  .toInstant())

        /**
         * Creates a TTL that expires after a certain amount of time
         */
        fun expiringAfter(duration: TemporalAmount) = TTL(Instant.now().plus(duration))

        /**
         * Creates a TTL that expires at the given instant
         */
        fun expiringAt(instant: Instant) = TTL(instant)

        /**
         * Expires on next hour.
         */
        fun expiringOnNextHour(): TTL = TTL(ZonedDateTime.now(ZONE_ID_PARIS)
                                                    .plusHours(1)
                                                    .withMinute(0)
                                                    .withSecond(0)
                                                    .withNano(0)
                                                    .toInstant())
    }
}