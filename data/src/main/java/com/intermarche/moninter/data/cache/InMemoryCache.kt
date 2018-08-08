package com.intermarche.moninter.data.cache

import org.threeten.bp.Duration
import java.util.concurrent.ConcurrentHashMap

/**
 * A cache that stores data in-memory. Data is lost when JVM is destroyed.
 */
class InMemoryCache<T>(override val defaultTtl: Duration) : Cache<T> {

    private val store = ConcurrentHashMap<String, Pair<T, Long>>()

    override fun get(key: String): T? {
        val (value, expiration) = store[key] ?: return null

        if (expiration < System.currentTimeMillis()) {
            store.remove(key)
            return null
        }

        return value
    }

    override fun put(key: String, value: T, ttl: Duration) {
        val expiresAt = ttl.toMillis() + System.currentTimeMillis()
        store[key] = value to expiresAt
    }
}