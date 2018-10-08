package com.intermarche.moninter.ui.search

import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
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
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnit
import org.mockito.junit.MockitoRule
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale
import java.util.Random
import com.intermarche.moninter.ui.product.Data as ProductData
import com.intermarche.moninter.ui.shared.views.product.filter.Data as FilterData
import com.intermarche.moninter.ui.store.Data as StoreData
import io.reactivex.schedulers.Schedulers as RxScheduler

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class SearchViewModelTest {

    @Rule
    @JvmField
    val mockitoRule: MockitoRule = MockitoJUnit.rule()

    @Mock private lateinit var networkInfoStream: NetworkInfoStream
    @Mock private lateinit var productSearchRepository: ProductSearchRepository
    @Mock private lateinit var storesManager: UserStoresManager
    @Mock private lateinit var errorReporter: ExceptionReporter
    private val productData = ProductData()
    private val storeData = StoreData()
    private val filterData = FilterData()
    private lateinit var searchViewModel: SearchViewModel
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var resources: AndroidResources

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(SearchViewModelTest::class.java)
        shoppingCart = MemoryShoppingCart(listOf())
        given(storesManager.getStoreOrError()).willReturn(Single.just(storeData.domain.store.copy(id = "pdvId")))
        resources = AndroidResources(RuntimeEnvironment.application)
        searchViewModel = SearchViewModel(networkInfoStream,
                                          productSearchRepository,
                                          shoppingCart,
                                          storesManager,
                                          Locale.FRANCE,
                                          resources,
                                          errorReporter)
    }

    @Test
    fun should_compute_search_when_new_query_is_set() {
        // Given
        given(productSearchRepository.searchProduct(any(), any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 0,
                                              lastPageIndex = 1,
                                              totalPageCount = 1,
                                              products = listOf(),
                                              filters = listOf()))
            }
        }
        val observer = searchViewModel.searchResults.test()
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
    fun should_compute_search_when_new_sort_order_is_set() {
        // Given
        val defaultList1 = listOf(mockedRandomProductFixedEan(1))
        val priceAscList2 = listOf(mockedRandomProductFixedEan(2))
        val capDescList3 = listOf(mockedRandomProductFixedEan(3))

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
        val observer = searchViewModel.searchResults.test()
        searchViewModel.setSearchQuery("query", emptyList())
        // When
        searchViewModel.setSort(Sort.PRICE_ASCENDING)
        searchViewModel.setSort(Sort.PRICE_PER_KILO_DESCENDING)
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(6)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.asSuccess().data.products[0].product.ean13 == defaultList1[0].ean13 }
                .assertValueAt(2) { it.loading }
                .assertValueAt(3) { it.asSuccess().data.products[0].product.ean13 == priceAscList2[0].ean13 }
                .assertValueAt(4) { it.loading }
                .assertValueAt(5) { it.asSuccess().data.products[0].product.ean13 == capDescList3[0].ean13 }
    }

    @Test
    fun should_compute_search_when_new_filters_are_set() {
        // Given
        val filters = filterData.domain.all
        val uiFilters = filterData.ui.allInSearch
        val uiSelectedFilters = uiFilters.clone().apply {
            forEach { it.filters.forEach { if (it.name in listOf(filterData.ui.filter12.name, filterData.ui.filter41.name)) it.isSelected = true } }
        }
        val expected = uiFilters.clone().apply {
            forEach { it.filters.forEach { if (it.name in listOf(filterData.ui.filter12.name, filterData.ui.filter41.name)) it.isSelected = true } }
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
        val observer = searchViewModel.searchResults.test()
        searchViewModel.setSearchQuery("query", emptyList())
        // When
        searchViewModel.setFilters(uiSelectedFilters)
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(4)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.asSuccess().data.filters == uiFilters }
                .assertValueAt(2) { it.loading }
                .assertValueAt(3) { it.asSuccess().data.filters == expected }
    }

    @Test
    fun should_not_compute_search_when_no_query_is_set() {
        val observer = searchViewModel.searchResults.test()

        observer.assertNotComplete()
                .assertNoErrors()
                .assertNoValues()
    }

    @Test
    fun should_format_search_results() {
        val product = productData.domain.product.copy(brand = "labeyrie",
                                                      label = "Saumon fumé BIO",
                                                      initialPrice = 7.43,
                                                      priceUnitLabel = "€/Kilo",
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

        val observer = searchViewModel.searchResults.test()
        searchViewModel.setSearchQuery("query", emptyList())

        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) {
                    it.asSuccess().data.products[0].run {
                        description.toString() == "labeyrie - Saumon fumé BIO"
                                && price.toString() == "7,43 €"
                                && pricePerUnit == "7,43 €/Kilo"
                    }
                }
    }

    @Test
    fun should_observe_error_when_error_in_search() {
        // Given
        given(productSearchRepository.searchProduct(any(), any())).will {
            Single.create<List<Product>> { emitter -> emitter.onError(NetworkUnavailableException("message")) }
        }
        val observer = searchViewModel.searchResults.test()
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
        given(productSearchRepository.searchProduct(any(), any())).will {
            Single.create<List<Product>> { emitter -> emitter.onError(NetworkUnavailableException("message")) }
        }
        val observer = searchViewModel.searchResults.test()
        // When
        searchViewModel.setSearchQuery("Any Query", emptyList())
        searchViewModel.retrySearch()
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
    fun should_observe_shopping_cart_change_when_add_product() {
        // Given
        val product = productData.domain.product
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(storeData.domain.store)))
        val observer = searchViewModel.observeShoppingCart().test()
        // When
        shoppingCart.add(product.copy(ean13 = "1"))
        shoppingCart.add(product.copy(ean13 = "2"))
        // Then
        observer.assertValueCount(3)
                .assertValueAt(1) { infos -> infos is ToolbarShoppingCartSummary.Model.FilledCart }
                .assertValueAt(2) { infos -> infos is ToolbarShoppingCartSummary.Model.FilledCart }
    }


    @Test
    fun should_observe_shopping_cart_change_when_remove_product() {
        // Given
        val product = productData.domain.product
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(storeData.domain.store)))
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
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(storeData.domain.store)))
        searchViewModel.setSearchQuery("Any Query", emptyList())
        // When
        val observer = searchViewModel.observeShoppingCart().test()
        // Then
        observer.assertValueCount(1)
                .assertNotComplete()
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

        val observer = searchViewModel.searchResults.test()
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
                .assertValueAt(3) { it.asSuccess().data.products.map { it.product } == listOf(product1, product2) }
                .assertValueAt(4) { it.loading }
                .assertValueAt(5) { it.asSuccess().data.products.map { it.product } == listOf(product1, product2, product3) }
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
        val observer = searchViewModel.searchResults.test()
        // When
        searchViewModel.setSearchQuery("query", emptyList())
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.asSuccess().data.products[0].product == productData.domain.product }
        verify(errorReporter, once()).reportError(any())
    }

    @Test
    fun should_reset_paging_when_new_query_text() {
        // Given
        val product = productData.domain.product
        given(productSearchRepository.searchProduct(any(), argThat { it.pageIndex == 1 })).willReturn(Single.just(
                ProductList(
                        totalCount = 1,
                        lastPageIndex = 1,
                        totalPageCount = 1,
                        products = listOf(product),
                        filters = emptyList()
                ))
        )
        given(productSearchRepository.searchProduct(any(), argThat { it.pageIndex == 2 })).willReturn(Single.just(
                ProductList(
                        totalCount = 1,
                        lastPageIndex = 2,
                        totalPageCount = 1,
                        products = listOf(product),
                        filters = emptyList()
                ))
        )
        val observer = searchViewModel.searchResults.test()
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
                .assertValueAt(3) { it.asSuccess().data.products.map { it.product } == listOf(product, product) }
                .assertValueAt(4) { it.loading }
                .assertValueAt(5) { it.asSuccess().data.products.map { it.product } == listOf(product) }

        inOrder(productSearchRepository) {
            verify(productSearchRepository).searchProduct(any(), argThat { it.pageIndex == 1 && it.text == "query" })
            verify(productSearchRepository).searchProduct(any(), argThat { it.pageIndex == 2 && it.text == "query" })
            verify(productSearchRepository).searchProduct(any(), argThat { it.pageIndex == 1 && it.text == "other" })
            verifyNoMoreInteractions()
        }
        verify(errorReporter, never()).reportError(any())
    }

    @Test
    fun should_remove_filter_and_fire_new_query() {
        // Given
        val uiFiltersAvailable = filterData.ui.allInSearch
        val uiFiltersWithTwoFiltersSelected = uiFiltersAvailable.clone().apply {
            forEach { it.filters.forEach { if (it.name in listOf(filterData.ui.filter11.name, filterData.ui.filter41.name)) it.isSelected = true } }
        }
        val uiFiltersWithOneFiltersSelected = uiFiltersAvailable.clone().apply {
            forEach { it.filters.forEach { if (it.name == filterData.ui.filter11.name) it.isSelected = true } }
        }
        given(productSearchRepository.searchProduct(any(), any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 0,
                                              lastPageIndex = 1,
                                              totalPageCount = 1,
                                              products = listOf(),
                                              filters = filterData.domain.all))
            }
        }
        val observer = searchViewModel.searchResults.test()
        searchViewModel.setSearchQuery("query", emptyList())
        searchViewModel.setFilters(uiFiltersWithTwoFiltersSelected)
        // When
        searchViewModel.removeFilter(filterData.ui.filter41.filter)
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(6)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.asSuccess().data.filters == uiFiltersAvailable }
                .assertValueAt(2) { it.loading }
                .assertValueAt(3) { it.asSuccess().data.filters == uiFiltersWithTwoFiltersSelected }
                .assertValueAt(4) { it.loading }
                .assertValueAt(5) { it.asSuccess().data.filters == uiFiltersWithOneFiltersSelected }
    }

    @Test
    fun should_searchWithFilter_when_searchQuery_has_filter() {
        //Given
        val query: Query = Query(text = "query", filters = listOf(filterData.domain.filter11))
        given(productSearchRepository.searchProduct(any(), eq(query))).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 0,
                                              lastPageIndex = 1,
                                              totalPageCount = 1,
                                              products = listOf(),
                                              filters = listOf(filterData.domain.filter11)))
            }
        }
        //When
        val observer = searchViewModel.searchResults.test()
        searchViewModel.setSearchQuery("query", listOf(filterData.domain.filter11))
        //Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(2)

        verify(productSearchRepository).searchProduct(any(), argThat { it.pageIndex == 1 && it.text == "query" && it.filters == listOf(filterData.domain.filter11) })

    }

    private fun mockedRandomProductFixedEan(int: Int): Product {
        val random = Random()
        return productData.domain.product.copy(ean13 = "${int}",
                                               brand = "Brand" + "${random.nextInt(100)}",
                                               label = "Label" + "${random.nextInt(100)}",
                                               conditioning = "Conditionning" + "${random.nextInt(100)}",
                                               initialPrice = random.nextDouble())
    }
}
