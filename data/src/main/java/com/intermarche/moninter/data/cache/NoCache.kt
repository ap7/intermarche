package com.intermarche.moninter.data.cache

import org.threeten.bp.Instant

/**
 * No cache.
 */
private object NoCache : Cache<Any> {
    override val defaultTtl: TTL = TTL.expiringAt(Instant.EPOCH)

    override fun get(key: String): Any? = null

    override fun put(key: String, value: Any, ttl: TTL) {}

    override fun drop(key: String) {}
    override fun clear() {
    }
}

@Suppress("UNCHECKED_CAST")
fun <T> noCache(): Cache<T> = NoCache as Cache<T>
