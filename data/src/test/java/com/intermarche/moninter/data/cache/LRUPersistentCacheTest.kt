package com.intermarche.moninter.data.cache

import com.google.gson.Gson
import com.intermarche.moninter.data.BuildConfig
import com.jakewharton.disklrucache.DiskLruCache
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.threeten.bp.Duration

@RunWith(RobolectricTestRunner::class)
class LRUPersistentCacheTest : CommonCacheTests() {

    @Before
    fun setUp() {
        val diskLruCache = DiskLruCache.open(
                RuntimeEnvironment.application.cacheDir,
                BuildConfig.VERSION_CODE,
                2,
                1 * 1024 * 1024
        )

        cache = LRUPersistentCache(defaultTtl = Duration.ZERO, gson = Gson(), type = Long::class.java, diskLruCache = diskLruCache)
    }

}