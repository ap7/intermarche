package com.intermarche.moninter.ui.product.details

import android.content.SharedPreferences
import android.os.Build
import android.os.Looper
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.ui.product.ProductInfoUnavailableType.PRODUCT_NOT_SOLD_IN_PDV
import com.intermarche.moninter.ui.product.ProductInfoUnavailableType.PRODUCT_STOCK_ZERO
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PROSPECTUS
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ProductDetailsViewModelTest {
    @get: Rule
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var shoppingCart: ShoppingCart

    @Mock
    private lateinit var productDetailsInteractor: GetProductDetailsInteractor

    @Mock
    private lateinit var storesManager: UserStoresManager

    @Mock
    private lateinit var tagManager: TagManager

    private val product = Data.Domain().product
    private val productDetails = Data.Domain().productDetails

    private val mockCartObservable = BehaviorSubject.create<Collection<Item>>()

    @Mock
    private lateinit var mockPrefs: SharedPreferences

    @Mock
    private lateinit var userSession: UserSession

    @Mock
    private lateinit var quantityUpdateUseCase: QuantityUpdateUseCase

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.openMocks(this)
        FeatureFlippingLocal.init(mockPrefs)
        given(shoppingCart.observeItems(ITM)).willReturn(mockCartObservable)
        given(productDetailsInteractor.get(any())).willReturn(Single.error(RuntimeException("test error")))
    }

    fun viewModel(
        productDetails: ProductDetails? = null,
        openedFrom: OpenedFrom? = null,
        product: Product = this.product
    ) = ProductDetailsViewModel(
        storesManager,
        shoppingCart,
        productDetailsInteractor,
        product,
        userSession = userSession,
        productDetails = productDetails,
        tagManager = tagManager,
        resources = mock(),
        tagContext = mock(),
        scoreLevelsRepository = mock(),
        dynamicPositionsRepository = mock(),
        openedFrom = openedFrom,
        mobileLandingUseCase = mock(),
        customOffer = null,
        quantityUpdateUseCase = quantityUpdateUseCase,
        now = mock()
    )

    /* ****************************************
     * Tests
     * ****************************************/

    @Test
    fun should_get_shopping_cart_when_observed() {
        // Given
        val viewModel = viewModel()
        viewModel.initViewModel()
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))

        // When
        viewModel.onResume(mock())

        // Then
        val shoppingCartContents = viewModel.shoppingCartInfo.get()
        assertThat(shoppingCartContents).isNotNull()
    }

    @Test
    fun should_invoke_cart_listener_when_click_and_shopping_cart_is_ecommerce() {
        // Given
        val viewModel = viewModel()
        viewModel.initViewModel()

        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    store.copy(
                        eCommerceServices = listOf(ECommerceService(DRIVE))
                    )
                )
            )
        )
        given(shoppingCart.observeItems(ALL)).willReturn(Observable.just(shoppingCart()))

        // When
        viewModel.onResume(mock())
        viewModel.onGotoShoppingCart()

        // Then
        viewModel.onGotoShoppingCart.observeForever {
            assertThat(it).isNotNull()
        }
    }

    @Test
    fun should_not_invoke_cart_listener_when_click_and_shopping_cart_is_not_ecommerce() {
        // Given
        val viewModel = viewModel()
        viewModel.initViewModel()

        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    store.copy(
                        eCommerceServices = emptyList()
                    )
                )
            )
        )

        // When
        viewModel.onResume(mock())
        viewModel.onGotoShoppingCart()

        // Then
        viewModel.onGotoShoppingCart.observeForever {
            assertThat(it).isNotNull()
        }
    }

    @Test
    fun should_get_base_attributes_when_product_has_attributes() {
        // Given : Product instanced at test toplevel
        val viewModel = viewModel()
        viewModel.initViewModel()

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
        viewModel.initViewModel()

        // When
        viewModel.addToCart()

        // Then
        viewModel.onAddToCart.observeForever {
            Truth.assertThat(it.product).isEqualTo(product)
        }
    }

    @Test
    fun should_item_be_in_cart_when_it_was_added() {
        // Given
        val viewModel = viewModel()
        viewModel.initViewModel()

        val newCart = shoppingCart(
            items = listOf(
                ShoppingCart.Item(
                    product,
                    1,
                    product.isSubstitutable,
                    true,
                    comment = ""
                )
            )
        )

        // When
        mockCartObservable.onNext(newCart)

        // Then
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertThat(viewModel.isInCart.get()).isTrue()
        assertThat(viewModel.currentQuantity.get()).isEqualTo("1")
    }

    @Test
    fun should_item_not_be_in_cart_when_it_is_absent() {
        // Given
        val viewModel = viewModel()
        val newCart = shoppingCart(
            items = listOf(
                ShoppingCart.Item(
                    product.copy(idProduit = "somethingElse"),
                    1,
                    product.isSubstitutable,
                    true,
                    comment = ""
                )
            )
        )

        // When
        mockCartObservable.onNext(newCart)

        // Then
        assertThat(viewModel.isInCart.get()).isFalse()
        assertThat(viewModel.currentQuantity.get().toString().isBlank()).isTrue()
    }

    @Test
    fun should_fail_silently_when_interactor_was_in_failure() {
        // Given
        given(productDetailsInteractor.get(eq(product))).willReturn(Single.error(RuntimeException("Test error")))
        val viewModel = viewModel()
        viewModel.initViewModel()

        // When
        val nutritionFacts = viewModel.nutritionFacts.get()
        val productInfo = viewModel.productInfo.get()

        // Then
        assertThat(nutritionFacts).isNull()
        assertThat(productInfo).isNull()
    }

    @Test
    fun should_product_have_important_picto() {
        // given
        val collector = Product.Collector("label", "url", 2)

        val product = product.copy(collector = collector)
        val viewModel = ProductDetailsViewModel(
            storesManager,
            shoppingCart,
            productDetailsInteractor,
            product,
            mock(),
            productDetails = productDetails,
            tagManager = tagManager,
            resources = mock(),
            tagContext = mock(),
            scoreLevelsRepository = mock(),
            dynamicPositionsRepository = mock(),
            openedFrom = null,
            mobileLandingUseCase = mock(),
            customOffer = mock(),
            now = mock(),
            quantityUpdateUseCase = quantityUpdateUseCase
        )
        viewModel.initViewModel()

        // Then
        assertThat(viewModel.importantPictoViewModel).isNotNull()
    }

    @Test
    fun should_not_have_collector() {
        // given
        val product = product.copy(collector = null)
        val viewModel = ProductDetailsViewModel(
            storesManager,
            shoppingCart,
            productDetailsInteractor,
            product,
            mock(),
            productDetails = productDetails,
            tagManager = tagManager,
            resources = mock(),
            tagContext = mock(),
            scoreLevelsRepository = mock(),
            dynamicPositionsRepository = mock(),
            openedFrom = null,
            mobileLandingUseCase = mock(),
            customOffer = mock(),
            now = mock(),
            quantityUpdateUseCase = quantityUpdateUseCase
        )
        viewModel.initViewModel()

        // Then
        assertThat(viewModel.importantPictoViewModel).isNull()
    }

    @Test
    fun should_be_minimum_product_info_when_is_catalogue_zero() {
        // given
        val viewModelTest1 = viewModel(
            productDetails = Data().domain.productDetails.copy(
                product = product.copy(isAvailableInStore = false)
            )
        )
        val viewModelTest2 = viewModel(
            productDetails = Data().domain.productDetails.copy(
                product = product.copy(isAvailableInStore = null)
            )
        )
        // then
        assertThat(viewModelTest1.productInfoUnavailableType).isEqualTo(PRODUCT_NOT_SOLD_IN_PDV)
        assertThat(viewModelTest2.productInfoUnavailableType).isEqualTo(PRODUCT_NOT_SOLD_IN_PDV)
    }

    @Test
    fun should_be_unavailable_product_info_when_stock_is_zero_and_isAvailable_in_store_true() {
        // given
        val viewModelTest1 = viewModel(
            productDetails = Data().domain.productDetails.copy(
                product = product.copy(
                    isAvailableInStore = true,
                    stock = 0
                )
            )
        )
        // then
        assertThat(viewModelTest1.productInfoUnavailableType).isEqualTo(PRODUCT_STOCK_ZERO)
    }

    @Test
    fun should_be_available_product_info_when_stock_is_not_zero_and_isAvailable_in_store_true() {
        // given
        val viewModelTest1 = viewModel(
            productDetails = Data().domain.productDetails.copy(
                product = product.copy(
                    isAvailableInStore = true,
                    stock = 10
                )
            )
        )
        // then
        assertThat(viewModelTest1.productInfoUnavailableType).isNull()
    }

    @Test
    fun should_not_update_price_when_opened_form_prospectus() {
        // given
        val viewModelTest = viewModel(productDetails = null, openedFrom = FROM_PROSPECTUS)

        given(productDetailsInteractor.get(product)).willReturn(
            Single.just(
                Data().domain.productDetails.copy(
                    product = product.copy(
                        isAvailableInStore = true,
                        initialPrice = 13.0,
                        stock = 10
                    )
                )
            )
        )
        viewModelTest.initViewModel()
        // then
        Truth.assertThat(viewModelTest.price.get().toString()).contains("7,43")
    }

    @Test
    fun should_not_show_add_to_list_when_product_id_is_blank() {
        // given
        given(userSession.isSignedIn()).willReturn(true)
        val viewModelTest = viewModel(
            productDetails = productDetails.copy(product = product.copy(idProduit = "")),
            product = product.copy(idProduit = "")
        )
        // then
        assertThat(viewModelTest.isAddToListVisible.get()).isFalse()
    }

    /* ****************************************
     * Helpers
     * ****************************************/
    private fun shoppingCart(items: List<Item> = emptyList()) = items
}
