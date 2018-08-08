package com.intermarche.moninter.data.cache

import org.junit.Before
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.Duration

@RunWith(MockitoJUnitRunner::class)
class InMemoryCacheTest : CommonCacheTests() {

    @Before
    fun setUp() {
        cache = InMemoryCache(defaultTtl = Duration.ZERO)
    }

}