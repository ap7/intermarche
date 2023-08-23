package com.intermarche.moninter.domain.retailmedia

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.CoroutinesTestRule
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
            backgroundDispatcher = backgroundDisptacher,
        )
        given(storesManager.getStoreOrError()).willReturn(
            Single.just(
                com.intermarche.moninter.domain.store.Data.store.copy(
                    id = "1",
                ),
            ),
        )
    }

    @Test
    fun should_drop_display_when_image_is_empty() {
        given(retailMediaRepository.fetchAds(listOf(any()))).willReturn(
            Single.just(
                listOf(
                    Data().expectedDisplay.copy(brandImageUrl = null, bannerImageUrl = null),
                ),
            ),
        )
        useCase.fetchAds(
            retailMediaRequest = listOf(
                RetailMediaRequest(
                    placementID = 1,
                    searchKeyword = "soda",
                ),
            ),
        )
            .test()
            .assertOf {
                it.isTerminated && it.valueCount() == 0
            }
    }

    @Test
    fun should_drop_display_when_shop_id_is_empty() {
        given(retailMediaRepository.fetchAds(listOf(any()))).willReturn(
            Single.just(
                listOf(
                    Data().expectedDisplay.copy(callToAction = null),
                ),
            ),
        )

        useCase.fetchAds(
            retailMediaRequest = listOf(
                RetailMediaRequest(
                    placementID = 1,
                    searchKeyword = "soda",
                ),
            ),
        )
            .test()
            .assertOf {
                it.isTerminated && it.valueCount() == 0
            }
    }

    @ExperimentalCoroutinesApi
    @Test
    fun should_drop_quadriptique_when_brand_image_is_null() {
        runTest(backgroundDisptacher) {
            given(retailMediaRepository.fetchAds(any())).willReturn(
                Single.just(
                    listOf(
                        Data().excetQuadriptique.copy(brandImageUrl = null),
                    ),
                ),
            )

            val quadriptiqueActual = useCase.fetchAdsQuadriptiqueHome(
                RetailMediaRequest(placementID = 1),
                "1",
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
                    listOf(
                        Data().excetQuadriptique.copy(brandImageUrl = ""),
                    ),
                ),
            )

            val quadriptiqueActual = useCase.fetchAdsQuadriptiqueHome(
                RetailMediaRequest(placementID = 1),
                "1",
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
                    listOf(
                        Data().excetQuadriptique.copy(template = TemplateRetailMediaFormat.DIPTIQUEV1),
                    ),

                ),
            )

            val quadriptiqueActual = useCase.fetchAdsQuadriptiqueHome(
                RetailMediaRequest(placementID = 1),
                "1",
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
                    listOf(
                        Data().excetQuadriptique.copy(
                            template = TemplateRetailMediaFormat.QUADRIPTIQUE,
                            callToAction = null,
                        ),
                    ),
                ),
            )
            given(productSearchRepository.getProductsByEans(any(), any()))
                .willReturn(Single.error(Throwable("fake throw")))
            given(productSearchRepository.getProductsByEans(any(), any()))
                .willReturn(Single.error(Throwable("fake throw")))

            val quadriptiqueActual = useCase.fetchAdsQuadriptiqueHome(
                RetailMediaRequest(placementID = 1),
                "1",
            )

            Truth.assertThat(quadriptiqueActual).isNull()
        }
    }

    @ExperimentalCoroutinesApi
    @Test
    fun should_quadriptique_is_null_when_throw_error_repo() {
        runTest(backgroundDisptacher) {
            given(retailMediaRepository.fetchAds(any())).willReturn(
                Single.error(
                    Throwable("fake throw1"),
                ),
            )
            given(productSearchRepository.getProductsByEans(any(), any()))
                .willReturn(Single.error(Throwable("fake throw")))
            given(productSearchRepository.getProductsByEans(any(), any()))
                .willReturn(Single.error(Throwable("fake throw")))

            val quadriptiqueActual = useCase.fetchAdsQuadriptiqueHome(
                RetailMediaRequest(placementID = 1),
                "1",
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
                    listOf(
                        Data().excetQuadriptique
                            .copy(
                                template = TemplateRetailMediaFormat.QUADRIPTIQUE,
                                callToAction = null,
                            ),
                    ),
                ),
            )
            given(
                productSearchRepository.getProductsByEans(
                    "1",
                    listOf("1", "2", "3", "5", "6", "7"),
                ),
            )
                .willReturn(
                    Single.just(
                        listOf(
                            data.product.copy(stock = 0, idProduit = "1"),
                            data.product.copy(stock = 12, idProduit = "2"),
                            data.product.copy(stock = 1, idProduit = "3"),
                            data.product.copy(stock = 0, idProduit = "5"),
                            data.product.copy(stock = 0, idProduit = "6"),
                            data.product.copy(stock = 1, idProduit = "7"),
                        ),
                    ),
                )

            val quadriptiqueActual = useCase.fetchAdsQuadriptiqueHome(
                RetailMediaRequest(placementID = 1),
                "1",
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
                    listOf(
                        Data().excetQuadriptique
                            .copy(
                                template = TemplateRetailMediaFormat.QUADRIPTIQUE,
                                callToAction = null,
                            ),
                    ),
                ),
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
                                idProduit = "3",
                            ),
                        ),
                    ),
                )
            given(productSearchRepository.getProductsByEans("1", listOf("5", "6", "7")))
                .willReturn(
                    Single.just(
                        listOf(
                            data.product.copy(
                                stock = 10,
                                isAvailableInStore = false,
                                idProduit = "5",
                            ),
                            data.product.copy(stock = 0, idProduit = "6"),
                            data.product.copy(stock = 0, idProduit = "7"),
                        ),
                    ),
                )
            val quadriptiqueActual = useCase.fetchAdsQuadriptiqueHome(
                RetailMediaRequest(placementID = 1),
                "1",
            )

            Truth.assertThat(quadriptiqueActual).isNull()
        }
    }

    @Test
    fun should_drop_diptyque_when_no_product_is_available() {
        val data = Data()

        given(retailMediaRepository.fetchAds(listOf(any()))).willReturn(
            Single.just(
                listOf(
                    Data().expectedDiptyqueV2,
                ),
            ),
        )
        given(
            productSearchRepository.getProductsByEans(
                "1",
                listOf("1", "2", "3", "5", "6", "7"),
            ),
        )
            .willReturn(
                Single.just(
                    listOf(
                        data.product.copy(stock = 0, idProduit = "1", isAvailableInStore = true),
                        data.product.copy(stock = 0, idProduit = "2", isAvailableInStore = false),
                        data.product.copy(stock = 0, idProduit = "3", isAvailableInStore = true),
                        data.product.copy(stock = 0, idProduit = "5", isAvailableInStore = false),
                        data.product.copy(stock = 0, idProduit = "6", isAvailableInStore = false),
                        data.product.copy(stock = 0, idProduit = "7", isAvailableInStore = false),
                    ),
                ),
            )
        useCase.fetchAds(listOf(any()))
            .test()
            .assertOf {
                it.isTerminated && it.valueCount() == 0
            }
    }

    @Test
    fun should_drop_diptyque_when_main_image_empty() {
        val data = Data()

        given(retailMediaRepository.fetchAds(listOf(any()))).willReturn(
            Single.just(
                listOf(
                    Data().expectedDiptyqueV2.copy(brandImageUrl = null),
                ),
            ),
        )
        given(
            productSearchRepository.getProductsByEans(
                "1",
                listOf("1", "2", "3", "5", "6", "7"),
            ),
        )
            .willReturn(
                Single.just(
                    listOf(
                        data.product.copy(stock = 12, idProduit = "1", isAvailableInStore = true),
                        data.product.copy(stock = 0, idProduit = "2", isAvailableInStore = false),
                        data.product.copy(stock = 13, idProduit = "3", isAvailableInStore = true),
                        data.product.copy(stock = 0, idProduit = "5", isAvailableInStore = false),
                        data.product.copy(stock = 12, idProduit = "6", isAvailableInStore = false),
                        data.product.copy(stock = 12, idProduit = "7", isAvailableInStore = false),
                    ),
                ),
            )
        useCase.fetchAds(listOf(any()))
            .test()
            .assertOf {
                it.isTerminated && it.valueCount() == 0
            }
    }

    @Test
    fun should_have_diptyque_with_right_products() {
        val data = Data()

        given(retailMediaRepository.fetchAds(listOf(any()))).willReturn(
            Single.just(
                listOf(
                    Data().expectedDiptyqueV2,
                ),
            ),
        )
        given(
            productSearchRepository.getProductsByEans(
                "1",
                listOf("1", "2", "3", "5", "6", "7"),
            ),
        )
            .willReturn(
                Single.just(
                    listOf(
                        data.product.copy(stock = 12, idProduit = "1", isAvailableInStore = true),
                        data.product.copy(stock = 0, idProduit = "2", isAvailableInStore = false),
                        data.product.copy(stock = 13, idProduit = "3", isAvailableInStore = true),
                        data.product.copy(stock = 0, idProduit = "5", isAvailableInStore = false),
                        data.product.copy(stock = 12, idProduit = "6", isAvailableInStore = true),
                        data.product.copy(stock = 12, idProduit = "7", isAvailableInStore = true),
                    ),
                ),
            )
        useCase.fetchAds(listOf(any()))
            .test()
            .assertValueAt(0) {
                (it as DiptyqueV2).products.map { it.idProduit } == listOf("1", "6")
            }
    }

    @Test
    fun should_have_diptyque_with_at_max_6_products() {
        val data = Data()

        given(retailMediaRepository.fetchAds(listOf(any()))).willReturn(
            Single.just(
                listOf(
                    Data().expectedDiptyqueV2.copy(
                        productsRetailMedia = listOf(
                            ProductRetailMedia(
                                productIds = listOf("1"),
                                callToAction = null,
                            ),
                            ProductRetailMedia(
                                productIds = listOf("2"),
                                callToAction = null,
                            ),
                            ProductRetailMedia(listOf("3"), null),
                            ProductRetailMedia(listOf("4"), null),
                            ProductRetailMedia(listOf("5"), null),
                            ProductRetailMedia(listOf("6"), null),
                            ProductRetailMedia(listOf("7"), null),
                            ProductRetailMedia(listOf("8"), null),
                        ),
                    ),
                ),
            ),
        )
        given(
            productSearchRepository.getProductsByEans(
                "1",
                listOf("1", "2", "3", "4", "5", "6", "7", "8"),
            ),
        )
            .willReturn(
                Single.just(
                    listOf(
                        data.product.copy(stock = 12, idProduit = "1", isAvailableInStore = true),
                        data.product.copy(stock = 10, idProduit = "2", isAvailableInStore = true),
                        data.product.copy(stock = 13, idProduit = "3", isAvailableInStore = true),
                        data.product.copy(stock = 20, idProduit = "5", isAvailableInStore = true),
                        data.product.copy(stock = 12, idProduit = "6", isAvailableInStore = true),
                        data.product.copy(stock = 12, idProduit = "7", isAvailableInStore = true),
                        data.product.copy(stock = 12, idProduit = "8", isAvailableInStore = true),
                    ),
                ),
            )
        useCase.fetchAds(listOf(any()))
            .test()
            .assertValueAt(0) {
                (it as DiptyqueV2).products.size == RetailMediaUseCase.MAX_NUMBER_OF_PRODUCTS_IN_DIPTYQUE_V_2
            }
    }

    @Test
    fun should_skip_error_in_fetching_ad() {
        given(retailMediaRepository.fetchAds(listOf(any()))).willReturn(
            Single.just(
                listOf(
                    Data().expectedDiptyqueV2,
                    Data().expectedDiptyque,
                    Data().expectedDisplay,
                ),
            ),
        )
        given(storesManager.getStoreOrError()).willReturn(Single.error(Throwable("Fake error")))
        useCase.fetchAds(listOf(any()))
            .test()
            .assertOf {
                it.valueCount() == 1 && it.values()[0] is DisplayFormat
            }
    }
}
