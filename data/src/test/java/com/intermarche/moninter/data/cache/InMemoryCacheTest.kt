package com.intermarche.moninter.data.cache

import org.junit.Before
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class InMemoryCacheTest : CommonCacheTests() {

    @Before
    fun setUp() {
        cache = InMemoryCache(defaultTtl = TTL.expiringTomorrow())
    }

}