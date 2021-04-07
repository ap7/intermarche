package com.intermarche.moninter.ui.store.shop

import android.content.SharedPreferences
import android.os.Build
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.shop.Shop.ShopImg
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import com.intermarche.moninter.ui.shared.views.product.filter.Data
import com.intermarche.moninter.ui.shared.views.product.filter.Mode.CATEGORY
import com.intermarche.moninter.ui.shared.views.product.filter.clone
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.Mockito.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ShopProductListViewModelTest {

    private val locale: Locale = Locale.FRANCE
    private val shoppingCart: ShoppingCart = mock()
    private val shopRepository: ShopRepository = mock()
    private lateinit var viewModel: BaseViewModelProductList
    private lateinit var resources: AndroidResources
    private lateinit var adsFactory: AdsFactory
    private lateinit var storesManager: UserStoresManager

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        resources = AndroidResources(RuntimeEnvironment.application)
        givenCart(emptyList())
        adsFactory = mock()
        storesManager= mock()
        val mockPref = mock<SharedPreferences>()
        FeatureFlippingLocal.init(mockPref)
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        viewModel = BaseViewModelProductList(shopRepository, shoppingCart, locale, resources, mock(), mock(), adsFactory = adsFactory,storesManager = storesManager,tagContext = mock(),modeFilter = CATEGORY)
    }

    @Test
    fun should_trigger_product_list() {
        // Given
        given(shopRepository.getProductByQuery(any(), any(), any())).willReturn(Single.fromObservable(Observable.just(monoProductList)))
        val observer = viewModel.productList.test()

        // When
        viewModel.setCategory(shop.shopId, "12")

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
        given(shopRepository.getProductByQuery(any(), any(), any())).willReturn(Single.error(Exception()))
        val observer = viewModel.productList.test()
        // When
        viewModel.setCategory(shop.shopId, "12")
        // Then
        observer.assertNotComplete()
                .assertNoErrors()
                .assertValueCount(2)
                .assertValueAt(0) { it.loading }
                .assertValueAt(1) { it.error }
    }

    @Test
    fun should_retry() {
        // Given
        var triggerError = true
        given(shopRepository.getProductByQuery(any(), any(), any()))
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
        viewModel.setCategory(shop.shopId, "12")
        // When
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
        given(shopRepository.getProductByQuery(any(), any(), any())).willReturn(Single.fromObservable(Observable.just(monoProductList)))
        val observer = viewModel.productList.test()
        viewModel.setCategory(shop.shopId, "12")
        // When
        viewModel.setSort(Sort.PRICE_ASCENDING)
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
    fun should_filter() {
        // Given
        given(shopRepository.getProductByQuery(any(), any(), any())).willReturn(Single.fromObservable(Observable.just(monoProductList)))
        val observer = viewModel.productList.test()
        viewModel.setCategory(shop.shopId, "12")

        // When
        viewModel.setFilters(listOf(mock()))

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
    fun should_add_or_update_shopping_cart_item() {
        // Given
        given(shopRepository.getProductByQuery(any(), any(), any())).willReturn(Single.fromObservable(Observable.just(monoProductList)))
        val observer = viewModel.productList.test()
        viewModel.setCategory(shop.shopId, "12")

        // When
        viewModel.updateItemQuantity(product, 2)

        // Then
        verify(shoppingCart).addProductIntoCart(eq(product), eq(2), eq(true), ArgumentMatchers.isNull(), ArgumentMatchers.isNull())
    }


    @Test
    fun should_add_pages_when_invoking_next_page() {
        // Given
        val product1 = product
        val product2 = product.copy(idProduit = "anotherOne")
        val product3 = product.copy(idProduit = "yetAnotherOne")
        given(shopRepository.getProductByQuery(any<String>(), argThat { it.pageIndex == 1 }, any())).willReturn(Single.just(ProductList(21, 1, 3, listOf(product1), emptyList(), containsAlcohol = false)))
        given(shopRepository.getProductByQuery(any(), argThat { it.pageIndex == 2 }, any())).willReturn(Single.just(ProductList(21, 2, 3, listOf(product2), emptyList(), containsAlcohol = false)))
        given(shopRepository.getProductByQuery(any(),argThat { it.pageIndex == 3 }, any())).willReturn(Single.just(ProductList(21, 3, 3, listOf(product3), emptyList(), containsAlcohol = false)))
        val observer = viewModel.productList.test()
        viewModel.setCategory(shop.shopId, "12")
        // When
        viewModel.nextPage() // Will load page 2
        viewModel.nextPage() // Will load page 3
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
    fun should_remove_filter_and_fire_new_query() {
        // Given
        val filterData = Data()
        val uiFiltersAvailable = filterData.ui.allInFamilies
        val uiFiltersWithTwoFiltersSelected = uiFiltersAvailable.clone().apply {
            forEach { it.filters.forEach { if (it.name in listOf(filterData.ui.filter11.name, filterData.ui.filter41.name)) it.isSelected = true } }
        }
        val uiFiltersWithOneFiltersSelected = uiFiltersAvailable.clone().apply {
            forEach { it.filters.forEach { if (it.name == filterData.ui.filter11.name) it.isSelected = true } }
        }
        given(shopRepository.getProductByQuery(any(), any(), any())).will {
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
        viewModel.setCategory(shop.shopId, "12")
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

    /* *********************************************
     * Helper
     * *********************************************/
    private fun givenCart(items: List<ShoppingCart.Item>) {
        given(shoppingCart.getItems()).willReturn(items)
        given(shoppingCart.observeItems(ALL)).willReturn(Observable.create { it.onNext(items) })
    }

}

private val shop = Shop("id", "title", "imageUrl", emptyList(), emptyList(), ShopImg("imageUrl", "imageUrl"))
private val category = ProductCategory(id = 12,
                                       name = "name",
                                       imageUrl = "url",
                                       productCount = 23,
                                       hasSubCategories = true)

private val product = com.intermarche.moninter.ui.product.Data().domain.product

private val monoProductList: ProductList = ProductList(1, 1, 1, listOf(product), emptyList(), containsAlcohol = false)

val store = Store(
        id = "storeId",
        tradeNameLabel = "tradeNameLabel",
        modelLabel = "modelLabel",
        contact = null,
        address = Address(address = "address",
                          latLon = LatLon(0.0, 0.0),
                          townLabel = "townLabel",
                          postCode = "12345"),
        services = emptyList(),
        eCommerceServices = emptyList(),
        openingDays = emptyList(),
        distance = null,
        exceptionalDates = emptyList()
)