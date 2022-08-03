package com.intermarche.moninter.ui.favourite

import android.content.SharedPreferences
import android.os.Build
import android.os.Looper
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.ProductLocalPreferences
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.FavouriteProductsListener
import com.intermarche.moninter.ui.product.Data as ProductData
import com.intermarche.moninter.ui.shared.viewmodel.ProductHeaderViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.viewmodel.TutorialViewModel
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.FilledCart
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.ui.store.Data as StoreData
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import java.util.Locale
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.isNull
import org.mockito.BDDMockito.verify
import org.mockito.BDDMockito.verifyNoInteractions
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class FavouriteProductsViewModelTest {
    @get: Rule
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var usualProductsRepository: ProductSearchRepository

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var userSession: UserSession

    @Mock
    private lateinit var productCategoryRepository: ProductCategoryRepository

    @Mock
    private lateinit var productLocalPreferences: ProductLocalPreferences

    @Mock
    private lateinit var storesManager: UserStoresManager

    @Mock
    private lateinit var favouriteListsRepository: FavouriteListsRepository

    @Mock
    private lateinit var mockPreferences: SharedPreferences

    private val resources = AndroidResources(RuntimeEnvironment.application)
    private val context = RuntimeEnvironment.application
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var viewModel: FavouriteProductsViewModel
    private val product = ProductData().domain.product
    private val store = StoreData().domain.store

    private val storeStatusPresent = StorePresent(store)
    private val productCellModel: CellProductModel =
        product.toCellModel(locale = Locale.FRANCE, resources = resources)

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(mockPreferences)
        ItmSchedulers.initForTests()
        shoppingCart = mock()
        given(storesManager.getStoreSafe()).willReturn(Single.just(Optional(store)))
        given(usualProductsRepository.usualProducts(any(), any(), any()))
            .willAnswer { Single.create<List<Product>> { it.onSuccess(listOf(product)) } }

        given(productCategoryRepository.observeUniverses())
            .willAnswer {
                Observable.just(
                    listOf(
                        ProductCategory(
                            12,
                            "promotions",
                            "imageUrl2",
                            3,
                            false
                        )
                    )
                )
            }

        given(userProfile.getAuthProfile()).willReturn(AuthProfile("account_id"))
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(storeStatusPresent))
        given(userSession.isSignedIn()).willReturn(true)

        given(productLocalPreferences.userHasClosedUsualProductsTutorial).willReturn(true)
        given(shoppingCart.observeItems(ALL)).willReturn(Observable.just(emptyList()))
        given(shoppingCart.observeItems(ITM)).willReturn(Observable.just(emptyList()))

        viewModel = instantiateUsualProductsViewModel()
        viewModel.isFavouriteListDetails = false
    }

    @Test
    fun should_observe_usual_products() {
        // when
        viewModel.initContent()

        // then
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertThat(viewModel.productsViewModel).hasSize(2)
        assertThat(viewModel.productsViewModel[1]).isInstanceOf(ProductItemViewModel::class.java)
        assertThat((viewModel.productsViewModel[1] as ProductItemViewModel).cellModel).isEqualTo(
            productCellModel
        )
        assertThat(viewModel.emptyStateViewModel.get()).isNull()
    }

    @Test
    fun should_add_header_item_to_products() {
        // when
        viewModel.initContent()

        // then
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertThat(viewModel.productsViewModel).hasSize(2)
        assertThat(viewModel.productsViewModel[0]).isInstanceOf(ProductHeaderViewModel::class.java)
        assertThat((viewModel.productsViewModel[0] as ProductHeaderViewModel).title).isEqualTo("promotions (1)")
    }

    @Test
    fun should_be_in_empty_state_when_no_usual_products() {
        // given
        given(usualProductsRepository.usualProducts(any(), any(), any()))
            .willAnswer { Single.create<List<Product>> { it.onSuccess(emptyList()) } }
        // when
        viewModel.initContent()
        // then
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        val emptyState = viewModel.emptyStateViewModel.get()!!
        assertThat(viewModel.productsViewModel).hasSize(0)
        assertThat(emptyState.titleRes).isEqualTo(R.string.usual_products_empty_state_title)
        assertThat(emptyState.imageRes).isEqualTo(R.drawable.img_usual_products)
        assertThat(emptyState.infoRes).isEqualTo(R.string.usual_products_empty_state_msg)
        assertThat(emptyState.actions.size).isEqualTo(1)
        assertThat(emptyState.actions[0].actionRes).isEqualTo(R.string.usual_products_empty_state_action)
    }

    @Test
    fun should_be_in_a_not_signed_state() {
        // given
        given(userSession.isSignedIn()).willReturn(false)
        // when
        viewModel.checkUserSession()
        // then
        assertThat(viewModel.productsViewModel).hasSize(0)
        val emptyState = viewModel.emptyStateViewModel.get()!!
        assertThat(emptyState.titleRes).isEqualTo(R.string.usual_products_not_signed_state_title)
        assertThat(emptyState.imageRes).isEqualTo(R.drawable.img_usual_products)
        assertThat(emptyState.infoRes).isEqualTo(R.string.usual_products_not_signed_state_msg)
        assertThat(emptyState.actions.size).isEqualTo(2)
        assertThat(emptyState.actions[0].actionRes).isEqualTo(R.string.usual_products_not_signed_state_sign_in)
        assertThat(emptyState.actions[1].actionRes).isEqualTo(R.string.usual_products_not_signed_state_sign_up)
        assertThat(emptyState.actions[1].actionDescriptionRes).isEqualTo(R.string.usual_products_not_signed_state_sign_up_desc)
    }

    @Test
    fun should_be_in_error_state_when_error() {
        // given
        given(usualProductsRepository.usualProducts(any(), any(), any()))
            .willAnswer { Single.create<List<Product>> { it.onError(Exception()) } }
        // when
        viewModel.initContent()
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // then
        assertThat(viewModel.productsViewModel).hasSize(0)
        val emptyState = viewModel.emptyStateViewModel.get()!!
        assertThat(emptyState.titleRes).isEqualTo(R.string.error_unexpected)
        assertThat(emptyState.imageRes).isEqualTo(R.drawable.img_warning_connect)
        assertThat(emptyState.actions.size).isEqualTo(1)
        assertThat(emptyState.actions[0].actionRes).isEqualTo(R.string.retry)
    }

    @Test
    fun should_search_availability_be_available() {
        // given
        given(storesManager.getStoreOrError()).willReturn(
            Single.just(
                store.copy(
                    eCommerceServices = listOf(
                        Store.ECommerceService(Store.AccessMode.DRIVE),
                        Store.ECommerceService(Store.AccessMode.DRIVE24)
                    )
                )
            )
        )
        // when
        viewModel.initContent()
        // then
        assertThat(viewModel.isSearchAvailable.get()).isTrue()
    }

    @Test
    fun should_search_availability_be_unavailable() {
        // given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                storeStatusPresent.copy(
                    store = store.copy(eCommerceServices = emptyList())
                )
            )
        )
        // when
        viewModel.initContent()
        // then
        assertThat(viewModel.isSearchAvailable.get()).isFalse()
    }

    @Test
    fun should_toolbar_shopping_cart_be_empty() {
        given(shoppingCart.observeToolbar()).willReturn(Observable.just(0))
        // when
        viewModel.initContent()

        // then
        assertThat(viewModel.shoppingCartInfo.get()).isInstanceOf(ToolbarShoppingCartSummary.Model.EmptyCart::class.java)
    }

    @Test
    fun should_toolbar_shopping_cart_be_unavailable() {
        // given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    store.copy(
                        eCommerceServices = emptyList()
                    )
                )
            )
        )
        // when
        viewModel.initContent()
        // then
        assertThat(viewModel.shoppingCartInfo.get()).isInstanceOf(ToolbarShoppingCartSummary.Model.UnavailableCart::class.java)
    }

    @Test
    fun should_toolbar_shopping_cart_be_filled() {
        // given
        given(storesManager.getStoreOrError()).willReturn(
            Single.just(
                store.copy(
                    eCommerceServices = listOf(
                        mock()
                    )
                )
            )
        )
        val product = product.copy(initialPrice = 5.0, type = PU)
        val items = listOf(Item(product, 2, false, true))
        given(shoppingCart.getItems()).willReturn(items)
        given(shoppingCart.observeToolbar()).willReturn(Observable.just(items.size))
        given(shoppingCart.getTotalCartsPrice()).willReturn(10.0)

        // when
        viewModel.initContent()

        // then
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertThat(viewModel.shoppingCartInfo.get()).apply {
            isInstanceOf(ToolbarShoppingCartSummary.Model.FilledCart::class.java)
            isEqualTo(FilledCart("10,00 €", 1))
        }
    }

    @Test
    fun should_update_shopping_cart() {
        // given
        val product = product.copy(idProduit = "newProductId", initialPrice = 5.0, type = PU)
        // when
        viewModel.updateItemQuantity(product, 2)

        // then
        verify(shoppingCart).addProductIntoCart(
            eq(product),
            eq(2),
            eq(true),
            ArgumentMatchers.isNull(),
            ArgumentMatchers.isNull()
        )
    }

    @Test
    fun should_get_shopping_cart_item() {
        // given
        val product = product.copy(idProduit = "newProductId", initialPrice = 5.0, type = PU)
        val expectedItem = ShoppingCart.Item(product, 2, product.isSubstitutable, true)
        given(shoppingCart[eq("newProductId"), isNull()]).willReturn(expectedItem)

        // when
        val item = viewModel.getShoppingCartItem("newProductId")

        // then
        assertThat(item).isEqualTo(expectedItem)
    }

    @Test
    fun should_clearing_usual_products_disposable_stop_tracking_shopping_cart_changes() {
        // given
        viewModel.initContent()
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // when
        viewModel.clearUsualProductsObserver()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        viewModel.updateItemQuantity(product, 6)
        // then
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertThat((viewModel.productsViewModel[1] as ProductItemViewModel).quantityLabel).isNotEqualTo(
            "6"
        )
    }

    @Test
    fun should_show_tutorial_when_user_did_not_deselect_option() {
        // Given
        given(productLocalPreferences.userHasClosedUsualProductsTutorial).willReturn(false)

        // When
        viewModel.initContent()
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        assertThat(viewModel.productsViewModel[0]).isInstanceOf(TutorialViewModel::class.java)
    }

    @Test
    fun should_remove_tutorial_when_dismissed() {
        // Given
        given(productLocalPreferences.userHasClosedUsualProductsTutorial).willReturn(false)
        viewModel.initContent()
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        val tutorial = viewModel.productsViewModel[0]
        assertThat(tutorial).isInstanceOf(TutorialViewModel::class.java)

        // When
        (tutorial as TutorialViewModel).onDismiss()

        // Then
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertThat(viewModel.productsViewModel).doesNotContain(tutorial)
        verify(productLocalPreferences).userHasClosedUsualProductsTutorial = eq(true)
    }

    @Test
    fun should_not_try_to_fetch_products_but_show_emptystate_when_store_is_not_ecommerce() {
        // Given
        val noEcommerceStore = store.copy(eCommerceServices = emptyList())
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                storeStatusPresent.copy(
                    store = noEcommerceStore
                )
            )
        )
        given(storesManager.getStoreOrError()).willReturn(Single.just(noEcommerceStore))
        val listener = mock<FavouriteProductsListener>()
        viewModel.listener = listener

        // When
        viewModel.initContent()
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        // Then
        verifyNoInteractions(usualProductsRepository)
        val emptyStateViewModel = viewModel.emptyStateViewModel.get()!!
        assertThat(emptyStateViewModel).isNotNull()
        assertThat(emptyStateViewModel.titleRes).isEqualTo(R.string.not_an_ecommerce_store)
        assertThat(emptyStateViewModel.infoRes).isEqualTo(R.string.not_an_ecommerce_explain)
        assertThat(emptyStateViewModel.actions).hasSize(1)

        emptyStateViewModel.actions[0].onClick()
        verify(listener).onSelectStoreClick()
    }

    private fun instantiateUsualProductsViewModel(): FavouriteProductsViewModel {
        return FavouriteProductsViewModel(
            context = context,
            resources = resources,
            userProfile = userProfile,
            userSession = userSession,
            shoppingCart = shoppingCart,
            usualProductsRepository = usualProductsRepository,
            productCategoryRepository = productCategoryRepository,
            locale = Locale.FRANCE,
            productLocalPreferences = productLocalPreferences,
            storesManager = storesManager,
            favouriteListsRepository = favouriteListsRepository,
            tagContext = mock(),
            quantityUpdateUseCase = mock(),
            tagManager = mock()
        )
    }
}
