package com.intermarche.moninter.ui.store.shop

import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.store.shop.GetProductsByCategoryUseCase
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class ProductListViewModelTest {

    private val locale: Locale = Locale.FRANCE
    private val shoppingCart: ShoppingCart = MemoryShoppingCart(listOf())
    private val productsByCategoryUseCase: GetProductsByCategoryUseCase = mock()
    private lateinit var viewModel: ProductListViewModel
    private lateinit var resources: AndroidResources

    @Before
    fun before() {
        ItmSchedulers.init(computation = Schedulers.trampoline(),
                           io = Schedulers.trampoline(),
                           mainThread = Schedulers.trampoline())
        resources = AndroidResources(RuntimeEnvironment.application)
        viewModel = ProductListViewModel(productsByCategoryUseCase, shoppingCart, locale, resources)
    }

    @Test
    fun should_trigger_product_list() {
        // Given
        given(productsByCategoryUseCase.execute(any(), any())).willReturn(Single.fromObservable(Observable.just(monoProductList)))
        // When
        val observer = viewModel.observeProductList(shop, "12").test()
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
        given(productsByCategoryUseCase.execute(any(), any())).willReturn(Single.error(Exception()))
        // When
        val observer = viewModel.observeProductList(shop, "12").test()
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
        given(productsByCategoryUseCase.execute(any(), any()))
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
        // When
        val observer = viewModel.observeProductList(shop, "12").test()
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
        given(productsByCategoryUseCase.execute(any(), any())).willReturn(Single.fromObservable(Observable.just(monoProductList)))
        // When
        val observer = viewModel.observeProductList(shop, "12").test()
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
        given(productsByCategoryUseCase.execute(any(), any())).willReturn(Single.fromObservable(Observable.just(monoProductList)))
        // When
        val observer = viewModel.observeProductList(shop, "12").test()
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
        viewModel.addOrUpdateShoppingCart(product, 2)
        // When
        val cartItem = shoppingCart["3571492480009"]
        // Then
        Truth.assertThat(cartItem).isNotNull()
        Truth.assertThat(cartItem!!.product).isEqualTo(product)
    }
}

private val shop = Shop("id", "title", "imageUrl", emptyList(), emptyList())
private val category = ProductCategory(id = 12,
                                       name = "name",
                                       imageUrl = "url",
                                       productCount = 23,
                                       hasSubCategories = true)

private val product = com.intermarche.moninter.ui.product.Data().domain.product

private val monoProductList: ProductList = ProductList(1, 1, 1, listOf(product), emptyList())

