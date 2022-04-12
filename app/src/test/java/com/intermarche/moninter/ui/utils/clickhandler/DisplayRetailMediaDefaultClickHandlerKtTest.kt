package com.intermarche.moninter.ui.utils.clickhandler

import android.content.Context
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.ui.search.SearchViewModelTest.Companion.expectedDisplay
import com.intermarche.moninter.utils.mock
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class DisplayRetailMediaDefaultClickHandlerKtTest {

    @Test
    fun should_call_click_tags_when_the_banner_is_clicked() {
        val testFormat = DisplayFormat(
            retailMediaAd = RetailMediaAd(
                bannerImageUrl = "imageUrl2",
                retailMediaPlacement = expectedDisplay,
                impressionTrackers = emptyList(),
                clickTrackers = listOf("url1", "url2"),
                brandImageUrl = null
            )
        )
        val tagManager = mock<TagManager>()
        val context = mock<Context>()
        val fromCalled = mock<TagManager.RetailMediaFromCalled>()
        testFormat.handleDisplayRetailMediaClick(
            context = context,
            tagManager = tagManager,
            shopId = "12",
            fromCalled = fromCalled,
            auctionId = null
        )
        BDDMockito.verify(tagManager)
            .sendRetailMediaClick(testFormat.retailMediaAd, fromCalled)
    }
}
