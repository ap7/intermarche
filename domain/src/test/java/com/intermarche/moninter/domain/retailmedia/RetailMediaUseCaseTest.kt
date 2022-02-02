package com.intermarche.moninter.domain.retailmedia

import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner.Silent::class)
class RetailMediaUseCaseTest {
    @Mock
    lateinit var retailMediaRepository: RetailMediaRepository

    @Mock
    lateinit var storesManager: UserStoresManager

    @Mock
    lateinit var shopRepository: ShopRepository

    @Mock
    lateinit var uniqueIdGenerator: UniqueIdGenerator
    lateinit var useCase: RetailMediaUseCase

    @Before
    fun setup() {
        useCase = RetailMediaUseCase(
            retailMediaRepository,
            mock(),
            storesManager,
            shopRepository,
            uniqueIdGenerator
        )
    }

    @Test
    fun should_drop_display_when_image_is_empty() {
        given(retailMediaRepository.fetchAds(any())).willReturn(
            Single.just(
                Optional(
                    RetailMediaAd(
                        brandImageUrl = null,
                        bannerImageUrl = null,
                        clickTrackers = emptyList(),
                        retailMediaPlacement = Data().expectedDisplay,
                        impressionTrackers = emptyList()
                    )
                )
            )
        )
        useCase.fetchAds(
            retailMediaRequest = listOf(
                RetailMediaRequest(
                    placementID = 1,
                    searchKeyword = "soda"
                )
            )
        )
            .test()
            .assertValueAt(0) {
                !it.isPresent
            }
    }

    @Test
    fun should_drop_display_when_shop_id_is_empty() {
        given(retailMediaRepository.fetchAds(any())).willReturn(
            Single.just(
                Optional(
                    RetailMediaAd(
                        brandImageUrl = null,
                        bannerImageUrl = "image",
                        clickTrackers = emptyList(),
                        retailMediaPlacement = Data().expectedDisplay.copy(
                            callToAction = null
                        ),
                        impressionTrackers = emptyList()
                    )
                )
            )
        )
        useCase.fetchAds(
            retailMediaRequest = listOf(
                RetailMediaRequest(
                    placementID = 1,
                    searchKeyword = "soda"
                )
            )
        )
            .test()
            .assertValueAt(0) {
                !it.isPresent
            }
    }
}
