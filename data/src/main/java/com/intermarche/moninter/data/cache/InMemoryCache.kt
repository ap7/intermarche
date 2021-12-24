package com.intermarche.moninter.data.cache

import java.util.concurrent.ConcurrentHashMap

/**
 * A cache that stores data in-memory. Data is lost when JVM is destroyed.
 */
class InMemoryCache<T>(override val defaultTtl: TTL) : Cache<T> {

    private val store = ConcurrentHashMap<String, Pair<T, Long>>()

    override fun get(key: String): T? {
        val (value, expiration) = store[key] ?: return null

        if (expiration < System.currentTimeMillis()) {
            store.remove(key)
            return null
        }

        return value
    }

    override fun put(key: String, value: T, ttl: TTL) {
        store[key] = value to ttl.expirationEpochMillis()
    }

    override fun drop(key: String) {
        store.remove(key)
    }

    override fun clear() {
        store.clear()
    }
}
