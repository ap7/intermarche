package com.intermarche.moninter.ui.product.families

import android.os.Build
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.domain.NetworkUnavailableException
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.shared.views.product.filter.Mode.CATEGORY
import com.intermarche.moninter.ui.shared.views.product.filter.clone
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.times
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.Mockito.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.DayOfWeek.MONDAY
import org.threeten.bp.DayOfWeek.TUESDAY
import org.threeten.bp.DayOfWeek.WEDNESDAY
import org.threeten.bp.LocalTime
import java.util.Locale
import com.intermarche.moninter.ui.shared.views.product.filter.Data as FilterData

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ProductListViewModelTest {

    private val locale: Locale = Locale.FRANCE
    private val shoppingCart: ShoppingCart = mock()
    private val repository: ProductSearchRepository = mock()
    private lateinit var viewModel: ProductListViewModel
    private lateinit var resources: AndroidResources
    private val exceptionReporter: ExceptionReporter = mock()
    private val storesManager: UserStoresManager = mock()
    private val adsFactory: AdsFactory = mock()
    private val remoteParamsUseCase: RemoteParamsUseCase = mock()

    @Before
    fun before() {
        ItmSchedulers.init(computation = Schedulers.trampoline(),
                           io = Schedulers.trampoline(),
                           mainThread = Schedulers.trampoline())
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        given(shoppingCart.getItems()).willReturn(emptyList())
        given(shoppingCart.observeItems(ALL)).willReturn(Observable.just(emptyList()))
        resources = AndroidResources(RuntimeEnvironment.application)
        viewModel = ProductListViewModel(repository, shoppingCart, locale, storesManager, resources, mock(), exceptionReporter, tagContext = mock(), adsFactory = adsFactory, modeFilter = CATEGORY, remoteParamsUseCase = remoteParamsUseCase)
    }

    @Test
    fun should_trigger_product_list() {
        // Given
        given(repository.getProductByQuery(any(), any(), any())).willReturn(Single.just(monoProductList))

        // When
        val observer = viewModel.productList.test()
        viewModel.setCategory(category)

        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.success }
    }

    @Test
    fun should_trigger_error() {
        // Given
        given(repository.getProductByQuery(any(), any(), any())).willReturn(Single.error(Exception()))
        val observer = viewModel.productList.test()
        // When
        viewModel.setCategory(category)
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.error }
    }

    @Test
    fun should_not_observe_error_on_searchProductObservable_but_on_error_relay_when_inconsistent_result() {
        // Given
        given(repository.getProductByQuery(any(), any(), any())).willReturn(Single.just(ProductList(totalCount = 1, filters = emptyList(), totalPageCount = 1, lastPageIndex = 2, products = listOf(product), containsAlcohol = false)))
        val observer = viewModel.productList.test()
        // When
        viewModel.setCategory(category)
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.asSuccess().data.products.map { it.product } == listOf(product) }
        verify(exceptionReporter, times(1)).reportError(any())
    }

    @Test
    fun should_retry() {
        // Given
        var triggerError = true
        given(repository.getProductByQuery(any(), any(), any()))
                .willReturn(Single.fromObservable(Observable.fromCallable<ProductList> {
                    when (triggerError) {
                        true -> {
                            triggerError = false
                            throw Exception()
                        }
                        else -> {
                            monoProductList
                        }
                    }
                }))
        val observer = viewModel.productList.test()
        // When
        viewModel.setCategory(category)
        viewModel.retry()
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(4)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.error }
                .assertValueAt(2) { it.loading }
                .assertValueAt(3) { it.success }
    }

    @Test
    fun should_sort() {
        // Given
        given(repository.getProductByQuery(any(), any(), any())).willReturn(Single.fromObservable(Observable.just(monoProductList)))
        val observer = viewModel.productList.test()
        // When
        viewModel.setCategory(category)
        viewModel.setSort(Sort.PRICE_ASCENDING)
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(4)
    }

    @Test
    fun should_filter() {
        // Given
        given(repository.getProductByQuery(any(), any(), any())).willReturn(Single.fromObservable(Observable.just(monoProductList)))
        val observer = viewModel.productList.test()
        // When
        viewModel.setCategory(category)
        viewModel.setFilters(listOf(mock()))
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(4)
    }

    @Test
    fun should_add_or_update_shopping_cart_item() {
        // Given
        given(remoteParamsUseCase.getRemoteAddToCartCountToAlert()).willReturn(Single.just(2) )
        // When
        viewModel.updateItemQuantity(product, 2)

        // Then
        verify(shoppingCart).addProductIntoCart(eq(product), eq(2), eq(true), ArgumentMatchers.isNull(), offerId = ArgumentMatchers.isNull())
    }

    @Test
    fun should_add_pages_when_invoking_next_page() {
        // Given
        val product1 = product
        val product2 = product.copy(idProduit = "anotherOne")
        val product3 = product.copy(idProduit = "yetAnotherOne")
        given(repository.getProductByQuery(any(), argThat { it.pageIndex == 1 }, any())).willReturn(Single.just(ProductList(21, 1, 3, listOf(product1), emptyList(), containsAlcohol = false)))
        given(repository.getProductByQuery(any(), argThat { it.pageIndex == 2 }, any())).willReturn(Single.just(ProductList(21, 2, 3, listOf(product2), emptyList(), containsAlcohol = false)))
        given(repository.getProductByQuery(any(), argThat { it.pageIndex == 3 }, any())).willReturn(Single.just(ProductList(21, 3, 3, listOf(product3), emptyList(), containsAlcohol = false)))

        val observer = viewModel.productList.test()
        viewModel.setCategory(category)

        // When
        viewModel.nextPage() // Will load page 2
        viewModel.nextPage() // Will load page 3

        // Then
        observer.assertValueCount(6)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.asSuccess().data.products.map { it.product } == listOf(product1) }
                .assertValueAt(2) { it.loading }
                .assertValueAt(3) { it.asSuccess().data.products.map { it.product } == listOf(product1, product2) }
                .assertValueAt(4) { it.loading }
                .assertValueAt(5) { it.asSuccess().data.products.map { it.product } == listOf(product1, product2, product3) }
    }

    @Ignore
    @Test
    fun should_reinitialize_pages_when_filters_change() {
        // Given
        val product1 = product
        val product2 = product.copy(idProduit = "anotherOne")
        val filteredProduct1 = product.copy(idProduit = "filteredOne")

        given(repository.getProductByQuery(any(), argThat { it.pageIndex == 1 && it.filters.isEmpty() }, any())).willReturn(Single.just(ProductList(21, 1, 2, listOf(product1), emptyList(), containsAlcohol = false)))
        given(repository.getProductByQuery(any(), argThat { it.pageIndex == 2 && it.filters.isEmpty() }, any())).willReturn(Single.just(ProductList(21, 2, 2, listOf(product2), emptyList(), containsAlcohol = false)))
        given(repository.getProductByQuery(any(), argThat { it.pageIndex == 1 && it.filters.isNotEmpty() }, any())).willReturn(Single.just(ProductList(1, 1, 1, listOf(filteredProduct1), emptyList(), containsAlcohol = false)))

        val observer = viewModel.productList.test()
        viewModel.setCategory(category)

        // When
        viewModel.nextPage()
        viewModel.setFilters(FilterData().ui.allInSearch.apply { first().filters.first().isSelected = true })

        // Then
        observer.assertValueCount(6)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.asSuccess().data.products.map { it.product } == listOf(product1) }
                .assertValueAt(2) { it.loading }
                .assertValueAt(3) { it.asSuccess().data.products.map { it.product } == listOf(product1, product2) }
                .assertValueAt(4) { it.loading }
                .assertValueAt(5) { it.asSuccess().data.products.map { it.product } == listOf(filteredProduct1) }
    }

    @Ignore
    @Test
    fun should_retrieve_existing_list_when_resubscribe_after_filter() {
        // Given
        val product1 = product
        val product2 = product.copy(idProduit = "anotherOne")
        val filteredProduct1 = product.copy(idProduit = "filteredOne")

        given(repository.getProductByQuery(any(), argThat { it.pageIndex == 1 && it.filters.isEmpty() }, any())).willReturn(Single.just(ProductList(21, 1, 2, listOf(product1), emptyList(), containsAlcohol = false)))
        given(repository.getProductByQuery(any(), argThat { it.pageIndex == 2 && it.filters.isEmpty() }, any())).willReturn(Single.just(ProductList(21, 2, 2, listOf(product2), emptyList(), containsAlcohol = false)))
        given(repository.getProductByQuery(any(), argThat { it.pageIndex == 1 && it.filters.isNotEmpty() }, any())).willReturn(Single.just(ProductList(1, 1, 1, listOf(filteredProduct1), emptyList(), containsAlcohol = false)))

        val observer1 = viewModel.productList.test()
        viewModel.setCategory(category)
        viewModel.nextPage()
        viewModel.setFilters(FilterData().ui.allInSearch.apply { first().filters.first().isSelected = true })

        // When
        val observer2 = viewModel.productList.test()

        // Then
        observer1.assertValueCount(6)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.asSuccess().data.products.map { it.product } == listOf(product1) }
                .assertValueAt(2) { it.loading }
                .assertValueAt(3) { it.asSuccess().data.products.map { it.product } == listOf(product1, product2) }
                .assertValueAt(4) { it.loading }
                .assertValueAt(5) { it.asSuccess().data.products.map { it.product } == listOf(filteredProduct1) }

        observer2.assertValueCount(1)
                .assertValueAt(0) { it.asSuccess().data.products.map { it.product } == listOf(filteredProduct1) }
    }

    @Test
    fun should_retrieve_existing_list_when_resubscribe_after_paging() {
        // Given
        val product1 = product
        val product2 = product.copy(idProduit = "anotherOne")

        given(repository.getProductByQuery(any(), argThat { it.pageIndex == 1 && it.filters.isEmpty() }, any())).willReturn(Single.just(ProductList(21, 1, 2, listOf(product1), emptyList(), containsAlcohol = false)))
        given(repository.getProductByQuery(any(), argThat { it.pageIndex == 2 && it.filters.isEmpty() }, any())).willReturn(Single.just(ProductList(21, 2, 2, listOf(product2), emptyList(), containsAlcohol = false)))
        val observer1 = viewModel.productList.test()

        // When
        viewModel.setCategory(category)
        viewModel.nextPage()

        val observer2 = viewModel.productList.test()

        // Then
        observer1.assertValueCount(4)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.asSuccess().data.products.map { it.product } == listOf(product1) }
                .assertValueAt(2) { it.loading }
                .assertValueAt(3) { it.asSuccess().data.products.map { it.product } == listOf(product1, product2) }

        observer2.assertValueCount(1)
                .assertValueAt(0) { it.asSuccess().data.products.map { it.product } == listOf(product1, product2) }

        verify(repository, times(2)).getProductByQuery(any(), any(), any())
    }

    @Test
    fun should_not_increment_page_when_error_occurred() {
        // Given
        val product1 = product
        val product2 = product.copy(idProduit = "anotherOne")

        given(repository.getProductByQuery(any(), argThat { it.pageIndex == 1 && it.filters.isEmpty() }, any()))
                .willReturn(Single.just(ProductList(21, 1, 2, listOf(product1), emptyList(), containsAlcohol = false)))
        given(repository.getProductByQuery(any(), argThat { it.pageIndex == 2 && it.filters.isEmpty() }, any()))
                .willReturn(Single.error<ProductList>(NetworkUnavailableException("For testing")))
                .willReturn(Single.just(ProductList(21, 2, 2, listOf(product2), emptyList(), containsAlcohol = false)))
        given(repository.getProductByQuery(any(), argThat { it.pageIndex > 2 }, any()))
                .willThrow(IllegalStateException("Should never ask for page > 2 in this test"))
        val observer = viewModel.productList.test(false)

        // When
        viewModel.setCategory(category)
        viewModel.nextPage() // First call to page 2 fails
        viewModel.nextPage() // Second call to page 2 succeeds

        // Then
        observer.assertValueCount(6)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.asSuccess().data.products.map { it.product } == listOf(product1) }
                .assertValueAt(2) { it.loading }
                .assertValueAt(3) { it.error }
                .assertValueAt(4) { it.loading }
                .assertValueAt(5) { it.asSuccess().data.products.map { it.product } == listOf(product1, product2) }

        verify(repository, times(3)).getProductByQuery(any(), any(), any())
    }

    @Ignore
    @Test
    fun should_remove_filter_and_fire_new_query() {
        // Given
        val filterData = FilterData()
        val uiFiltersAvailable = filterData.ui.allInFamilies
        val uiFiltersWithTwoFiltersSelected = uiFiltersAvailable.clone().apply {
            forEach { it.filters.forEach { if (it.name in listOf(filterData.ui.filter11.name, filterData.ui.filter41.name)) it.isSelected = true } }
        }
        val uiFiltersWithOneFiltersSelected = uiFiltersAvailable.clone().apply {
            forEach { it.filters.forEach { if (it.name == filterData.ui.filter11.name) it.isSelected = true } }
        }
        given(repository.getProductByQuery(any(), any(), any())).will {
            Single.create<ProductList> { emitter ->
                emitter.onSuccess(ProductList(totalCount = 0,
                                              lastPageIndex = 1,
                                              totalPageCount = 1,
                                              products = listOf(),
                                              filters = filterData.domain.all,
                                              containsAlcohol = false))
            }
        }
        val observer = viewModel.productList.test()
        viewModel.setCategory(category)
        viewModel.setFilters(uiFiltersWithTwoFiltersSelected)
        // When
        viewModel.removeFilter(filterData.ui.filter41.filter)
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

}

private val category = 12

private val store = Store(id = "50302",
                          tradeNameLabel = "Intermarche",
                          modelLabel = "Contact",
                          address = Store.Address(address = "Avenue de lorraine",
                                                  additionalAddress = "Le reperoux",
                                                  postCode = "87290",
                                                  latLon = LatLon(46.13396, 1.27541),
                                                  townLabel = "Chateauponsac"),
                          services = listOf(Store.Service("bou", "Boucherie"),
                                            Store.Service("ess24", "Station service 24/24"),
                                            Store.Service("D", "Drive"),
                                            Store.Service("D24", "Drive 24")),
                          contact = Store.Contact(tel = "0555765758",
                                                  mail = "PDV50302@MOUSQUETAIRES.COM",
                                                  fax = "0555765900",
                                                  web = null),
                          distance = 22834,
                          eCommerceServices = listOf(Store.ECommerceService(Store.AccessMode.DRIVE), Store.ECommerceService(Store.AccessMode.DRIVE24)),
                          openingDays = listOf(OpeningDay(MONDAY, mutableListOf(timeSlot("09:00", "20:00"))),
                                               OpeningDay(TUESDAY, mutableListOf(timeSlot("09:00", "20:00"))),
                                               OpeningDay(WEDNESDAY, mutableListOf(timeSlot("09:00", "20:00")))),
                          exceptionalDates = null
)

private val product = com.intermarche.moninter.ui.product.Data().domain.product

private val monoProductList: ProductList = ProductList(1, 1, 1, listOf(product), emptyList(), containsAlcohol = false)

private fun timeSlot(start: String, end: String) = Store.TimeSlot(LocalTime.parse(start), LocalTime.parse(end))
