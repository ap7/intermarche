package com.intermarche.moninter.ui.favourite

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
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
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.UsualProductsViewModel.UsualProductsListener
import com.intermarche.moninter.ui.shared.viewmodel.ProductHeaderViewModel
import com.intermarche.moninter.ui.shared.viewmodel.TutorialViewModel
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.FilledCart
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.verify
import org.mockito.BDDMockito.verifyZeroInteractions
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale
import com.intermarche.moninter.ui.product.Data as ProductData
import com.intermarche.moninter.ui.store.Data as StoreData

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class UsualProductsViewModelTest {

    @Mock private lateinit var usualProductsRepository: ProductSearchRepository
    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var userSession: UserSession
    @Mock private lateinit var productCategoryRepository: ProductCategoryRepository
    @Mock private lateinit var productLocalPreferences: ProductLocalPreferences
    @Mock private lateinit var storesManager: UserStoresManager

    private val resources = AndroidResources(RuntimeEnvironment.application)
    private val context = RuntimeEnvironment.application
    lateinit var shoppingCart: ShoppingCart
    lateinit var viewModel: UsualProductsViewModel
    private val product = ProductData().domain.product
    private val store = StoreData().domain.store

    val storeStatusPresent = StorePresent(store)
    private val productCellModel: ProductCellLayout.Model = product.toCellModel(locale = Locale.FRANCE, resources = resources)

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        ItmSchedulers.initForTests()
        shoppingCart = MemoryShoppingCart(emptyList())

        given(usualProductsRepository.usualProducts(any()))
                .willAnswer { Single.just(listOf(product)) }

        given(productCategoryRepository.observeUniverses())
                .willAnswer { Observable.just(listOf(ProductCategory(12, "promotions", "imageUrl2", 3, false))) }

        given(userProfile.getAuthProfile()).willReturn(AuthProfile("access_token", "account_id"))
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(storeStatusPresent))
        given(userSession.isSignedIn()).willReturn(true)

        given(productLocalPreferences.userHasClosedUsualProductsTutorial).willReturn(true)

        viewModel = instantiateUsualProductsViewModel()

    }

    @Test
    fun should_observe_usual_products() {
        //when
        viewModel.initContent()

        //then
        assertThat(viewModel.productsViewModel).hasSize(2)
        assertThat(viewModel.productsViewModel[1]).isInstanceOf(UsualProductViewModel::class.java)
        assertThat((viewModel.productsViewModel[1] as UsualProductViewModel).cellModel).isEqualTo(productCellModel)
        assertThat(viewModel.emptyStateViewModel.get()).isNull()
    }

    @Test
    fun should_add_header_item_to_products() {
        //when
        viewModel.initContent()

        //then
        assertThat(viewModel.productsViewModel).hasSize(2)
        assertThat(viewModel.productsViewModel[0]).isInstanceOf(ProductHeaderViewModel::class.java)
        assertThat((viewModel.productsViewModel[0] as ProductHeaderViewModel).title).isEqualTo("promotions (1)")
    }

    @Test
    fun should_be_in_empty_state_when_no_usual_products() {
        //given
        given(usualProductsRepository.usualProducts(any()))
                .willAnswer { Single.just(emptyList<Product>()) }
        //when
        viewModel.initContent()
        //then
        assertThat(viewModel.productsViewModel).hasSize(0)
        assertThat(viewModel.emptyStateViewModel.get().titleRes).isEqualTo(R.string.usual_products_empty_state_title)
        assertThat(viewModel.emptyStateViewModel.get().imageRes).isEqualTo(R.drawable.img_usual_products)
        assertThat(viewModel.emptyStateViewModel.get().infoRes).isEqualTo(R.string.usual_products_empty_state_msg)
        assertThat(viewModel.emptyStateViewModel.get().actions.size).isEqualTo(1)
        assertThat(viewModel.emptyStateViewModel.get().actions[0].actionRes).isEqualTo(R.string.usual_products_empty_state_action)
    }

    @Test
    fun should_be_in_a_not_signed_state() {
        //given
        given(userSession.isSignedIn()).willReturn(false)
        //when
        viewModel.initContent()
        //then
        assertThat(viewModel.productsViewModel).hasSize(0)
        assertThat(viewModel.emptyStateViewModel.get().titleRes).isEqualTo(R.string.usual_products_not_signed_state_title)
        assertThat(viewModel.emptyStateViewModel.get().imageRes).isEqualTo(R.drawable.img_usual_products)
        assertThat(viewModel.emptyStateViewModel.get().infoRes).isEqualTo(R.string.usual_products_not_signed_state_msg)
        assertThat(viewModel.emptyStateViewModel.get().actions.size).isEqualTo(2)
        assertThat(viewModel.emptyStateViewModel.get().actions[0].actionRes).isEqualTo(R.string.usual_products_not_signed_state_sign_in)
        assertThat(viewModel.emptyStateViewModel.get().actions[1].actionRes).isEqualTo(R.string.usual_products_not_signed_state_sign_up)
        assertThat(viewModel.emptyStateViewModel.get().actions[1].actionDescriptionRes).isEqualTo(R.string.usual_products_not_signed_state_sign_up_desc)
    }

    @Test
    fun should_be_in_error_state_when_error() {
        //given
        given(usualProductsRepository.usualProducts(any()))
                .willAnswer { Single.error<List<Product>>(Exception()) }
        //when
        viewModel.initContent()
        //then
        assertThat(viewModel.productsViewModel).hasSize(0)
        assertThat(viewModel.emptyStateViewModel.get().titleRes).isEqualTo(R.string.error_unexpected)
        assertThat(viewModel.emptyStateViewModel.get().imageRes).isEqualTo(R.drawable.img_warning_connect)
        assertThat(viewModel.emptyStateViewModel.get().actions.size).isEqualTo(1)
        assertThat(viewModel.emptyStateViewModel.get().actions[0].actionRes).isEqualTo(R.string.retry)
    }


    @Test
    fun should_search_availability_be_available() {
        //given
        given(storesManager.getStoreOrError()).willReturn(Single.just(store.copy(eCommerceServices = listOf(Store.ECommerceService(Store.AccessMode.DRIVE),
                                                                                                            Store.ECommerceService(Store.AccessMode.DRIVE24)))))
        //when
        viewModel = instantiateUsualProductsViewModel()
        //then
        assertThat(viewModel.isSearchAvailable.get()).isTrue()
    }

    @Test
    fun should_search_availability_be_unavailable() {
        //given

        given(storesManager.observeStoreStatus()).willReturn(Observable.just(storeStatusPresent.copy(store = store.copy(eCommerceServices = emptyList()))))
        //when
        viewModel = instantiateUsualProductsViewModel()
        //then
        assertThat(viewModel.isSearchAvailable.get()).isFalse()
    }

    @Test
    fun should_toolbar_shopping_cart_be_empty() {
        //given
        shoppingCart = MemoryShoppingCart(emptyList())
        //when
        viewModel = instantiateUsualProductsViewModel()
        //then
        assertThat(viewModel.shoppingCartInfo.get()).isInstanceOf(ToolbarShoppingCartSummary.Model.EmptyCart::class.java)
    }

    @Test
    fun should_toolbar_shopping_cart_be_unavailable() {
        //given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = emptyList()))))
        //when
        viewModel = instantiateUsualProductsViewModel()
        //then
        assertThat(viewModel.shoppingCartInfo.get()).isInstanceOf(ToolbarShoppingCartSummary.Model.UnavailableCart::class.java)
    }

    @Test
    fun should_toolbar_shopping_cart_be_filled() {
        //given
        given(storesManager.getStoreOrError()).willReturn(Single.just(store.copy(eCommerceServices = listOf(mock()))))
        shoppingCart.addOrUpdate(product.copy(initialPrice = 5.0, type = PU), 2)
        //when
        viewModel = instantiateUsualProductsViewModel()
        //then
        assertThat(viewModel.shoppingCartInfo.get()).apply {
            isInstanceOf(ToolbarShoppingCartSummary.Model.FilledCart::class.java)
            isEqualTo(FilledCart("10,00 €", 1))
        }
    }

    @Test
    fun should_update_shopping_cart() {
        //given
        val product = product.copy(ean13 = "newProductId", initialPrice = 5.0, type = PU)
        //when
        viewModel.updateShoppingCart(product, 2)
        //then
        assertThat(shoppingCart.countTotal).isEqualTo(2)
        assertThat(shoppingCart.countUnique).isEqualTo(1)
        assertThat(shoppingCart["newProductId"]).isEqualTo(ShoppingCart.Item(product, 10.00, 2, product.isSubstitutable))
    }

    @Test
    fun should_get_shopping_cart_item() {
        //given
        val product = product.copy(ean13 = "newProductId", initialPrice = 5.0, type = PU)
        val expectedItem = ShoppingCart.Item(product, 10.00, 2, product.isSubstitutable)
        shoppingCart.addOrUpdate(product, 2)
        //when
        val item = viewModel.getShoppingCartItem("newProductId")
        //then
        assertThat(item).isEqualTo(expectedItem)
    }

    @Test
    fun should_expand_view_keep_track_of_expanded_product() {
        //given
        val product = product.copy(ean13 = "newProductId", initialPrice = 5.0, type = PU)
        given(usualProductsRepository.usualProducts(any()))
                .willAnswer { Single.just(listOf(product)) }
        viewModel.initContent()

        //when
        viewModel.expandView(product.ean13)
        viewModel.updateShoppingCart(product, 2)

        //then
        assertThat((viewModel.productsViewModel[1] as UsualProductViewModel).isExpanded.get()).isEqualTo(true)
    }

    @Test
    fun should_collapse_view_keep_track_of_collapsed_product() {
        //given
        val product = product.copy(ean13 = "newProductId", initialPrice = 5.0, type = PU)
        given(usualProductsRepository.usualProducts(any()))
                .willAnswer { Single.just(listOf(product)) }
        viewModel.initContent()

        //when
        viewModel.collapseView(product.ean13)
        viewModel.updateShoppingCart(product, 2)

        //then
        assertThat((viewModel.productsViewModel[1] as UsualProductViewModel).isExpanded.get()).isEqualTo(false)
    }

    @Test
    fun should_track_shopping_cart_changes() {
        //given
        viewModel.initContent()
        //when
        viewModel.updateShoppingCart(product, 6)
        //then
        assertThat((viewModel.productsViewModel[1] as UsualProductViewModel).quantityLabel).isEqualTo("6")
    }

    @Test
    fun should_clearing_usual_products_disposable_stop_tracking_shopping_cart_changes() {
        //given
        viewModel.initContent()
        //when
        viewModel.clearUsualProductsObserver()
        viewModel.updateShoppingCart(product, 6)
        //then
        assertThat((viewModel.productsViewModel[1] as UsualProductViewModel).quantityLabel).isNotEqualTo("6")
    }

    @Test
    fun should_show_tutorial_when_user_did_not_deselect_option() {
        // Given
        given(productLocalPreferences.userHasClosedUsualProductsTutorial).willReturn(false)

        // When
        viewModel.initContent()

        // Then
        assertThat(viewModel.productsViewModel[0]).isInstanceOf(TutorialViewModel::class.java)
    }

    @Test
    fun should_remove_tutorial_when_dismissed() {
        // Given
        given(productLocalPreferences.userHasClosedUsualProductsTutorial).willReturn(false)
        viewModel.initContent()
        val tutorial = viewModel.productsViewModel[0]
        assertThat(tutorial).isInstanceOf(TutorialViewModel::class.java)

        // When
        (tutorial as TutorialViewModel).onDismiss()

        // Then
        assertThat(viewModel.productsViewModel).doesNotContain(tutorial)
        verify(productLocalPreferences).userHasClosedUsualProductsTutorial = eq(true)
    }

    @Test
    fun should_not_try_to_fetch_products_but_show_emptystate_when_store_is_not_ecommerce() {
        // Given
        val noEcommerceStore = store.copy(eCommerceServices = emptyList())
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(storeStatusPresent.copy(store = noEcommerceStore)))
        given(storesManager.getStoreOrError()).willReturn(Single.just(noEcommerceStore))
        val listener = mock<UsualProductsListener>()
        viewModel.listener = listener

        // When
        viewModel.initContent()

        // Then
        verifyZeroInteractions(usualProductsRepository)
        val emptyStateViewModel = viewModel.emptyStateViewModel.get()
        assertThat(emptyStateViewModel).isNotNull()
        assertThat(emptyStateViewModel.titleRes).isEqualTo(R.string.universes_not_an_ecommerce_store)
        assertThat(emptyStateViewModel.infoRes).isEqualTo(R.string.universes_not_an_ecommerce_explain)
        assertThat(emptyStateViewModel.actions).hasSize(1)

        emptyStateViewModel.actions[0].onClick()
        verify(listener).onSelectStoreClick()
    }

    private fun instantiateUsualProductsViewModel(): UsualProductsViewModel {
        return UsualProductsViewModel(context = context,
                                      resources = resources,
                                      userProfile = userProfile,
                                      userSession = userSession,
                                      shoppingCart = shoppingCart,
                                      usualProductsRepository = usualProductsRepository,
                                      productCategoryRepository = productCategoryRepository,
                                      locale = Locale.FRANCE,
                                      productLocalPreferences = productLocalPreferences,
                                      storesManager = storesManager)
    }

}
