package com.intermarche.moninter.ui.search

import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.data.ProductRepository
import com.intermarche.moninter.data.ProductRepository.Query
import com.intermarche.moninter.network.NetworkInfo
import com.intermarche.moninter.network.NetworkInfoService
import com.intermarche.moninter.network.product.Product
import com.intermarche.moninter.network.product.Product.PriceType
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import io.reactivex.schedulers.Schedulers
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
import java.util.Locale


@RunWith(RobolectricTestRunner::class)
@Config(constants = BuildConfig::class, sdk = intArrayOf(21))
class SearchViewModelTest {

    @Rule @JvmField val mockitoRule = MockitoJUnit.rule()

    @Mock lateinit var networkInfoService: NetworkInfoService
    @Mock lateinit var productRepository: ProductRepository

    private lateinit var searchViewModel: SearchViewModel

    @Before
    fun before() {
        MockitoAnnotations.initMocks(SearchViewModelTest::class.java)
        searchViewModel = SearchViewModel(networkInfoService, productRepository, Locale.FRANCE)
    }

    fun after() {
        Mockito.validateMockitoUsage()
    }

    @Test
    fun should_compute_search_when_new_query_is_set() {
        given(productRepository.searchProduct(Query(0, "query"))).will {
            Single.create<List<Product>> { emitter -> emitter.onSuccess(arrayListOf()) }
        }

        val observer = TestObserver<List<SearchViewModel.Result>>()
        searchViewModel.observeSearchResults(Schedulers.trampoline()).subscribe(observer)
        searchViewModel.setSearchQuery(0, "query")

        observer.assertValueCount(1)
        observer.assertNotComplete()
    }

    @Test
    fun should_not_compute_search_when_no_query_is_set() {
        val observer = TestObserver<List<SearchViewModel.Result>>()
        searchViewModel.observeSearchResults(Schedulers.trampoline()).subscribe(observer)

        observer.assertNoValues()
        observer.assertNotComplete()
    }

    @Test
    fun should_format_search_results() {
        given(productRepository.searchProduct(Query(0, "query"))).will {
            Single.create<List<Product>> { emitter ->
                emitter.onSuccess(listOf(Product(ean13 = "3571492480009",
                                                 weightVolume = 130,
                                                 brand = "labeyrie",
                                                 label = "Saumon fumé BIO",
                                                 conditioning = "La barquette de 4 tranches ",
                                                 price = 7.43,
                                                 priceType = PriceType("€/Kilo"),
                                                 imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg")))
            }
        }

        val observer = TestObserver<List<SearchViewModel.Result>>()
        searchViewModel.observeSearchResults(Schedulers.trampoline()).subscribe(observer)
        searchViewModel.setSearchQuery(0, "query")

        observer.assertValue { value ->
            value[0].run {
                description.toString() == "labeyrie Saumon fumé BIO"
                        && conditioning == "La barquette de 4 tranches "
                        && formattedPrice == "7,43 €"
                        && formattedWeightVolumePrice == "57,15 €/Kilo"
                        && imageUrl == "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg"
            }
        }
        observer.assertNotComplete()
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
}