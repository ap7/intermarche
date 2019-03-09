package com.intermarche.moninter.ui.product.details

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.Pictogram
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModel.Listener
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.same
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ProductDetailsViewModelTest {

    @Mock
    private lateinit var shoppingCart: ShoppingCart
    @Mock
    private lateinit var productDetailsInteractor: GetProductDetailsInteractor
    @Mock
    private lateinit var storesManager: UserStoresManager

    private val product = Data.Domain().product
    private val productDetails = Data.Domain().productDetails

    private val mockCartObservable = BehaviorSubject.create<Collection<Item>>()

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        given(shoppingCart.observeItems()).willReturn(mockCartObservable)
        given(productDetailsInteractor.get(any())).willReturn(Single.error(RuntimeException("test error")))
    }

    fun viewModel() = ProductDetailsViewModel(storesManager, shoppingCart, productDetailsInteractor, product)


    /* ****************************************
     * Tests
     * ****************************************/

    @Test
    fun should_get_shopping_cart_when_observed() {
        // Given
        val viewModel = viewModel()
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))

        // When
        viewModel.onResume()

        // Then
        val shoppingCartContents = viewModel.shoppingCartInfo.get()
        assertThat(shoppingCartContents).isNotNull()
    }

    @Test
    fun should_invoke_cart_listener_when_click_and_shopping_cart_is_ecommerce() {
        // Given
        val viewModel = viewModel()
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = listOf(ECommerceService(DRIVE))))))
        given(shoppingCart.observeItems()).willReturn(Observable.just(shoppingCart()))
        val listener = mock<Listener>()
        viewModel.listener = listener

        // When
        viewModel.onResume()
        viewModel.onGotoShoppingCart()

        // Then
        verify(listener).onGotoShoppingCart()
    }

    @Test
    fun should_not_invoke_cart_listener_when_click_and_shopping_cart_is_not_ecommerce() {
        // Given
        val viewModel = viewModel()
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = emptyList()))))
        val listener = mock<Listener>()
        viewModel.listener = listener

        // When
        viewModel.onResume()
        viewModel.onGotoShoppingCart()

        // Then
        verify(listener, never()).onGotoShoppingCart()
    }

    @Test
    fun should_get_base_attributes_when_product_has_attributes() {
        // Given : Product instanced at test toplevel
        val viewModel = viewModel()

        // When : Object is initialized

        // Then
        assertThat(viewModel.brand).isEqualTo(product.brand)
        assertThat(viewModel.conditioning).isEqualTo(product.conditioning)
        assertThat(viewModel.imageUrl).isEqualTo(product.imageUrl)

    }

    @Test
    fun should_set_product_to_1_unit_when_add_to_cart() {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.addToCart()

        // Then
        verify(shoppingCart).addProductIntoCart(same(product), eq(1), eq(true))

    }

    @Test
    fun should_item_be_in_cart_when_it_was_added() {
        // Given
        val viewModel = viewModel()
        val newCart = shoppingCart(items = listOf(ShoppingCart.Item(product, 1, product.isSubstitutable, true)))

        // When
        mockCartObservable.onNext(newCart)

        // Then
        assertThat(viewModel.isInCart.get()).isTrue()
        assertThat(viewModel.currentQuantity.get()).isEqualTo("1")

    }

    @Test
    fun should_item_not_be_in_cart_when_it_is_absent() {
        // Given
        val viewModel = viewModel()
        val newCart = shoppingCart(items = listOf(ShoppingCart.Item(product.copy(ean13 = "somethingElse"), 1, product.isSubstitutable, true)))

        // When
        mockCartObservable.onNext(newCart)

        // Then
        assertThat(viewModel.isInCart.get()).isFalse()
        assertThat(viewModel.currentQuantity.get()).isNull()

    }

    @Test
    fun should_fetch_a_productInfo_when_interactor_was_successful() {
        // Given
        given(productDetailsInteractor.get(eq(product))).willReturn(Single.just(productDetails))
        val viewModel = viewModel()

        // When
        val productInfo = viewModel.productInfo.get()
        val nutritionFacts = viewModel.nutritionFacts.get()

        // Then
        assertThat(productInfo).isNotNull()
        assertThat(nutritionFacts).isNotNull()
    }

    @Test
    fun should_fail_silently_when_interactor_was_in_failure() {
        // Given
        given(productDetailsInteractor.get(eq(product))).willReturn(Single.error(RuntimeException("Test error")))
        val viewModel = viewModel()

        // When
        val nutritionFacts = viewModel.nutritionFacts.get()
        val productInfo = viewModel.productInfo.get()

        // Then
        assertThat(nutritionFacts).isNull()
        assertThat(productInfo).isNull()

    }

    @Test
    fun should_product_have_important_picto() {
        //given
        val collector = Product.Collector("label", "url", 2)

        val product = product.copy(collector = collector)
        val viewModel = ProductDetailsViewModel(storesManager, shoppingCart, productDetailsInteractor, product)
        //Then
        assertThat(viewModel.importantPictoViewModel).isNotNull()
    }

    @Test
    fun should_not_have_collector() {
        //given
        val product = product.copy(collector = null)
        val viewModel = ProductDetailsViewModel(storesManager, shoppingCart, productDetailsInteractor, product)
        //Then
        assertThat(viewModel.importantPictoViewModel).isNull()
    }

    @Test
    fun should_show_not_pictos_quality_when_not_has_quality_pictos() {
        //Given
        val productDetails = productDetails.copy(pictograms = emptyList())
        given(productDetailsInteractor.get(product)).willReturn(Single.just(productDetails))
        val viewModel = viewModel()
        //When

        //Then
        assertThat(viewModel.qualityPictogramItemViewModel.size == 0).isTrue()
    }

    @Test
    fun should_show_pictos_when_has_quality_pictos() {
        //Given
        val picto = Pictogram(id = 1, idCategory = 6, imageUrl = "test", idZone = 0, labelCategory = "test")
        val productDetails = productDetails.copy(pictograms = listOf(picto))
        given(productDetailsInteractor.get(product)).willReturn(Single.just(productDetails))
        val viewModel = viewModel()
        //When

        //Then
        assertThat(viewModel.qualityPictogramItemViewModel.size == 1).isTrue()

    }

    /* ****************************************
     * Helpers
     * ****************************************/
    private fun shoppingCart(items: List<Item> = emptyList()) = items
}
