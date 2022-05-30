package com.intermarche.moninter.domain.retailmedia

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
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

    @Mock
    lateinit var productSearchRepository: ProductSearchRepository
    lateinit var useCase: RetailMediaUseCase

    @OptIn(ExperimentalCoroutinesApi::class)
    val backgroundDisptacher = UnconfinedTestDispatcher()

    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @ExperimentalCoroutinesApi
    @Before
    fun setup() {
        useCase = RetailMediaUseCase(
            retailMediaRepository,
            productSearchRepository,
            storesManager,
            shopRepository,
            uniqueIdGenerator,
            backgroundDispatcher = backgroundDisptacher
        )
    }

    @Test
    fun should_drop_display_when_image_is_empty() {
        given(retailMediaRepository.fetchAds(any())).willReturn(
            Single.just(
                Optional(
                    Data().expectedDisplay.copy(brandImageUrl = null, bannerImageUrl = null)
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
                    Data().expectedDisplay.copy(callToAction = null)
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

    @ExperimentalCoroutinesApi
    @Test
    fun should_drop_quadriptique_when_brand_image_is_null() {
        runTest(backgroundDisptacher) {
            given(retailMediaRepository.fetchAds(any())).willReturn(
                Single.just(
                    Optional(
                        Data().excetQuadriptique.copy(brandImageUrl = null)
                    )
                )
            )

            val quadriptiqueActual = useCase.fetchAdsQuadriptiqueHome(
                RetailMediaRequest(placementID = 1),
                "1"
            )
            Truth.assertThat(quadriptiqueActual).isNull()
        }
    }

    @ExperimentalCoroutinesApi
    @Test
    fun should_drop_quadriptique_when_brand_image_is_blank() {
        runTest(backgroundDisptacher) {
            given(retailMediaRepository.fetchAds(any())).willReturn(
                Single.just(
                    Optional(
                        Data().excetQuadriptique.copy(brandImageUrl = "")
                    )
                )
            )

            val quadriptiqueActual = useCase.fetchAdsQuadriptiqueHome(
                RetailMediaRequest(placementID = 1),
                "1"
            )
            Truth.assertThat(quadriptiqueActual).isNull()
        }
    }

    @ExperimentalCoroutinesApi
    @Test
    fun should_drop_quadriptique_when_template_is_not_good() {
        runTest(backgroundDisptacher) {
            given(retailMediaRepository.fetchAds(any())).willReturn(
                Single.just(
                    Optional(
                        Data().excetQuadriptique.copy(template = TEMPLATE_RETAIL_MEDIA.DIPTIQUE)
                    )

                )
            )

            val quadriptiqueActual = useCase.fetchAdsQuadriptiqueHome(
                RetailMediaRequest(placementID = 1),
                "1"
            )
            Truth.assertThat(quadriptiqueActual).isNull()
        }
    }

    @ExperimentalCoroutinesApi
    @Test
    fun should_quadriptique_is_null_when_throw_error() {
        runTest(backgroundDisptacher) {
            given(retailMediaRepository.fetchAds(any())).willReturn(
                Single.just(
                    Optional(
                        Data().excetQuadriptique.copy(
                            template = TEMPLATE_RETAIL_MEDIA.QUADRIPTIQUE,
                            callToAction = null
                        )
                    )
                )
            )
            given(productSearchRepository.getProductsByEans(any(), any()))
                .willReturn(Single.error(Throwable("fake throw")))
            given(productSearchRepository.getProductsByEans(any(), any()))
                .willReturn(Single.error(Throwable("fake throw")))

            val quadriptiqueActual = useCase.fetchAdsQuadriptiqueHome(
                RetailMediaRequest(placementID = 1),
                "1"
            )

            Truth.assertThat(quadriptiqueActual).isNull()
        }
    }

    @ExperimentalCoroutinesApi
    @Test
    @Suppress("LongMethod")
    fun should_get_quadriptique_with_right_products() {
        runTest(backgroundDisptacher) {
            val data = Data()
            given(retailMediaRepository.fetchAds(any())).willReturn(
                Single.just(
                    Optional(
                        Data().excetQuadriptique
                            .copy(
                                template = TEMPLATE_RETAIL_MEDIA.QUADRIPTIQUE,
                                callToAction = null
                            )
                    )
                )
            )
            given(
                productSearchRepository.getProductsByEans(
                    "1",
                    listOf("1", "2", "3", "5", "6", "7")
                )
            )
                .willReturn(
                    Single.just(
                        listOf(
                            data.product.copy(stock = 0, idProduit = "1"),
                            data.product.copy(stock = 12, idProduit = "2"),
                            data.product.copy(stock = 1, idProduit = "3"),
                            data.product.copy(stock = 0, idProduit = "5"),
                            data.product.copy(stock = 0, idProduit = "6"),
                            data.product.copy(stock = 1, idProduit = "7")
                        )
                    )
                )

            val quadriptiqueActual = useCase.fetchAdsQuadriptiqueHome(
                RetailMediaRequest(placementID = 1),
                "1"
            )

            Truth.assertThat(quadriptiqueActual?.products?.map { it.idProduit })
                .isEqualTo(listOf("2", "7"))
        }
    }

    @ExperimentalCoroutinesApi
    @Test
    @Suppress("LongMethod")
    fun should_quadriptique_null_when_all_products_no_available() {
        runTest(backgroundDisptacher) {
            val data = Data()
            given(retailMediaRepository.fetchAds(any())).willReturn(
                Single.just(
                    Optional(
                        Data().excetQuadriptique
                            .copy(
                                template = TEMPLATE_RETAIL_MEDIA.QUADRIPTIQUE,
                                callToAction = null
                            )
                    )
                )
            )
            given(productSearchRepository.getProductsByEans("1", listOf("1", "2", "3")))
                .willReturn(
                    Single.just(
                        listOf(
                            data.product.copy(stock = 0, idProduit = "1"),
                            data.product.copy(stock = 12, idProduit = "2"),
                            data.product.copy(
                                stock = 1,
                                isAvailableInStore = false,
                                idProduit = "3"
                            )
                        )
                    )
                )
            given(productSearchRepository.getProductsByEans("1", listOf("5", "6", "7")))
                .willReturn(
                    Single.just(
                        listOf(
                            data.product.copy(
                                stock = 10,
                                isAvailableInStore = false,
                                idProduit = "5"
                            ),
                            data.product.copy(stock = 0, idProduit = "6"),
                            data.product.copy(stock = 0, idProduit = "7")
                        )
                    )
                )
            val quadriptiqueActual = useCase.fetchAdsQuadriptiqueHome(
                RetailMediaRequest(placementID = 1),
                "1"
            )

            Truth.assertThat(quadriptiqueActual).isNull()
        }
    }
}
