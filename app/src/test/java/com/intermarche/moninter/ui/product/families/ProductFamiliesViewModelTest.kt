package com.intermarche.moninter.ui.product.families

import com.google.common.truth.Truth
import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.ui.shared.views.product.filter.Data
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.toUiModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.then
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Test
import java.util.Locale
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

class ProductFamiliesViewModelTest {

    private lateinit var locale: Locale
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var repository: ProductCategoryRepository
    private lateinit var viewModel: ProductFamiliesViewModel
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private lateinit var localPreferences: LocalPreferences

    @Before
    fun before() {
        productData = productData()
        storeData = storeData()
        repository = mock()
        locale = Locale.FRANCE
        shoppingCart = MemoryShoppingCart(listOf())
        localPreferences = mock()
        viewModel = ProductFamiliesViewModel(repository, shoppingCart, localPreferences, locale)
    }

    @Test
    fun should_observe_shopping_cart() {
        // Given
        val product = productData.domain.product
        val store = storeData.domain.store
        shoppingCart.add(product)
        given(localPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = listOf(mock())))
        val observer = viewModel.observeShoppingCart().test()
        // When
        shoppingCart.add(product)
        // Then
        observer.assertValueCount(2)
                .assertNoErrors()
                .assertNotComplete()
    }

    @Test
    fun should_observe_families() {
        // Given
        val observable = PublishSubject.create<List<ProductCategory>>()
        given(repository.observeCategories(any())).willReturn(observable)
        val observer = viewModel.observeFamilies(category1).test()
        // When
        observable.onNext(listOf(category2))
        // Then
        observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
        then(repository).should(never()).refresh(any())
    }

    @Test
    fun should_get_shopping_cart_item() {
        // Given
        val product = productData.domain.product
        shoppingCart.update(product, 2)
        // When
        val cartItem = viewModel.getShoppingCartItem("3571492480009")
        // Then
        Truth.assertThat(cartItem).isNotNull()
        Truth.assertThat(cartItem!!.product).isEqualTo(product)
    }

    @Test
    fun should_add_or_update_shopping_cart_item() {
        // Given
        val product = productData.domain.product
        viewModel.addOrUpdateShoppingCart(product, 2)
        // When
        val cartItem = shoppingCart["3571492480009"]
        // Then
        Truth.assertThat(cartItem).isNotNull()
        Truth.assertThat(cartItem!!.product).isEqualTo(product)
    }

    @Test
    fun should_apply_selections_to_filters() {
        // Given
        val data = Data()
        val filters = data.all.toUiModel(Mode.SEARCH).map { it.clone() }
        val selected = listOf(data.filter12, data.filter41)
        val expected = data.all.toUiModel(Mode.SEARCH).map { it.clone() }.apply {
            forEach { it.filters.forEach { if (it.name in listOf(data.filter12.name, data.filter41.name)) it.isSelected = true } }
        }
        // Then
        Truth.assertThat(filters.mapWithSelections(selected)).isEqualTo(expected)
    }

    @Test
    fun should_observe_true_when_store_is_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(localPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = listOf(mock())))
        // Then
        viewModel.observeSearchAvailability()
                .test()
                .assertValueCount(1)
                .assertValue(true)
    }

    @Test
    fun should_observe_false_when_store_is_not_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(localPreferences.getDriveStore()).willReturn(store.copy(eCommerceServices = emptyList()))
        // Then
        viewModel.observeSearchAvailability()
                .test()
                .assertValueCount(1)
                .assertValue(false)
    }
}


private val category2 = ProductCategory(2, "name", "url", 2, false)
private val category1 = ProductCategory(1, "name", "url", 0, false)
