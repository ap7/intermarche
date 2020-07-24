package com.intermarche.moninter.data.analytics

import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.twice
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito

class TagManagerTest {

    private lateinit var tagManager: com.intermarche.moninter.analytics.TagManager
    private lateinit var tagLooper: com.intermarche.moninter.analytics.TagLooper

    @Before
    fun setUp() {
        tagLooper = mock()
        tagManager = com.intermarche.moninter.analytics.TagManager(tagLooper, mock(), mock(), mock(), mock(), isDynatraceEnabled = false, fireBaseTagManager = mock(), tagContext = mock(), contentSquareTagManager = mock())
    }

    @Test
    fun shouldSendTwoAdjustEvents() {
        //When
        tagManager.sendAdjustAddToCartEvent(5, 7, false)

        //Then
        Mockito.verify(tagLooper, twice()).sendTag(any())
    }

    @Test
    fun shouldNotSendAdjustEvents() {
        //When
        tagManager.sendAdjustAddToCartEvent(2, 2, false)

        //Then
        Mockito.verify(tagLooper, never()).sendTag(any())
    }

    @Test
    fun shouldSendOneAdjustEvent() {
        //When
        tagManager.sendAdjustAddToCartEvent(isMarketPlace = false)

        //Then
        Mockito.verify(tagLooper, once()).sendTag(any())
    }
}