package com.intermarche.moninter.ui.search

import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.product.filter.clone
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.once
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.never
import org.mockito.BDDMockito.verify
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnit
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale
import java.util.Random
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData
import io.reactivex.schedulers.Schedulers as RxScheduler

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class SearchViewModelTest {

    @Rule
    @JvmField
    val mockitoRule = MockitoJUnit.rule()

    @Mock lateinit var networkInfoStream: NetworkInfoStream
    @Mock lateinit var productSearchRepository: ProductSearchRepository
    @Mock lateinit var prefs: LocalPreferences
    @Mock lateinit var errorReporter: ExceptionReporter
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private lateinit var searchViewModel: SearchViewModel
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var resources: AndroidResources

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(SearchViewModelTest::class.java)
        productData = productData()
        storeData = storeData()
        shoppingCart = MemoryShoppingCart(listOf())
        given(prefs.getDriveStore()).willReturn(storeData.domain.store.copy(id = "pdvId"))
        resources = AndroidResources(RuntimeEnvironment.application)
        searchViewModel = SearchViewModel(networkInfoStream,
                                          productSearchRepository,
                                          shoppingCart,
                                          prefs,
                                          Locale.FRANCE,
                                          resources,
                                          errorReporter)
    }

    fun after() {
        Mockito.validateMockitoUsage()
    }

    @Test
    fun should_compute_search_when_new_query_is_set() {
        given(productSearchRepository.searchProduct(any(), any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 0,
                                              lastPageIndex = 1,
                                              totalPageCount = 1,
                                              products = listOf(),
                                              filters = listOf()))
            }
        }
        val observer = TestObserver<SearchResult>()
        searchViewModel.observeSearchResults().subscribe(observer)
        searchViewModel.setSearchQuery("query")
        searchViewModel.setSearchQuery("query")

        observer.assertValueCount(2)
        observer.assertNotComplete()
    }

    @Test
    fun should_compute_search_with_sort_order_default_when_no_sort_order_set() {
        given(productSearchRepository.searchProduct(any(), any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 0,
                                              lastPageIndex = 1,
                                              totalPageCount = 1,
                                              products = listOf(),
                                              filters = listOf()))
            }
        }

        val observer = TestObserver<SearchResult>()
        searchViewModel.observeSearchResults().subscribe(observer)
        searchViewModel.setSearchQuery("query")

        observer.assertValueCount(1)
        observer.assertNotComplete()
    }

    @Test
    fun should_compute_search_when_new_sort_order_is_set() {
        val defaultList1 = mutableListOf<Product>(mockedRandomProductFixedEan(1))
        val priceAscList2 = mutableListOf<Product>(mockedRandomProductFixedEan(2))
        val capDescList3 = mutableListOf<Product>(mockedRandomProductFixedEan(3))

        given(productSearchRepository.searchProduct(eq("pdvId"), argThat { it.text == "query" })).willReturn(
                Single.create<ProductList> { emitter ->
                    emitter.onSuccess(ProductList(totalCount = 0,
                                                  lastPageIndex = 1,
                                                  totalPageCount = 1,
                                                  products = defaultList1,
                                                  filters = listOf()))
                }
        )
        given(productSearchRepository.searchProduct(eq("pdvId"), argThat { it.text == "query" && it.sortCriteria == Query.SortCriteria.PRICE && it.sortOrder == Query.SortOrder.ASCENDING })).willReturn(
                Single.create<ProductList> { emitter ->
                    emitter.onSuccess(ProductList(totalCount = 0,
                                                  lastPageIndex = 1,
                                                  totalPageCount = 1,
                                                  products = priceAscList2,
                                                  filters = listOf()))
                }
        )
        given(productSearchRepository.searchProduct(eq("pdvId"), argThat { it.text == "query" && it.sortCriteria == Query.SortCriteria.PRICE_PER_KILO && it.sortOrder == Query.SortOrder.DESCENDING })).willReturn(
                Single.create<ProductList> { emitter ->
                    emitter.onSuccess(ProductList(totalCount = 0,
                                                  lastPageIndex = 1,
                                                  totalPageCount = 1,
                                                  products = capDescList3,
                                                  filters = listOf()))
                }
        )
        val observer = searchViewModel.observeSearchResults().test()
        searchViewModel.setSearchQuery("query")
        searchViewModel.setSort(Sort.PRICE_ASCENDING)
        searchViewModel.setSort(Sort.PRICE_PER_KILO_DESCENDING)

        observer.assertValueCount(3)
        observer.assertValueAt(0, { (it, _, _) -> it[0].product.ean13 == defaultList1[0].ean13 })
        observer.assertValueAt(1, { (it, _, _) -> it[0].product.ean13 == priceAscList2[0].ean13 })
        observer.assertValueAt(2, { (it, _, _) -> it[0].product.ean13 == capDescList3[0].ean13 })
        observer.assertNotComplete()
    }

    @Test
    fun should_compute_search_when_new_filters_are_set() {
        // Given
        val data = com.intermarche.moninter.ui.shared.views.product.filter.Data()
        val filters = data.domain.all
        val uiFilters = data.ui.allInSearch
        val uiSelectedFilters = uiFilters.clone().apply {
            forEach { it.filters.forEach { if (it.name in listOf(data.ui.filter12.name, data.ui.filter41.name)) it.isSelected = true } }
        }
        val expected = uiFilters.clone().apply {
            forEach { it.filters.forEach { if (it.name in listOf(data.ui.filter12.name, data.ui.filter41.name)) it.isSelected = true } }
        }
        given(productSearchRepository.searchProduct(any(), any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 0,
                                              lastPageIndex = 1,
                                              totalPageCount = 1,
                                              products = listOf(),
                                              filters = filters))
            }
        }
        val observer = searchViewModel.observeSearchResults().test()
        // When
        searchViewModel.setSearchQuery("query")
        searchViewModel.setFilters(uiSelectedFilters)
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValueAt(0) { it.filters == uiFilters }
                .assertValueAt(1) { it.filters == expected }
    }

    @Test
    fun should_not_compute_search_when_no_query_is_set() {
        val observer = TestObserver<SearchResult>()
        searchViewModel.observeSearchResults().subscribe(observer)

        observer.assertNoValues()
        observer.assertNotComplete()
    }

    @Test
    fun should_format_search_results() {
        val product = Data().domain.product.copy(brand = "labeyrie",
                                                 label = "Saumon fumé BIO",
                                                 initialPrice = 7.43,
                                                 priceUnitLabel = "€/Kilo",
                                                 unitRatio = 1000,
                                                 type = Product.ProductType.PU,
                                                 benefits = emptyList())
        given(productSearchRepository.searchProduct(any(), any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 1,
                                              lastPageIndex = 1,
                                              totalPageCount = 1,
                                              products = listOf(product),
                                              filters = listOf()))
            }
        }

        val observer = searchViewModel.observeSearchResults().test()
        searchViewModel.setSearchQuery("query")

        observer.assertValue { (value, _, _) ->
            value[0].run {
                description.toString() == "labeyrie - Saumon fumé BIO"
                        && price.toString() == "7,43 €"
                        && pricePerUnit == "7,43 €/Kilo"
            }
        }
        observer.assertNotComplete()
    }

    @Test
    fun should_observe_error_when_error_in_search() {
        given(productSearchRepository.searchProduct(any(), any())).will {
            Single.create<List<Product>> { emitter -> emitter.onError(NetworkUnavailableException("message")) }
        }

        val resultObserver = TestObserver<SearchResult>()
        searchViewModel.observeSearchResults().subscribe(resultObserver)

        val errorObserver = TestObserver<Throwable>()
        searchViewModel.observeErrors().subscribe(errorObserver)
        searchViewModel.setSearchQuery("Any Query")

        errorObserver.assertValue { throwable -> throwable is NetworkUnavailableException && throwable.message == "message" }
        errorObserver.assertNotComplete()

        resultObserver.assertNoErrors()
        resultObserver.assertNotComplete()
    }


    @Test
    fun should_retry_search() {
        given(productSearchRepository.searchProduct(any(), any())).will {
            Single.create<List<Product>> { emitter -> emitter.onError(NetworkUnavailableException("message")) }
        }

        val resultObserver = TestObserver<SearchResult>()
        searchViewModel.observeSearchResults().subscribe(resultObserver)

        val errorObserver = TestObserver<Throwable>()
        searchViewModel.observeErrors().subscribe(errorObserver)
        searchViewModel.setSearchQuery("Any Query")

        searchViewModel.retrySearch()

        errorObserver.assertValueCount(2)
        errorObserver.assertValueAt(0) { throwable -> throwable is NetworkUnavailableException }
        errorObserver.assertValueAt(1) { throwable -> throwable is NetworkUnavailableException }
        errorObserver.assertNotComplete()

        resultObserver.assertNoErrors()
        resultObserver.assertNotComplete()
    }

    @Test
    fun should_observe_shopping_cart_change_when_add_product() {
        // Given
        val product = productData.domain.product
        val observer = searchViewModel.observeShoppingCart().test()
        // When
        shoppingCart.add(product.copy(ean13 = "1"))
        shoppingCart.add(product.copy(ean13 = "2"))
        // Then
        observer.assertValueCount(3)
        observer.assertValueAt(1) { infos -> infos is ToolbarShoppingCartSummary.Model.FilledCart }
        observer.assertValueAt(2) { infos -> infos is ToolbarShoppingCartSummary.Model.FilledCart }
    }


    @Test
    fun should_observe_shopping_cart_change_when_remove_product() {
        // Given
        val product = productData.domain.product
        val observer = searchViewModel.observeShoppingCart().test()
        // When
        shoppingCart.add(product)
        shoppingCart.delete(product)
        // Then
        observer.assertValueCount(3)
        observer.assertValueAt(1) { infos -> infos is ToolbarShoppingCartSummary.Model.FilledCart }
        observer.assertValueAt(2) { infos -> infos is ToolbarShoppingCartSummary.Model.EmptyCart }
    }

    @Test
    fun should_observe_network_even_when_stream_do_not_complete() {
        given(networkInfoStream.observeNetworkInfo()).willReturn(
                Observable.create<NetworkInfo> {
                    it.onNext(NetworkInfo(false))
                    it.onNext(NetworkInfo(true))
                    //Do not complete on purpose
                })

        val testObserver = TestObserver<NetworkInfo>()
        searchViewModel.observeNetworkInfo().subscribe(testObserver)

        testObserver.assertValue { !it.isConnected }
        testObserver.assertComplete()
    }


    @Test
    fun should_emit_last_results_whenever_an_observer_subscribes() {
        // Given
        given(productSearchRepository.searchProduct(any(), any())).will {
            Single.create<List<Product>> { emitter -> emitter.onSuccess(listOf()) }
        }
        searchViewModel.setSearchQuery("Any Query")
        // When
        val observer = searchViewModel.observeShoppingCart().test()
        // Then
        observer.assertValueCount(1)
        observer.assertNotComplete()
    }

    @Test
    fun should_get_next_pages_when_requesting_next_page() {
        // Given
        val product = productData.domain.product
        val product1 = product.copy(ean13 = "firstProduct")
        val product2 = product.copy(ean13 = "secondProduct")
        val product3 = product.copy(ean13 = "thirdProduct")
        given(productSearchRepository.searchProduct(any(), argThat { it.pageIndex == 1 }))
                .willReturn(Single.just(ProductList(totalCount = 3, lastPageIndex = 1, filters = emptyList(), totalPageCount = 3, products = listOf(product1))))
        given(productSearchRepository.searchProduct(any(), argThat { it.pageIndex == 2 }))
                .willReturn(Single.just(ProductList(totalCount = 3, lastPageIndex = 2, filters = emptyList(), totalPageCount = 3, products = listOf(product2))))
        given(productSearchRepository.searchProduct(any(), argThat { it.pageIndex == 3 }))
                .willReturn(Single.just(ProductList(totalCount = 3, lastPageIndex = 3, filters = emptyList(), totalPageCount = 3, products = listOf(product3))))

        val errors = searchViewModel.observeErrors().test()
        val products = searchViewModel.observeSearchResults().test()

        // When
        searchViewModel.setSearchQuery("Anything")
        searchViewModel.nextPage()
        searchViewModel.nextPage()

        // Then
        errors.assertValueCount(0)
        products.assertValueCount(3)
                .assertValueAt(0) { it.models.map { it.product } == listOf(product1) }
                .assertValueAt(1) { it.models.map { it.product } == listOf(product1, product2) }
                .assertValueAt(2) { it.models.map { it.product } == listOf(product1, product2, product3) }
    }

    @Test
    fun should_succeed_with_latest_page_and_report_bug_silently_when_a_page_error_happens() {
        // Given
        given(productSearchRepository.searchProduct(any(), argThat { it.text == "query" })).willReturn(Single.just(
                ProductList(
                        totalCount = 1,
                        lastPageIndex = 2,
                        totalPageCount = 1,
                        products = listOf(productData.domain.product),
                        filters = emptyList()
                ))
        )
        val searchResult = searchViewModel.observeSearchResults().test()
        val errors = searchViewModel.observeErrors().test()

        // When
        searchViewModel.setSearchQuery("query")

        // Then
        searchResult.assertValueCount(1)
                .assertValueAt(0) { it.models[0].product == productData.domain.product }
                .assertNoErrors()
        errors.assertValueCount(0)
                .assertNoErrors()
        verify(errorReporter, once()).reportError(any())
    }

    @Test
    fun should_reset_paging_when_new_query_text() {
        // Given
        given(productSearchRepository.searchProduct(any(), argThat { it.pageIndex == 1 })).willReturn(Single.just(
                ProductList(
                        totalCount = 1,
                        lastPageIndex = 1,
                        totalPageCount = 1,
                        products = listOf(productData.domain.product),
                        filters = emptyList()
                ))
        )
        given(productSearchRepository.searchProduct(any(), argThat { it.pageIndex == 2 })).willReturn(Single.just(
                ProductList(
                        totalCount = 1,
                        lastPageIndex = 2,
                        totalPageCount = 1,
                        products = listOf(productData.domain.product),
                        filters = emptyList()
                ))
        )
        val searchResult = searchViewModel.observeSearchResults().test()
        val errors = searchViewModel.observeErrors().test()

        // When
        searchViewModel.setSearchQuery("query")
        searchViewModel.nextPage()
        searchViewModel.setSearchQuery("other")

        // Then
        searchResult.assertValueCount(3)
                .assertValueAt(0) { it.models[0].product == productData.domain.product }
                .assertValueAt(1) { it.models[0].product == productData.domain.product }
                .assertValueAt(2) { it.models[0].product == productData.domain.product }
                .assertNoErrors()
        errors.assertValueCount(0)
                .assertNoErrors()
        inOrder(productSearchRepository) {
            verify(productSearchRepository).searchProduct(any(), argThat { it.pageIndex == 1 && it.text == "query" })
            verify(productSearchRepository).searchProduct(any(), argThat { it.pageIndex == 2 && it.text == "query" })
            verify(productSearchRepository).searchProduct(any(), argThat { it.pageIndex == 1 && it.text == "other" })
            verifyNoMoreInteractions()
        }
        verify(errorReporter, never()).reportError(any())
    }

    private fun mockedRandomProductFixedEan(int: Int): Product {
        val random = Random()
        return Data().domain.product.copy(ean13 = "${int}",
                                          brand = "Brand" + "${random.nextInt(100)}",
                                          label = "Label" + "${random.nextInt(100)}",
                                          conditioning = "Conditionning" + "${random.nextInt(100)}",
                                          initialPrice = random.nextDouble())
    }
}
