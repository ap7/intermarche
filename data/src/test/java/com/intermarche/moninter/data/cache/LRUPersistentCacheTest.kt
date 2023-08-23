package com.intermarche.moninter.data.cache

import android.app.Application
import android.os.Build
import com.google.gson.Gson
import com.intermarche.moninter.utils.ignoreOnWindows
import com.jakewharton.disklrucache.DiskLruCache
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [Build.VERSION_CODES.P])
class LRUPersistentCacheTest : CommonCacheTests() {

    @Before
    fun setUp() {
        // Disable those tests on windows platform, because JakeWharton's library has known issues on Windows filesystem
        // https://github.com/JakeWharton/DiskLruCache/issues/94
        // https://github.com/JakeWharton/DiskLruCache/issues/70
        ignoreOnWindows()

        val diskLruCache = DiskLruCache.open(
            RuntimeEnvironment.application.cacheDir,
            1,
            3,
            1 * 1024 * 1024,
        )

        cache = LRUPersistentCache(
            defaultTtl = TTL.expiringTomorrow(),
            gson = Gson(),
            type = Long::class.java,
            diskLruCache = diskLruCache,
        )
    }
}
