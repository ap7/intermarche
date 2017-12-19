package com.intermarche.moninter.ui.search

import com.google.gson.Gson
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.any
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnit
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Currency
import java.util.Locale
import java.util.Random
import io.reactivex.schedulers.Schedulers as RxScheduler

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class SearchViewModelTest {

    @Rule
    @JvmField
    val mockitoRule = MockitoJUnit.rule()

    @Mock lateinit var networkInfoStream: NetworkInfoStream
    @Mock lateinit var productSearchRepository: ProductSearchRepository
    @Mock lateinit var prefsStorage: PreferencesStorage

    private val product = Product(ean13 = "3571492480009",
                                  volume = 130,
                                  brand = "labeyrie",
                                  label = "Saumon fumé BIO",
                                  conditioning = "La barquette de 4 tranches ",
                                  priceOrigin = null,
                                  price = 7.43,
                                  minQuantity = 1,
                                  maxQuantity = 99,
                                  stock = 500,
                                  quantityInterval = 1,
                                  measureUnit = "g",
                                  measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo",
                                                                                ratio = 1000,
                                                                                price = 57.15),
                                  type = PU,
                                  imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                  stockFlag = false)

    private lateinit var searchViewModel: SearchViewModel
    private lateinit var shoppingCart: ShoppingCart
    private val locale = Locale.FRANCE
    @Before
    fun before() {
        ItmSchedulers.init(computation = RxScheduler.trampoline(),
                           io = RxScheduler.trampoline())

        MockitoAnnotations.initMocks(SearchViewModelTest::class.java)
        shoppingCart = MemoryShoppingCart(listOf())
        searchViewModel = SearchViewModel(networkInfoStream,
                                          productSearchRepository,
                                          shoppingCart,
                                          IntermarcheLocalPreferences(prefsStorage, Gson()),
                                          locale)
    }

    fun after() {
        Mockito.validateMockitoUsage()
    }

    @Test
    fun should_compute_search_when_new_query_is_set() {
        given(prefsStorage.get(any())).willReturn(Gson().toJson(mockedStore("pdvId")))
        given(productSearchRepository.searchProduct(any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 0,
                                              pageIndex = 0,
                                              totalPageCount = 0,
                                              products = listOf(),
                                              filters = listOf()))
            }
        }
        val observer = TestObserver<List<ProductCellLayout.Model>>()
        searchViewModel.observeSearchResults().subscribe(observer)
        searchViewModel.setSearchQuery("query")
        searchViewModel.setSearchQuery("query")

        observer.assertValueCount(2)
        observer.assertNotComplete()
    }

    @Test
    fun should_compute_search_with_sort_order_default_when_no_sort_order_set() {
        given(prefsStorage.get(any())).willReturn(Gson().toJson(mockedStore("pdvId")))
        given(productSearchRepository.searchProduct(any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 0,
                                              pageIndex = 0,
                                              totalPageCount = 0,
                                              products = listOf(),
                                              filters = listOf()))
            }
        }

        val observer = TestObserver<List<ProductCellLayout.Model>>()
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

        given(prefsStorage.get(any())).willReturn(Gson().toJson(mockedStore("pdvId")))
        given(productSearchRepository.searchProduct(Query("pdvId", "query"))).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 0,
                                              pageIndex = 0,
                                              totalPageCount = 0,
                                              products = defaultList1,
                                              filters = listOf()))
            }
        }
        given(productSearchRepository.searchProduct(Query("pdvId", "query", sortCriteria = Query.SortCriteria.PRICE, sortOrder = Query.SortOrder.ASCENDING))).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 0,
                                              pageIndex = 0,
                                              totalPageCount = 0,
                                              products = priceAscList2,
                                              filters = listOf()))
            }
        }
        given(productSearchRepository.searchProduct(Query("pdvId", "query", sortCriteria = Query.SortCriteria.PRICE_PER_KILO, sortOrder = Query.SortOrder.DESCENDING))).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 0,
                                              pageIndex = 0,
                                              totalPageCount = 0,
                                              products = capDescList3,
                                              filters = listOf()))
            }
        }
        val observer = TestObserver<List<ProductCellLayout.Model>>()
        searchViewModel.observeSearchResults().subscribe(observer)
        searchViewModel.setSearchQuery("query")
        searchViewModel.setSort(Sort.PRICE_ASCENDING)
        searchViewModel.setSort(Sort.PRICE_PER_KILO_DESCENDING)

        observer.assertValueCount(3)
        observer.assertValueAt(0, { it -> it[0].product.ean13 == defaultList1[0].ean13 })
        observer.assertValueAt(1, { it -> it[0].product.ean13 == priceAscList2[0].ean13 })
        observer.assertValueAt(2, { it -> it[0].product.ean13 == capDescList3[0].ean13 })
        observer.assertNotComplete()
    }

    @Test
    fun should_not_compute_search_when_no_query_is_set() {
        val observer = TestObserver<List<ProductCellLayout.Model>>()
        searchViewModel.observeSearchResults().subscribe(observer)

        observer.assertNoValues()
        observer.assertNotComplete()
    }

    @Test
    fun should_format_search_results() {
        given(prefsStorage.get(any())).willReturn(Gson().toJson(mockedStore("pdvId")))

        given(productSearchRepository.searchProduct(any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 1,
                                              pageIndex = 0,
                                              totalPageCount = 1,
                                              products = listOf(Product(ean13 = "3571492480009",
                                                                        volume = 130,
                                                                        brand = "labeyrie",
                                                                        label = "Saumon fumé BIO",
                                                                        conditioning = "La barquette de 4 tranches ",
                                                                        priceOrigin = null,
                                                                        price = 7.43,
                                                                        measureUnit = "g",
                                                                        measureUnitCalculated = MeasureUnitCalculated("€/Kilo", 1000, 57.15),
                                                                        minQuantity = 1,
                                                                        maxQuantity = 99,
                                                                        stock = 500,
                                                                        quantityInterval = 1,
                                                                        type = PU,
                                                                        imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                                                        stockFlag = false)),
                                              filters = listOf()))
            }
        }

        val observer = TestObserver<List<ProductCellLayout.Model>>()
        searchViewModel.observeSearchResults().subscribe(observer)
        searchViewModel.setSearchQuery("query")

        observer.assertValue { value ->
            value[0].run {
                description.toString() == "labeyrie - Saumon fumé BIO"
                        && price.toString() == "7,43 €"
                        && unitMeasurePrice == "57,15 €/Kilo"
            }
        }
        observer.assertNotComplete()
    }

    @Test
    fun should_observe_error_when_error_in_search() {
        given(prefsStorage.get(any())).willReturn(Gson().toJson(mockedStore("pdvId")))
        given(productSearchRepository.searchProduct(any())).will {
            Single.create<List<Product>> { emitter -> emitter.onError(NetworkUnavailableException("message")) }
        }

        val resultObserver = TestObserver<List<ProductCellLayout.Model>>()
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
        given(prefsStorage.get(any())).willReturn(Gson().toJson(mockedStore("pdvId")))
        given(productSearchRepository.searchProduct(any())).will {
            Single.create<List<Product>> { emitter -> emitter.onError(NetworkUnavailableException("message")) }
        }

        val resultObserver = TestObserver<List<ProductCellLayout.Model>>()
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
        val observer = TestObserver<Triple<String, Int, Collection<ShoppingCart.Item>>>()
        searchViewModel.observeShoppingCart().subscribe(observer)
        shoppingCart.add(product)
        shoppingCart.add(product)
        observer.assertValueCount(3)
        observer.assertValueAt(1) { (formattedPrice, count) ->
            formattedPrice == PriceFormatter.format(locale, Currency.getInstance("EUR"), product.price)
                    && count == 1
        }
        observer.assertValueAt(2) { (formattedPrice, count) ->
            formattedPrice == PriceFormatter.format(locale, Currency.getInstance("EUR"), 2 * product.price)
                    && count == 1
        }
    }


    @Test
    fun should_observe_shopping_cart_change_when_remove_product() {
        val observer = TestObserver<Triple<String, Int, Collection<ShoppingCart.Item>>>()
        searchViewModel.observeShoppingCart().subscribe(observer)
        shoppingCart.add(product)
        shoppingCart.delete(product)
        observer.assertValueCount(3)
        observer.assertValueAt(1) { (formattedPrice, count) ->
            formattedPrice == PriceFormatter.format(locale, Currency.getInstance("EUR"), product.price)
                    && count == 1
        }
        observer.assertValueAt(2) { (formattedPrice, count) ->
            formattedPrice == PriceFormatter.format(locale, Currency.getInstance("EUR"), 0.0)
                    && count == 0
        }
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
        given(productSearchRepository.searchProduct(any())).will {
            Single.create<List<Product>> { emitter -> emitter.onSuccess(listOf()) }
        }
        searchViewModel.setSearchQuery("Any Query")
        val observer = TestObserver<Triple<String, Int, Collection<ShoppingCart.Item>>>()
        // When
        searchViewModel.observeShoppingCart().subscribe(observer)
        // Then
        observer.assertValueCount(1)
        observer.assertNotComplete()
    }

    private fun mockedStore(id: String) = Store(id = id,
                                                address = Address(address = null,
                                                                  additionalAddress = null,
                                                                  latLon = LatLon(0.0, 0.0),
                                                                  postCode = null,
                                                                  region = null,
                                                                  townLabel = ""),
                                                contact = null,
                                                distance = 1234,
                                                eCommerceServices = null,
                                                modelLabel = "",
                                                openingDays = null,
                                                openTill = null,
                                                services = null,
                                                tradeNameLabel = "")

    private fun mockedRandomProductFixedEan(int: Int): Product {
        val random = Random()
        return Product("${int}", "Brand" + "${random.nextInt(100)}",
                       "Label" + "${random.nextInt(100)}", "Conditionning" + "${random.nextInt(100)}",
                       null, random.nextDouble(), null, 1, 99, 1, null, PU, "Kg",
                       MeasureUnitCalculated("Kg", 1, random.nextDouble()), null, null, null,
                       stockFlag = false)
    }
}
