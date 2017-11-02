package com.intermarche.moninter.ui.search

import com.google.gson.Gson
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.product.ProductRepository
import com.intermarche.moninter.domain.product.ProductRepository.Query
import com.intermarche.moninter.domain.product.ProductRepository.SortOrder.CAP_DESC
import com.intermarche.moninter.domain.product.ProductRepository.SortOrder.DEFAULT
import com.intermarche.moninter.domain.product.ProductRepository.SortOrder.PRICE_ASC
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.data.network.NetworkInfo
import com.intermarche.moninter.data.network.NetworkInfoService
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.any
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
import java.util.Currency
import java.util.Locale
import java.util.Random
import io.reactivex.schedulers.Schedulers as RxScheduler

@RunWith(RobolectricTestRunner::class)
class SearchViewModelTest {

    @Rule
    @JvmField
    val mockitoRule = MockitoJUnit.rule()

    @Mock lateinit var networkInfoService: NetworkInfoService
    @Mock lateinit var productRepository: ProductRepository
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
        searchViewModel = SearchViewModel(networkInfoService,
                                          productRepository,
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
        given(productRepository.searchProduct(any())).will {
            Single.create<List<ProductJson>> { emitter -> emitter.onSuccess(arrayListOf()) }
        }
        val observer = TestObserver<List<ProductCellLayout.Model>>()
        searchViewModel.observeSearchResults(ItmSchedulers.trampoline()).subscribe(observer)
        searchViewModel.setSearchQuery("query")
        searchViewModel.setSearchQuery("query")

        observer.assertValueCount(2)
        observer.assertNotComplete()
    }

    @Test
    fun should_compute_search_with_sort_order_default_when_no_sort_order_set() {
        given(prefsStorage.get(any())).willReturn(Gson().toJson(mockedStore("pdvId")))
        given(productRepository.searchProduct(Query("pdvId", "query", 0, DEFAULT))).will {
            Single.create<List<ProductJson>> { emitter -> emitter.onSuccess(arrayListOf()) }
        }

        val observer = TestObserver<List<ProductCellLayout.Model>>()
        searchViewModel.observeSearchResults(ItmSchedulers.trampoline()).subscribe(observer)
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
        given(productRepository.searchProduct(Query("pdvId", "query", 0, DEFAULT))).will {
            Single.create<List<Product>> { emitter -> emitter.onSuccess(defaultList1) }
        }
        given(productRepository.searchProduct(Query("pdvId", "query", 0, PRICE_ASC))).will {
            Single.create<List<Product>> { emitter -> emitter.onSuccess(priceAscList2) }
        }
        given(productRepository.searchProduct(Query("pdvId", "query", 0, CAP_DESC))).will {
            Single.create<List<Product>> { emitter -> emitter.onSuccess(capDescList3) }
        }
        val observer = TestObserver<List<ProductCellLayout.Model>>()
        searchViewModel.observeSearchResults(ItmSchedulers.trampoline()).subscribe(observer)
        searchViewModel.setSearchQuery("query")
        searchViewModel.setSortOrder(PRICE_ASC)
        searchViewModel.setSortOrder(CAP_DESC)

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

        given(productRepository.searchProduct(any())).will {
            Single.create<List<Product>> { emitter ->
                emitter.onSuccess(listOf(Product(ean13 = "3571492480009",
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
                                                 stockFlag = false)))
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
        given(productRepository.searchProduct(any())).will {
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
        given(productRepository.searchProduct(any())).will {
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
        shoppingCart.update(product.ean13, 0)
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
    fun should_emit_network_not_available_when_not_connected() {
        testNetworkInfoService(false)
    }

    @Test
    fun should_emit_network_available_when_connected() {
        testNetworkInfoService(true)
    }

    private fun testNetworkInfoService(isConnected: Boolean) {
        given(networkInfoService.getNetworkInfo()).willReturn(NetworkInfo(isConnected))

        val testObserver = TestObserver<NetworkInfo>()
        searchViewModel.observeNetworkInfo().subscribe(testObserver)

        testObserver.assertValue(NetworkInfo(isConnected))
        testObserver.assertComplete()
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
                       MeasureUnitCalculated("Kg", 1, random.nextDouble()), null, null, null, "",
                       stockFlag = false)
    }
}
