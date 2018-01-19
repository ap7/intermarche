package com.intermarche.moninter.ui.product.families

import android.content.Context
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.product.Product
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
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class ProductFamiliesViewModelTest {

    private lateinit var locale: Locale
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var repository: ProductCategoryRepository
    private lateinit var viewModel: ProductFamiliesViewModel
    private lateinit var context: Context

    @Before
    fun before() {
        repository = mock()
        locale = Locale.FRANCE
        shoppingCart = MemoryShoppingCart(listOf())
        viewModel = ProductFamiliesViewModel(repository, shoppingCart, locale)
        context = RuntimeEnvironment.application
    }

    @Test
    fun should_observe_shopping_cart() {
        // Given
        val observer = viewModel.observeShoppingCart().test()
        // When
        shoppingCart.add(product)
        // Then
        observer.assertNotComplete()
                .assertValueCount(2)
                .assertNoErrors()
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
        val filters = data.all.toUiModel(context, Mode.SEARCH).map { it.clone() }
        val selected = listOf(data.filter12, data.filter41)
        val expected = data.all.toUiModel(context, Mode.SEARCH).map { it.clone() }.apply {
            forEach { it.filters.forEach { if (it.name in listOf(data.filter12.name, data.filter41.name)) it.isSelected = true } }
        }
        // Then
        Truth.assertThat(filters.mapWithSelections(selected).toString()).isEqualTo(expected.toString()) // Test equals on .toString(), because data objects have nested Spannables.
    }
}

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
                              measureUnitCalculated = Product.MeasureUnitCalculated(label = "€/Kilo",
                                                                                    ratio = 1000,
                                                                                    price = 57.15),
                              type = Product.ProductType.PU,
                              imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                              stockFlag = false)

private val category2 = ProductCategory(2, "name", "url", 2, false)
private val category1 = ProductCategory(1, "name", "url", 0, false)
