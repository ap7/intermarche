package com.intermarche.moninter.ui.search

import android.content.SharedPreferences
import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.NetworkUnavailableException
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartPageType
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartsState
import com.intermarche.moninter.domain.cart.CartsStateUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Sort
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.retailmedia.CallToActionRetailMedia
import com.intermarche.moninter.domain.retailmedia.DiptyqueV1
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.domain.retailmedia.ProductRetailMedia
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.RetailMediaUseCase
import com.intermarche.moninter.domain.retailmedia.TemplateRetailMediaFormat
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.designsystem.organisms.topappbar.CartSummaryUiState
import com.intermarche.moninter.ui.shared.views.product.BannerConfig
import com.intermarche.moninter.ui.shared.views.product.filter.Mode.Search
import com.intermarche.moninter.ui.shared.views.product.filter.QueryFixtures
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.never
import org.mockito.BDDMockito.verify
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale
import java.util.Random
import com.intermarche.moninter.ui.product.Data as ProductData
import com.intermarche.moninter.ui.store.Data as StoreData

@Suppress("LargeClass")
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class SearchViewModelTest {
    companion object {
        val expectedDisplay = RetailMediaAd(
            template = TemplateRetailMediaFormat.DISPLAY,
            borderColor = "#f1f1f1",
            callToAction = CallToActionRetailMedia(
                backgroundColor = "#f1f2f1",
                backgroundHoverColor = "#f2f3f5",
                text = "CTA",
                textColor = "#f4f3f5",
                redirectionUrl = "redirectionUrl",
                shopId = "3010",
                textHoverColor = "#f6f3f5",
            ),
            productsRetailMedia = emptyList(),
            bannerImageUrl = "imageUrl2",
            impressionTrackers = emptyList(),
            clickTrackers = emptyList(),
            auctionId = "123",
            title = null,
            brandImageUrl = "brand",
        )
    }

    @Rule
    @JvmField
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    @Rule
    @JvmField
    var instantTaskExecutorRule: InstantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var networkInfoStream: NetworkInfoStream

    @Mock
    private lateinit var productSearchRepository: ProductSearchRepository

    @Mock
    private lateinit var storesManager: UserStoresManager

    @Mock
    private lateinit var errorReporter: ExceptionReporter

    @Mock
    private lateinit var luckyCartUseCase: LuckyCartUseCase

    @Mock
    private lateinit var retailMediaUseCase: RetailMediaUseCase

    @Mock
    private lateinit var quantityUpdateUseCase: QuantityUpdateUseCase

    @Mock
    private lateinit var cartsStateUseCase: CartsStateUseCase

    @Mock
    private lateinit var getShopUseCase: GetShopUseCase

    private val productData = ProductData()
    private val storeData = StoreData()
    private lateinit var searchViewModel: SearchViewModel
    private lateinit var resources: AndroidResources
    private val mockPreferences = mock<SharedPreferences>()
    private val mockCartsState = MutableStateFlow(CartsState.EmptyCart)

    @Mock
    private lateinit var consentManager: ConsentManager

    @Mock
    private lateinit var shoppingCart: ShoppingCart

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.openMocks(SearchViewModelTest::class.java)
        givenCart(emptyList())
        given(storesManager.getStoreOrError()).willReturn(
            Single.just(storeData.domain.store.copy(id = "pdvId")),
        )
        val mockPref = mock<SharedPreferences>()
        FeatureFlippingLocal.init(mockPref)
        given(cartsStateUseCase.cartsState).willReturn(mockCartsState)
        resources = AndroidResources(RuntimeEnvironment.application)
        searchViewModel = SearchViewModel(
            networkInfoStream,
            productSearchRepository,
            shoppingCart,
            storesManager,
            Locale.FRANCE,
            resources,
            errorReporter,
            userSession = mock(),
            tagContext = mock(),
            getHomeGalleriesInteractor = mock(),
            modeFilter = Search,
            luckyCartUseCase = luckyCartUseCase,
            retailMediaUseCase = retailMediaUseCase,
            onlinePreferences = mock(),
            localPreferences = mock(),
            tagManager = mock(),
            quantityUpdateUseCase = quantityUpdateUseCase,
            cartsStateUseCase = cartsStateUseCase,
            getShopUseCase = getShopUseCase,
            consentManager = consentManager,
        )
        FeatureFlippingLocal.init(mockPreferences)
    }

    @Test
    fun should_compute_search_when_new_query_is_set() {
        // Given
        given(productSearchRepository.getProductByQuery(any(), any(), any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(
                    ProductList(
                        totalCount = 0,
                        lastPageIndex = 1,
                        totalPageCount = 1,
                        products = listOf(),
                        filters = listOf(),
                        containsAlcohol = false,
                    ),
                )
            }
        }
        val observer = searchViewModel.productListSubject.test()
        searchViewModel.setSearchQuery("query", emptyList())
        // When
        searchViewModel.setSearchQuery("query", emptyList())
        // Then
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(4)
            .assertValueAt(0) { it.loading }
            .assertValueAt(1) { it.success }
            .assertValueAt(2) { it.loading }
            .assertValueAt(3) { it.success }
    }

    @Test
    fun should_rest_filter_when_new_search_query() {
        searchViewModel.filters = listOf<Query.Filter>(QueryFixtures.filter11)
        given(
            productSearchRepository.getProductByQuery(
                any(),
                any(),
                any(),
            ),
        ).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(
                    ProductList(
                        totalCount = 0,
                        lastPageIndex = 1,
                        totalPageCount = 1,
                        products = listOf(),
                        filters = listOf(QueryFixtures.filter12),
                        containsAlcohol = false,
                    ),
                )
            }
        }

        searchViewModel.setSearchQuery("query", emptyList())
        val observer = searchViewModel.productListSubject.test()
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) {
                searchViewModel.filters == listOf(QueryFixtures.filter12) && searchViewModel.currentSort == Sort.DEFAULT
            }
    }

    @Test
    fun should_compute_search_when_new_sort_order_is_set() {
        // Given
        val defaultList1 = listOf(mockedRandomProductFixedEan(1))
        val priceAscList2 = listOf(mockedRandomProductFixedEan(2))
        val capDescList3 = listOf(mockedRandomProductFixedEan(3))

        given(
            productSearchRepository.getProductByQuery(
                eq("pdvId"),
                argThat { it.text == "query" },
                any(),
            ),
        ).willReturn(
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(
                    ProductList(
                        totalCount = 0,
                        lastPageIndex = 1,
                        totalPageCount = 1,
                        products = defaultList1,
                        filters = listOf(),
                        itemsByPage = 20,
                        containsAlcohol = false,
                    ),
                )
            },
        )
        given(
            productSearchRepository.getProductByQuery(
                eq("pdvId"),
                argThat { it.text == "query" && it.sortCriteria == Query.SortCriteria.PRICE && it.sortOrder == Query.SortOrder.ASCENDING },
                any(),
            ),
        ).willReturn(
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(
                    ProductList(
                        totalCount = 0,
                        lastPageIndex = 1,
                        totalPageCount = 1,
                        products = priceAscList2,
                        filters = listOf(),
                        itemsByPage = 20,
                        containsAlcohol = false,
                    ),
                )
            },
        )
        given(
            productSearchRepository.getProductByQuery(
                eq("pdvId"),
                argThat { it.text == "query" && it.sortCriteria == Query.SortCriteria.PRICE_PER_KILO && it.sortOrder == Query.SortOrder.DESCENDING },
                any(),
            ),
        ).willReturn(
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(
                    ProductList(
                        totalCount = 0,
                        lastPageIndex = 1,
                        totalPageCount = 1,
                        products = capDescList3,
                        filters = listOf(),
                        itemsByPage = 20,
                        containsAlcohol = false,
                    ),
                )
            },
        )
        val observer = searchViewModel.productListSubject.test()
        searchViewModel.setSearchQuery("query", emptyList())
        // When
        searchViewModel.setSort(Sort.PRICE_ASCENDING)
        searchViewModel.setSort(Sort.PRICE_PER_KILO_DESCENDING)
        // Then
        observer.assertNoErrors()
            .assertNotComplete()
            .assertValueCount(6)
            .assertValueAt(0) { it.loading }
            .assertValueAt(1) { it.asSuccess().data.products[0].product.idProduit == defaultList1[0].idProduit }
            .assertValueAt(2) { it.loading }
            .assertValueAt(3) { it.asSuccess().data.products[0].product.idProduit == priceAscList2[0].idProduit }
            .assertValueAt(4) { it.loading }
            .assertValueAt(5) { it.asSuccess().data.products[0].product.idProduit == capDescList3[0].idProduit }
    }

    @Test
    fun should_not_compute_search_when_no_query_is_set() {
        val observer = searchViewModel.productListSubject.test()

        observer.assertNotComplete()
            .assertNoErrors()
            .assertNoValues()
    }

    @Test
    fun should_format_search_results() {
        val product = productData.domain.product.copy(
            label = "Saumon fumé BIO",
            initialPrice = 7.43,
            priceUnitLabel = "€/Kilo",
            type = Product.ProductType.PU,
            benefits = emptyList(),
        )
        given(productSearchRepository.getProductByQuery(any(), any(), any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(
                    ProductList(
                        totalCount = 1,
                        lastPageIndex = 1,
                        totalPageCount = 1,
                        products = listOf(product),
                        filters = listOf(),
                        itemsByPage = 20,
                        containsAlcohol = false,
                    ),
                )
            }
        }

        val observer = searchViewModel.productListSubject.test()
        searchViewModel.setSearchQuery("query", emptyList())

        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueAt(0) { it.loading }
            .assertValueAt(1) {
                it.asSuccess().data.products[0].run {
                    description.toString() == "Saumon fumé BIO" &&
                        price.toString() == "7,43 €" &&
                        pricePerUnit == "7,43 €/Kilo"
                }
            }
    }

    @Test
    fun should_observe_error_when_error_in_search() {
        // Given
        given(productSearchRepository.getProductByQuery(any(), any(), any())).will {
            Single.create<List<Product>> { emitter ->
                emitter.onError(
                    NetworkUnavailableException("message"),
                )
            }
        }
        val observer = searchViewModel.productListSubject.test()
        // When
        searchViewModel.setSearchQuery("Any Query", emptyList())
        // Then
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(2)
            .assertValueAt(0) { it.loading }
            .assertValueAt(1) { it.asError().throwable.let { it is NetworkUnavailableException && it.message == "message" } }
    }

    @Test
    fun should_retry_search() {
        // Given
        given(productSearchRepository.getProductByQuery(any(), any(), any())).will {
            Single.create<List<Product>> { emitter ->
                emitter.onError(
                    NetworkUnavailableException("message"),
                )
            }
        }
        val observer = searchViewModel.productListSubject.test()
        // When
        searchViewModel.setSearchQuery("Any Query", emptyList())
        searchViewModel.retry()
        // Then
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(4)
            .assertValueAt(0) { it.loading }
            .assertValueAt(1) { it.asError().throwable.let { it is NetworkUnavailableException && it.message == "message" } }
            .assertValueAt(2) { it.loading }
            .assertValueAt(3) { it.asError().throwable.let { it is NetworkUnavailableException && it.message == "message" } }
    }

    @Test
    fun should_observe_network_even_when_stream_do_not_complete() {
        given(networkInfoStream.observeNetworkInfo()).willReturn(
            Observable.create<NetworkInfo> {
                it.onNext(NetworkInfo(false))
                it.onNext(NetworkInfo(true))
                // Do not complete on purpose
            },
        )

        val testObserver = TestObserver<NetworkInfo>()
        searchViewModel.observeNetworkInfo().subscribe(testObserver)

        testObserver.assertValue { !it.isConnected }
        testObserver.assertComplete()
    }

    @Test
    fun should_emit_last_results_whenever_an_observer_subscribes() = runTest {
        // Given
        // When
        val res = searchViewModel.cartSummaryUiState.first()

        // Then
        assertEquals(
            CartSummaryUiState(),
            res,
        )
    }

    @Test
    fun should_get_next_pages_when_requesting_next_page() {
        // Given
        val product = productData.domain.product
        val product1 = product.copy(idProduit = "firstProduct")
        val product2 = product.copy(idProduit = "secondProduct")
        val product3 = product.copy(idProduit = "thirdProduct")
        given(
            productSearchRepository.getProductByQuery(
                any(),
                argThat { it.pageIndex == 1 },
                any(),
            ),
        )
            .willReturn(
                Single.just(
                    ProductList(
                        totalCount = 3,
                        lastPageIndex = 1,
                        filters = emptyList(),
                        totalPageCount = 3,
                        products = listOf(product1),
                        itemsByPage = 20,
                        containsAlcohol = false,
                    ),
                ),
            )
        given(
            productSearchRepository.getProductByQuery(
                any(),
                argThat { it.pageIndex == 2 },
                any(),
            ),
        )
            .willReturn(
                Single.just(
                    ProductList(
                        totalCount = 3,
                        lastPageIndex = 2,
                        filters = emptyList(),
                        totalPageCount = 3,
                        products = listOf(product2),
                        itemsByPage = 20,
                        containsAlcohol = false,
                    ),
                ),
            )
        given(
            productSearchRepository.getProductByQuery(
                any(),
                argThat { it.pageIndex == 3 },
                any(),
            ),
        )
            .willReturn(
                Single.just(
                    ProductList(
                        totalCount = 3,
                        lastPageIndex = 3,
                        filters = emptyList(),
                        totalPageCount = 3,
                        products = listOf(product3),
                        itemsByPage = 20,
                        containsAlcohol = false,
                    ),
                ),
            )

        val observer = searchViewModel.productListSubject.test()
        // When
        searchViewModel.setSearchQuery("Anything", emptyList())
        searchViewModel.nextPage()
        searchViewModel.nextPage()
        // Then
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(6)
            .assertValueAt(0) { it.loading }
            .assertValueAt(1) { it.asSuccess().data.products.map { it.product } == listOf(product1) }
            .assertValueAt(2) { it.loading }
            .assertValueAt(3) {
                it.asSuccess().data.products.map { it.product } == listOf(
                    product1,
                    product2,
                )
            }
            .assertValueAt(4) { it.loading }
            .assertValueAt(5) {
                it.asSuccess().data.products.map { it.product } == listOf(
                    product1,
                    product2,
                    product3,
                )
            }
    }

    @Test
    fun should_reset_paging_when_new_query_text() {
        // Given
        val product = productData.domain.product
        given(
            productSearchRepository.getProductByQuery(
                any(),
                argThat { it.pageIndex == 1 },
                any(),
            ),
        ).willReturn(
            Single.just(
                ProductList(
                    totalCount = 1,
                    lastPageIndex = 1,
                    totalPageCount = 2,
                    products = listOf(product),
                    filters = emptyList(),
                    itemsByPage = 20,
                    containsAlcohol = false,
                ),
            ),
        )
        given(
            productSearchRepository.getProductByQuery(
                any(),
                argThat { it.pageIndex == 2 },
                any(),
            ),
        ).willReturn(
            Single.just(
                ProductList(
                    totalCount = 1,
                    lastPageIndex = 2,
                    totalPageCount = 2,
                    products = listOf(product),
                    filters = emptyList(),
                    itemsByPage = 20,
                    containsAlcohol = false,
                ),
            ),
        )
        val observer = searchViewModel.productListSubject.test()
        // When
        searchViewModel.setSearchQuery("query", emptyList())
        searchViewModel.nextPage()
        searchViewModel.setSearchQuery("other", emptyList())
        // Then
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(6)
            .assertValueAt(0) { it.loading }
            .assertValueAt(1) { it.asSuccess().data.products.map { it.product } == listOf(product) }
            .assertValueAt(2) { it.loading }
            .assertValueAt(3) {
                it.asSuccess().data.products.map { it.product } == listOf(
                    product,
                    product,
                )
            }
            .assertValueAt(4) { it.loading }
            .assertValueAt(5) { it.asSuccess().data.products.map { it.product } == listOf(product) }

        inOrder(productSearchRepository) {
            verify(productSearchRepository).getProductByQuery(
                any(),
                argThat { it.pageIndex == 1 && it.text == "query" },
                any(),
            )
            verify(productSearchRepository).getProductByQuery(
                any(),
                argThat { it.pageIndex == 2 && it.text == "query" },
                any(),
            )
            verify(productSearchRepository).getProductByQuery(
                any(),
                argThat { it.pageIndex == 1 && it.text == "other" },
                any(),
            )
            verifyNoMoreInteractions()
        }
        verify(errorReporter, never()).reportError(any())
    }

    @Test
    fun should_searchWithFilter_when_searchQuery_has_filter() {
        // Given
        val query = Query(text = "query", filters = listOf(QueryFixtures.filter11))
        given(productSearchRepository.getProductByQuery(any(), eq(query), any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(
                    ProductList(
                        totalCount = 0,
                        lastPageIndex = 1,
                        totalPageCount = 1,
                        products = listOf(),
                        filters = listOf(QueryFixtures.filter11),
                        containsAlcohol = false,
                    ),
                )
            }
        }
        // When
        val observer = searchViewModel.productListSubject.test()
        searchViewModel.setSearchQuery("query", listOf(QueryFixtures.filter11))
        // Then
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(2)

        verify(productSearchRepository).getProductByQuery(
            any(),
            argThat {
                it.pageIndex == 1 && it.text == "query" && it.filters == listOf(
                    QueryFixtures.filter11,
                )
            },
            any(),
        )
    }

    @Test
    fun should_call_lucky_cart_when_have_id() {
        // Given
        given(
            mockPreferences.getBoolean(
                eq(FeatureFlippingConfig.getLuckyCartSearchId()),
                any(),
            ),
        ).willReturn(true)
        given(consentManager.checkVendor(Vendors.LUCKY_CART)).willReturn(true)
        given(productSearchRepository.getProductByQuery(any(), any(), any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(
                    ProductList(
                        totalCount = 0,
                        lastPageIndex = 1,
                        totalPageCount = 1,
                        products = listOf(),
                        filters = listOf(),
                        luckyCartSearchCategoryId = "123",
                        containsAlcohol = false,
                    ),
                )
            }
        }
        given(
            luckyCartUseCase.getLuckyCartAd(
                LuckyCartPageType.PAGE_CATEGORIES,
                "123",
                true,
            ),
        ).willReturn(Single.just(LuckyCartAd(null, "test", imageUrl = "test", null, null)))
        searchViewModel.productListSubject.test()
        searchViewModel.setSearchQuery("query", emptyList())

        verify(luckyCartUseCase).getLuckyCartAd(
            eq(LuckyCartPageType.PAGE_CATEGORIES),
            eq("123"),
            eq(true),
        )
    }

    @Test
    fun should_not_calling_lucky_cart_when_have_id_ff_off() {
        // Given
        given(consentManager.checkVendor(Vendors.LUCKY_CART)).willReturn(true)

        given(
            mockPreferences.getBoolean(
                FeatureFlippingConfig.getLuckyCartSearchId(),
                false,
            ),
        ).willReturn(false)
        given(productSearchRepository.getProductByQuery(any(), any(), any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(
                    ProductList(
                        totalCount = 0,
                        lastPageIndex = 1,
                        totalPageCount = 1,
                        products = listOf(),
                        filters = listOf(),
                        luckyCartSearchCategoryId = "123",
                        containsAlcohol = false,
                    ),
                )
            }
        }
        given(
            luckyCartUseCase.getLuckyCartAd(
                LuckyCartPageType.PAGE_CATEGORIES,
                "123",
                true,
            ),
        ).willReturn(Single.just(LuckyCartAd(null, "test", imageUrl = "test", null, null)))
        searchViewModel.productListSubject.test()
        searchViewModel.setSearchQuery("query", emptyList())

        verify(luckyCartUseCase, never()).getLuckyCartAd(
            eq(LuckyCartPageType.PAGE_CATEGORIES),
            eq("123"),
            consent = eq(true),
        )
    }

    @Suppress("LongMethod")
    @Test
    fun should_update_retail_media_when_new_key_word() {
        FeatureFlippingLocal.isTesting = true
        given(
            mockPreferences.getBoolean(
                FeatureFlippingConfig.getDisplayHelenaId(),
                false,
            ),
        ).willReturn(true)
        val expectedDiptyque = RetailMediaAd(
            brandImageUrl = null,
            bannerImageUrl = "imageUrl",
            clickTrackers = emptyList(),
            impressionTrackers = emptyList(),
            template = TemplateRetailMediaFormat.DIPTIQUEV1,
            borderColor = "#f1f1f1",
            callToAction = CallToActionRetailMedia(
                backgroundColor = "#f1f2f1",
                backgroundHoverColor = "#f2f3f5",
                text = "CTA",
                textColor = "#f4f3f5",
                redirectionUrl = "redirectionUrl",
                shopId = "3010",
                textHoverColor = "#f6f3f5",
            ),
            productsRetailMedia = listOf(
                ProductRetailMedia(
                    productIds = listOf("1", "2", "3"),
                    callToAction = null,
                ),
                ProductRetailMedia(
                    productIds = listOf("5", "6", "7"),
                    callToAction = null,
                ),
            ),
        )
        val product = mockedRandomProductFixedEan(1)
        given(
            retailMediaUseCase.fetchAds(
                listOf(
                    RetailMediaRequest(
                        searchKeyword = "soda",
                        filterId = null,
                        userAgent = "userAgent",
                        placementID = BannerConfig.SEARCH_PLACEMENT_ID_DEBUG,
                    ),
                    RetailMediaRequest(
                        searchKeyword = "soda",
                        filterId = null,
                        userAgent = "userAgent",
                        placementID = BannerConfig.DISPLAY_PLACEMENT_ID_DEBUG,
                    ),
                ),

            ),
        ).willReturn(
            Observable.just(
                DiptyqueV1(retailMediaAd = expectedDiptyque, product = product, false),
                DisplayFormat(retailMediaAd = expectedDisplay),

            ),
        )
        searchViewModel.currentSearchKeyWord = "soda"
        searchViewModel.fetchRetailMediaFormat(emptyList(), "userAgent")
            .test()
            .assertValueCount(2)
            .assertValueAt(0) {
                it is DiptyqueV1
            }
            .assertValueAt(1) {
                it is DisplayFormat
            }

        searchViewModel.currentSearchKeyWord = "soda"

        searchViewModel.fetchRetailMediaFormat(emptyList(), "userAgent")
            .test()
            .assertError {
                it is DiptyqueNoNeedForUpdate
            }
    }

    @Suppress("LongMethod")
    @Test
    fun should_get_only_diptyque_when_ff_display_is_off() {
        FeatureFlippingLocal.isTesting = true
        given(
            mockPreferences.getBoolean(
                FeatureFlippingConfig.getDisplayHelenaId(),
                false,
            ),
        ).willReturn(false)
        val expectedDiptyque = RetailMediaAd(
            template = TemplateRetailMediaFormat.DIPTIQUEV1,
            borderColor = "#f1f1f1",
            bannerImageUrl = "banner",
            brandImageUrl = null,
            title = null,
            auctionId = "123",
            clickTrackers = emptyList<String>(),
            impressionTrackers = emptyList<String>(),
            callToAction = CallToActionRetailMedia(
                backgroundColor = "#f1f2f1",
                backgroundHoverColor = "#f2f3f5",
                text = "CTA",
                textColor = "#f4f3f5",
                redirectionUrl = "redirectionUrl",
                shopId = "3010",
                textHoverColor = "#f6f3f5",
            ),
            productsRetailMedia = listOf(
                ProductRetailMedia(
                    productIds = listOf("1", "2", "3"),
                    callToAction = null,
                ),
                ProductRetailMedia(
                    productIds = listOf("5", "6", "7"),
                    callToAction = null,
                ),
            ),
        )
        val product = mockedRandomProductFixedEan(1)
        given(
            retailMediaUseCase.fetchAds(
                listOf(
                    RetailMediaRequest(
                        searchKeyword = "soda",
                        filterId = null,
                        userAgent = "userAgent",
                        placementID = BannerConfig.SEARCH_PLACEMENT_ID_DEBUG,
                    ),
                ),
            ),
        ).willReturn(
            Observable.just(
                DiptyqueV1(
                    retailMediaAd = expectedDiptyque,
                    shouldShowShopRedirection = true,
                    product = product,
                ),
            ),
        )
        searchViewModel.currentSearchKeyWord = "soda"
        searchViewModel.fetchRetailMediaFormat(emptyList(), "userAgent")
            .test()
            .assertValueCount(1)
            .assertValueAt(0) {
                it is DiptyqueV1
            }
    }

    @Test
    fun should_return_shop_in_result_when_it_is_not_empty() {
        val product = productData.domain.product
        val product1 = product.copy(idProduit = "firstProduct")
        val product2 = product.copy(idProduit = "secondProduct")
        val product3 = product.copy(idProduit = "thirdProduct")
        given(
            productSearchRepository.getProductByQuery(
                any(),
                argThat { it.pageIndex == 1 },
                any(),
            ),
        )
            .willReturn(
                Single.just(
                    ProductList(
                        totalCount = 3,
                        lastPageIndex = 1,
                        filters = emptyList(),
                        totalPageCount = 3,
                        products = listOf(product1, product2, product3),
                        itemsByPage = 20,
                        containsAlcohol = false,
                        redirectionShopId = "1233",
                    ),
                ),
            )

        given(getShopUseCase.execute("1233", null)).willReturn(
            Single.just(
                Shop(
                    shopId = "1233",
                    title = "test",
                    imageUrl = null,
                    categories = emptyList(),
                    defaultCategoryProducts = listOf(product),
                    images = Shop.ShopImg(null, null),
                ),
            ),
        )
        val observer = searchViewModel.productListSubject.test()

        searchViewModel.setSearchQuery("test")
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(2)
            .assertValueAt(0) { it.loading }
            .assertValueAt(1) {
                it.success && it.asSuccess().data.redirectionShop?.shopId == "1233"
            }
    }

    @Test
    fun should_ignore_error_in_shop() {
        val product = productData.domain.product
        val product1 = product.copy(idProduit = "firstProduct")
        val product2 = product.copy(idProduit = "secondProduct")
        val product3 = product.copy(idProduit = "thirdProduct")
        given(
            productSearchRepository.getProductByQuery(
                any(),
                argThat { it.pageIndex == 1 },
                any(),
            ),
        )
            .willReturn(
                Single.just(
                    ProductList(
                        totalCount = 3,
                        lastPageIndex = 1,
                        filters = emptyList(),
                        totalPageCount = 3,
                        products = listOf(product1, product2, product3),
                        itemsByPage = 20,
                        containsAlcohol = false,
                        redirectionShopId = "1233",
                    ),
                ),
            )

        given(getShopUseCase.execute("1233", null)).willReturn(
            Single.error(
                Throwable("Fake error"),
            ),
        )
        val observer = searchViewModel.productListSubject.test()

        searchViewModel.setSearchQuery("test")
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(2)
            .assertValueAt(0) { it.loading }
            .assertValueAt(1) {
                it.success && it.asSuccess().data.redirectionShop?.shopId == null &&
                    it.asSuccess().data.redirectionShop == null
            }
    }

    @Test
    fun should_return_empty_result_when_redirection_shop_is_empty() {
        val product = productData.domain.product
        val product1 = product.copy(idProduit = "firstProduct")
        val product2 = product.copy(idProduit = "secondProduct")
        val product3 = product.copy(idProduit = "thirdProduct")
        given(
            productSearchRepository.getProductByQuery(
                any(),
                argThat { it.pageIndex == 1 },
                any(),
            ),
        )
            .willReturn(
                Single.just(
                    ProductList(
                        totalCount = 3,
                        lastPageIndex = 1,
                        filters = emptyList(),
                        totalPageCount = 3,
                        products = listOf(product1, product2, product3),
                        itemsByPage = 20,
                        containsAlcohol = false,
                        redirectionShopId = "1233",
                    ),
                ),
            )

        given(getShopUseCase.execute("1233", null)).willReturn(
            Single.just(
                Shop(
                    shopId = "1233",
                    title = "test",
                    imageUrl = null,
                    categories = emptyList(),
                    defaultCategoryProducts = emptyList(),
                    images = Shop.ShopImg(null, null),
                ),
            ),
        )
        val observer = searchViewModel.productListSubject.test()

        searchViewModel.setSearchQuery("test")
        observer.assertNotComplete()
            .assertNoErrors()
            .assertValueCount(2)
            .assertValueAt(0) { it.loading }
            .assertValueAt(1) {
                it.success && it.asSuccess().data.products.isEmpty() &&
                    it.asSuccess().data.redirectionShop == null
            }
    }

    private fun mockedRandomProductFixedEan(int: Int): Product {
        val random = Random()
        return productData.domain.product.copy(
            idProduit = "$int",
            brand = "Brand" + "${random.nextInt(100)}",
            label = "Label" + "${random.nextInt(100)}",
            conditioning = "Conditionning" + "${random.nextInt(100)}",
            initialPrice = random.nextDouble(),
        )
    }

    private fun givenCart(items: List<Item>) {
        given(shoppingCart.getItems()).willReturn(items)
        given(shoppingCart.observeItems(ALL)).willReturn(Observable.create { it.onNext(items) })
    }
}
