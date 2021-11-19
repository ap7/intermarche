package com.intermarche.moninter.data.cache

import com.google.gson.Gson
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.utils.toZonedDateTime
import com.jakewharton.disklrucache.DiskLruCache
import timber.log.Timber
import java.io.InputStreamReader
import java.math.BigInteger
import java.security.MessageDigest

class LRUPersistentCache<T>(private val gson: Gson,
                            private val type: Class<T>,
                            private val diskLruCache: DiskLruCache,
                            override val defaultTtl: TTL,
                            val shouldExpire: Boolean = true) : Cache<T> {

    companion object {
        private const val VALUE_INDEX = 0
        private const val EXPIRATION_INDEX = 1
        private const val TIME_STAMP_INDEX = 2
    }

    override fun get(key: String): T? {
        val lruKey = key.toLruCacheKey()
        return diskLruCache[lruKey]?.use { snapshot ->
            val lastClearTimeStamp = diskLruCache[getClearKey()]?.use {
                it.getString(VALUE_INDEX)?.toLongOrNull()
            }
            val timeStamp = snapshot.getString(TIME_STAMP_INDEX)?.toLong()
                    ?: System.currentTimeMillis()
            lastClearTimeStamp?.let {
                if (timeStamp < it) {
                    diskLruCache.remove(lruKey)
                    return null
                }
            }
            if (shouldExpire) {
                val expiration = snapshot.getString(EXPIRATION_INDEX).toLong()
                if (expiration < System.currentTimeMillis()) {
                    Timber.d("LRU cache for type '${type.canonicalName}' and key '$lruKey' (mapped from '$key') was removed because ttl was expired (${expiration.toZonedDateTime()})")
                    diskLruCache.remove(lruKey)
                    return null
                }
            }
            val source = snapshot.getInputStream(VALUE_INDEX)
            return try {
                gson.fromJson(InputStreamReader(source), type).also {
                    Timber.i("LRU cache was found for type '${type.canonicalName}' and key '$lruKey' (mapped from '$key')")
                }
            } catch (e: Exception) {
                Timber.w(
                        e,
                        "LRU cache for type '${type.canonicalName}' and key '$lruKey' (mapped from '$key') seems to be corrupted and will be deleted"
                )
                diskLruCache.remove(lruKey)
                null
            }
        }
                ?: return null.also { Timber.i("LRU cache not found for type '${type.canonicalName}' and key '$lruKey' (mapped from '$key')") }
    }

    override fun put(key: String, value: T, ttl: TTL) {

        val lruKey = key.toLruCacheKey()
        diskLruCache.edit(lruKey)?.apply {
            set(VALUE_INDEX, gson.toJson(value))
            set(EXPIRATION_INDEX, ttl.expirationEpochMillis().toString())
            set(TIME_STAMP_INDEX, System.currentTimeMillis().toString())
            commit()
        }
        Timber.i("LRU cache was written for type '${type.canonicalName}' and key '$lruKey' (mapped from '$key')")
    }

    override fun drop(key: String) {
        val lruKey = key.toLruCacheKey()
        if (diskLruCache.remove(lruKey)) {
            Timber.i("Key was deleted from LRU cache for type '${type.canonicalName}' and key '$lruKey' (mapped from '$key')")
        } else {
            Timber.i("No key was found in LRU cache for type '${type.canonicalName}' and key '$lruKey' (mapped from '$key')")
        }
    }

    /**
     * Several constraints motivate this method :
     * - LRU key must match [a-z0-9_-]{1,120} => md5 will do
     * - several [LRUPersistentCache] instances may use the same [DiskLruCache], then keys should be prefixed with the
     * realm of this cache. The [type] is a good candidate, but if it is not appropriate, one should add a new property
     * for this class to declare a vault.
     */
    private fun String.toLruCacheKey(): String {
        val keyToHash = "${type.canonicalName}:$this"

        return MessageDigest.getInstance("sha256").digest(keyToHash.toByteArray())!!.let {
            BigInteger(1, it).toString(16)
        }
    }

    private fun  getClearKey ():String {
        val key = "${type.simpleName.lowercase().toSlugify()}_clear"
        return if (key.length > 64) key.substring(0, 63) else key
    }

    override fun clear() {
        diskLruCache.edit(getClearKey())?.apply {
            set(VALUE_INDEX,gson.toJson(System.currentTimeMillis()))
            set(EXPIRATION_INDEX, defaultTtl.expirationEpochMillis().toString())
            set(TIME_STAMP_INDEX,System.currentTimeMillis().toString())
            commit()
        }
     }
}
