package com.intermarche.moninter.data.cache

import org.threeten.bp.Duration
import org.threeten.bp.Instant

/**
 * A key-value store where data can be stored and retrieved with a time-to-live (ttl).
 */
interface Cache<T> {

    val defaultTtl: Duration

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
    fun put(key: String, value: T, expiration: Instant = Instant.now().plus(defaultTtl))

}