package com.intermarche.moninter.ui.account.legal.notice.ui

import com.google.common.truth.Truth
import org.junit.Before
import org.junit.Test

class LegalNoticeMapperImplTest {

    private lateinit var mapper: LegalNoticeMapperImpl

    @Before
    fun setUp() {
        mapper = LegalNoticeMapperImpl()
    }

    @Test
    fun testMap() {
        val fakeItmCgvUrl = "itmCgvUrl"
        val fakeMarketPlaceCguUrl = "marketPlaceCguUrl"

        val items =
            mapper.map(itmCgvUrl = fakeItmCgvUrl, marketPlaceCguUrl = fakeMarketPlaceCguUrl)
        Truth.assertThat(items).hasSize(3)
        Truth.assertThat(items.map { it.action }).containsExactly(
            LegalNoticeAction.NavigateToWebTab(
                fakeItmCgvUrl,
                LegalNoticeAction.WebLegalNoticeType.ITM,
            ),
            LegalNoticeAction.NavigateToWebTab(
                fakeMarketPlaceCguUrl,
                LegalNoticeAction.WebLegalNoticeType.MKP,
            ),
            LegalNoticeAction.NavigateToCguFid(
                LegalNoticeAction.WebLegalNoticeType.FID,
            ),
        )
    }
}
