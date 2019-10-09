package com.intermarche.moninter.data.cache

import com.google.gson.Gson
import com.jakewharton.disklrucache.DiskLruCache
import com.jakewharton.disklrucache.DiskLruCache.Snapshot
import timber.log.Timber
import java.io.InputStreamReader
import java.math.BigInteger
import java.security.MessageDigest

class LRUPersistentCache<T>(private val gson: Gson,
                            private val type: Class<T>,
                            private val diskLruCache: DiskLruCache,
                            override val defaultTtl: TTL,
                            val neverExpire: Boolean = false) : Cache<T> {

    companion object {
        private const val VALUE_INDEX = 0
        private const val EXPIRATION_INDEX = 1
    }

    override fun get(key: String): T? {
        val lruKey = key.toLruCacheKey()
        val snapshot: Snapshot = diskLruCache[lruKey]
                ?: return null.also { Timber.i("LRU cache not found for type '${type.canonicalName}' and key '$lruKey' (mapped from '$key')") }
        if (!neverExpire) {
            val expiration = snapshot.getString(EXPIRATION_INDEX).toLong()
            if (expiration < System.currentTimeMillis()) {
                Timber.d("LRU cache for type '${type.canonicalName}' and key '$lruKey' (mapped from '$key') was removed because ttl was expired ($expiration)")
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
            Timber.w(e, "LRU cache for type '${type.canonicalName}' and key '$lruKey' (mapped from '$key') seems to be corrupted and will be deleted")
            diskLruCache.remove(lruKey)
            null
        }
    }

    override fun put(key: String, value: T, ttl: TTL) {
        val lruKey = key.toLruCacheKey()
        diskLruCache.edit(lruKey).apply {
            set(VALUE_INDEX, gson.toJson(value))
            set(EXPIRATION_INDEX, ttl.expirationEpochMillis().toString())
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

}

