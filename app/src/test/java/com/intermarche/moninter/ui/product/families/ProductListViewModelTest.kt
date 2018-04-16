package com.intermarche.moninter.ui.product.families

import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.shared.views.product.filter.Data
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilter
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.filter.toUiModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.times
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.DayOfWeek.MONDAY
import org.threeten.bp.DayOfWeek.TUESDAY
import org.threeten.bp.DayOfWeek.WEDNESDAY
import org.threeten.bp.LocalTime
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class ProductListViewModelTest {

    private val locale: Locale = Locale.FRANCE
    private val shoppingCart: ShoppingCart = MemoryShoppingCart(listOf())
    private val repository: ProductSearchRepository = mock()
    private val localPreferences: LocalPreferences = mock()
    private lateinit var viewModel: ProductListViewModel
    private lateinit var resources: AndroidResources
    private val exceptionReporter: ExceptionReporter = mock()

    @Before
    fun before() {
        ItmSchedulers.init(computation = Schedulers.trampoline(),
                           io = Schedulers.trampoline(),
                           mainThread = Schedulers.trampoline())
        given(localPreferences.getDriveStore()).willReturn(store)
        resources = AndroidResources(RuntimeEnvironment.application)
        viewModel = ProductListViewModel(repository, shoppingCart, localPreferences, locale, resources, exceptionReporter)
    }

    @Test
    fun should_trigger_product_list() {
        // Given
        given(repository.searchProduct(any(), any())).willReturn(Single.fromObservable(Observable.just(monoProductList)))
        val errorObserver = viewModel.observeErrors().test()
        // When
        val observer = viewModel.observeProductList(category).test()
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(1)
        errorObserver.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(0)
    }

    @Test
    fun should_trigger_empty_product_list() {
        // Given
        given(repository.searchProduct(any(), any())).willReturn(Single.fromObservable(Observable.just(ProductList(
                totalCount = 0,
                lastPageIndex = 1,
                totalPageCount = 0,
                products = emptyList(),
                filters = emptyList()
        ))))
        val errorObserver = viewModel.observeErrors().test()
        // When
        val observer = viewModel.observeProductList(category).test()
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(1)
        errorObserver.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(0)
    }

    @Test
    fun should_trigger_error() {
        // Given
        given(repository.searchProduct(any(), any())).willReturn(Single.error(Exception()))
        val errorObserver = viewModel.observeErrors().test()
        // When
        val observer = viewModel.observeProductList(category).test()
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(0)
        errorObserver.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(1)
    }

    @Test
    fun should_not_observe_error_on_searchProductObservable_but_on_error_relay_when_inconsistent_result() {
        // Given
        given(repository.searchProduct(any(), any())).willReturn(Single.just(ProductList(totalCount = 1, filters = emptyList(), totalPageCount = 1, lastPageIndex = 2, products = listOf(product))))
        val errorObserver = viewModel.observeErrors().test()

        // When
        val observer = viewModel.observeProductList(category).test()

        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it.products.size == 1 && it.products[0].product == product }
        errorObserver.assertNotComplete()
                .assertValueCount(0)
        verify(exceptionReporter, times(1)).reportError(any())
    }

    @Test
    fun should_retry() {
        // Given
        var triggerError = true
        given(repository.searchProduct(any(), any()))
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
        val errorObserver = viewModel.observeErrors().test()
        // When
        val observer = viewModel.observeProductList(category).test()
        viewModel.retrySearch()
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(1)
        errorObserver.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(1)
    }

    @Test
    fun should_sort() {
        // Given
        given(repository.searchProduct(any(), any())).willReturn(Single.fromObservable(Observable.just(monoProductList)))
        // When
        val observer = viewModel.observeProductList(category).test()
        viewModel.setSort(Sort.PRICE_ASCENDING)
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(2)
    }

    @Test
    fun should_filter() {
        // Given
        given(repository.searchProduct(any(), any())).willReturn(Single.fromObservable(Observable.just(monoProductList)))
        // When
        val observer = viewModel.observeProductList(category).test()
        viewModel.setFilters(listOf(mock()))
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(2)
    }

    @Test
    fun should_convert_to_selected_filters() {
        // Given
        val data = Data()
        val filters = Data().all.toUiModel(Mode.SEARCH).apply {
            forEach { it.filters.forEach { if (it.name in listOf(data.filter12.name, data.filter41.name)) it.isSelected = true } }
        }
        // When
        val selectedFilters = filters.toSelectedFilters()
        // Then
        Truth.assertThat(selectedFilters).hasSize(2)
        Truth.assertThat(selectedFilters).contains(data.filter12)
        Truth.assertThat(selectedFilters).contains(data.filter41)
    }

    @Test
    fun should_add_or_update_shopping_cart_item() {
        // Given
        viewModel.addOrUpdateShoppingCart(product, 2)
        // When
        val cartItem = shoppingCart["3571492480009"]
        // Then
        Truth.assertThat(cartItem).isNotNull()
        Truth.assertThat(cartItem!!.product).isEqualTo(product)
    }

    @Test
    fun should_add_pages_when_invoking_next_page() {
        // Given
        val product1 = product
        val product2 = product.copy(ean13 = "anotherOne")
        val product3 = product.copy(ean13 = "yetAnotherOne")
        given(repository.searchProduct(any(), argThat { it.pageIndex == 1 })).willReturn(Single.just(ProductList(21, 1, 3, listOf(product1), emptyList())))
        given(repository.searchProduct(any(), argThat { it.pageIndex == 2 })).willReturn(Single.just(ProductList(21, 2, 3, listOf(product2), emptyList())))
        given(repository.searchProduct(any(), argThat { it.pageIndex == 3 })).willReturn(Single.just(ProductList(21, 3, 3, listOf(product3), emptyList())))

        val testObserver = viewModel.observeProductList(category).test()

        // When
        viewModel.nextPage() // Will load page 2
        viewModel.nextPage() // Will load page 3

        // Then
        testObserver.assertValueCount(3)
                .assertValueAt(0) { (productList, _) -> productList.size == 1 && productList[0].product == product1 }
                .assertValueAt(1) { (productList, _) -> productList.size == 2 && productList[0].product == product1 && productList[1].product == product2 }
                .assertValueAt(2) { (productList, _) -> productList.size == 3 && productList[0].product == product1 && productList[1].product == product2 && productList[2].product == product3 }
    }

    @Test
    fun should_reinitialize_pages_when_filters_change() {
        // Given
        val product1 = product
        val product2 = product.copy(ean13 = "anotherOne")
        val filteredProduct1 = product.copy(ean13 = "filteredOne")

        given(repository.searchProduct(any(), argThat { it.pageIndex == 1 && it.filters.isEmpty() })).willReturn(Single.just(ProductList(21, 1, 2, listOf(product1), emptyList())))
        given(repository.searchProduct(any(), argThat { it.pageIndex == 2 && it.filters.isEmpty() })).willReturn(Single.just(ProductList(21, 2, 2, listOf(product2), emptyList())))
        given(repository.searchProduct(any(), argThat { it.pageIndex == 1 && it.filters.isNotEmpty() })).willReturn(Single.just(ProductList(1, 1, 1, listOf(filteredProduct1), emptyList())))

        val testObserver = viewModel.observeProductList(category).test()

        // When
        viewModel.nextPage()
        viewModel.setFilters(listOf(UiFilterGroup(1, listOf(UiFilter(mock(), "name", "label", "q1", true)))))

        // Then
        testObserver.assertValueCount(3)
                .assertValueAt(0) { (productList, _) -> productList.size == 1 && productList[0].product == product1 }
                .assertValueAt(1) { (productList, _) -> productList.size == 2 && productList[0].product == product1 && productList[1].product == product2 }
                .assertValueAt(2) { (productList, _) -> productList.size == 1 && productList[0].product == filteredProduct1 }

    }

    @Test
    fun should_retrieve_existing_list_when_resubscribe_after_filter() {
        // Given
        val product1 = product
        val product2 = product.copy(ean13 = "anotherOne")
        val filteredProduct1 = product.copy(ean13 = "filteredOne")

        given(repository.searchProduct(any(), argThat { it.pageIndex == 1 && it.filters.isEmpty() })).willReturn(Single.just(ProductList(21, 1, 2, listOf(product1), emptyList())))
        given(repository.searchProduct(any(), argThat { it.pageIndex == 2 && it.filters.isEmpty() })).willReturn(Single.just(ProductList(21, 2, 2, listOf(product2), emptyList())))
        given(repository.searchProduct(any(), argThat { it.pageIndex == 1 && it.filters.isNotEmpty() })).willReturn(Single.just(ProductList(1, 1, 1, listOf(filteredProduct1), emptyList())))

        val testObserver1 = viewModel.observeProductList(category).test()
        viewModel.nextPage()
        viewModel.setFilters(listOf(UiFilterGroup(1, listOf(UiFilter(mock(), "name", "label", "q1", true)))))

        // When
        val testObserver2 = viewModel.observeProductList(category).test()

        // Then
        testObserver1.assertValueCount(3)
                .assertValueAt(0) { (productList, _) -> productList.size == 1 && productList[0].product == product1 }
                .assertValueAt(1) { (productList, _) -> productList.size == 2 && productList[0].product == product1 && productList[1].product == product2 }
                .assertValueAt(2) { (productList, _) -> productList.size == 1 && productList[0].product == filteredProduct1 }

        testObserver2.assertValueCount(1)
                .assertValueAt(0) { (productList, _) -> productList.size == 1 && productList[0].product == filteredProduct1 }
    }

    @Test
    fun should_retrieve_existing_list_when_resubscribe_after_paging() {
        // Given
        val product1 = product
        val product2 = product.copy(ean13 = "anotherOne")

        given(repository.searchProduct(any(), argThat { it.pageIndex == 1 && it.filters.isEmpty() })).willReturn(Single.just(ProductList(21, 1, 2, listOf(product1), emptyList())))
        given(repository.searchProduct(any(), argThat { it.pageIndex == 2 && it.filters.isEmpty() })).willReturn(Single.just(ProductList(21, 2, 2, listOf(product2), emptyList())))

        // When
        val testObserver1 = viewModel.observeProductList(category).test()
        viewModel.nextPage()

        val testObserver2 = viewModel.observeProductList(category).test()

        // Then
        testObserver1.assertValueCount(2)
                .assertValueAt(0) { (productList, _) -> productList.size == 1 && productList[0].product == product1 }
                .assertValueAt(1) { (productList, _) -> productList.size == 2 && productList[0].product == product1 && productList[1].product == product2 }

        testObserver2.assertValueCount(1)
                .assertValueAt(0) { (productList, _) -> productList.size == 2 && productList[0].product == product1 && productList[1].product == product2 }

        verify(repository, times(2)).searchProduct(any(), any())
    }

    @Test
    fun should_not_increment_page_when_error_occurred() {
        // Given
        val product1 = product
        val product2 = product.copy(ean13 = "anotherOne")

        given(repository.searchProduct(any(), argThat { it.pageIndex == 1 && it.filters.isEmpty() }))
                .willReturn(Single.just(ProductList(21, 1, 2, listOf(product1), emptyList())))
        given(repository.searchProduct(any(), argThat { it.pageIndex == 2 && it.filters.isEmpty() }))
                .willReturn(Single.error<ProductList>(NetworkUnavailableException("For testing")))
                .willReturn(Single.just(ProductList(21, 2, 2, listOf(product2), emptyList())))
        given(repository.searchProduct(any(), argThat { it.pageIndex > 2 }))
                .willThrow(IllegalStateException("Should never ask for page > 2 in this test"))

        val errors = viewModel.observeErrors().test()

        // When
        val testObserver1 = viewModel.observeProductList(category).test(false)
        viewModel.nextPage() // First call to page 2 fails
        viewModel.nextPage() // Second call to page 2 succeeds

        // Then
        errors.assertValueCount(1)
                .assertValueAt(0) { it is NetworkUnavailableException }

        testObserver1.assertValueCount(2)
                .assertValueAt(0) { (productList, _) -> productList.size == 1 && productList[0].product == product1 }
                .assertValueAt(1) { (productList, _) -> productList.size == 2 && productList[0].product == product1 && productList[1].product == product2 }

        verify(repository, times(3)).searchProduct(any(), any())
    }

    @Test
    fun should_observe_lifecycle_when_loading_yields_success() {
        // Given
        val productList = ProductList(1, 1, 1, listOf(product), emptyList())
        given(repository.searchProduct(any(), any())).willReturn(Single.just(productList))

        // When
        val test = viewModel.observeProductSearchLifecycle().test()
        viewModel.observeProductList(category).test()

        // Then
        test.assertValueCount(2)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.success && it.asSuccess().data.products[0].product == product }
    }

    @Test
    fun should_observe_lifecycle_when_loading_yields_error() {
        // Given
        given(repository.searchProduct(any(), any())).willReturn(Single.error(RuntimeException("Test error")))

        // When
        val test = viewModel.observeProductSearchLifecycle().test()
        viewModel.observeProductList(category).test()

        // Then
        test.assertValueCount(2)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.error && it.asError().throwable.message == "Test error" }
    }

}

private val category = ProductCategory(id = 12,
                                       name = "name",
                                       imageUrl = "url",
                                       productCount = 23,
                                       hasSubCategories = true)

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
                                                  mobile = null),
                          distance = 22834,
                          eCommerceServices = listOf(Store.ECommerceService(Store.AccessMode.DRIVE), Store.ECommerceService(Store.AccessMode.DRIVE24)),
                          openingDays = listOf(OpeningDay(MONDAY, mutableListOf(timeSlot("09:00", "20:00"))),
                                               OpeningDay(TUESDAY, mutableListOf(timeSlot("09:00", "20:00"))),
                                               OpeningDay(WEDNESDAY, mutableListOf(timeSlot("09:00", "20:00"))))
)

private val product = com.intermarche.moninter.ui.product.Data().domain.product

private val monoProductList: ProductList = ProductList(1, 1, 1, listOf(product), emptyList())

private fun timeSlot(start: String, end: String) = Store.TimeSlot(LocalTime.parse(start), LocalTime.parse(end))
