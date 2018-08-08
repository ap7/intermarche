package com.intermarche.moninter.data.cache

import com.google.gson.Gson
import com.jakewharton.disklrucache.DiskLruCache
import com.jakewharton.disklrucache.DiskLruCache.Snapshot
import org.threeten.bp.Duration
import timber.log.Timber
import java.io.InputStreamReader
import java.math.BigInteger
import java.security.MessageDigest

class LRUPersistentCache<T>(private val gson: Gson,
                            private val type: Class<T>,
                            private val diskLruCache: DiskLruCache,
                            override val defaultTtl: Duration) : Cache<T> {

    companion object {
        private const val VALUE_INDEX = 0
        private const val EXPIRATION_INDEX = 1
    }

    override fun get(key: String): T? {
        val lruKey = key.toLruCacheKey()
        val snapshot: Snapshot = diskLruCache[lruKey] ?: return null.also { Timber.i("LRU cache not found for key '$lruKey' (mapped from '$key')") }
        val expiration = snapshot.getString(EXPIRATION_INDEX).toLong()
        if (expiration < System.currentTimeMillis()) {
            Timber.d("LRU cache for key '$lruKey' (mapped from '$key') was removed because ttl was expired ($expiration)")
            diskLruCache.remove(lruKey)
            return null
        }
        val source = snapshot.getInputStream(VALUE_INDEX)
        return try{
            gson.fromJson(InputStreamReader(source), type).also {
                Timber.i("LRU cache was found for key '$lruKey' (mapped from '$key')")
            }
        } catch (e: Exception) {
            Timber.w(e, "LRU cache for key '$lruKey' (mapped from '$key') seems to be corrupted and will be deleted")
            diskLruCache.remove(lruKey)
            null
        }
    }

    override fun put(key: String, value: T, ttl: Duration) {
        val lruKey = key.toLruCacheKey()
        diskLruCache.edit(lruKey).apply {
            set(VALUE_INDEX, gson.toJson(value))
            set(EXPIRATION_INDEX, (System.currentTimeMillis() + ttl.toMillis()).toString())
            commit()
        }
        Timber.i("LRU cache was written for key '$lruKey' (mapped from '$key')")
    }
}

private fun String.toLruCacheKey(): String = MessageDigest.getInstance("md5").digest(this.toByteArray())!!.let {
    BigInteger(1, it).toString(16)
}

