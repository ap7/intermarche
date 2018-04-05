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
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.FilledCart
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.any
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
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
    @Mock lateinit var userProfile: UserProfile
    @Mock lateinit var userSession: UserSession
    private val resources = AndroidResources(RuntimeEnvironment.application)
    private val context = RuntimeEnvironment.application
    lateinit var shoppingCart: ShoppingCart
    lateinit var viewModel: UsualProductsViewModel
    private val product = ProductData().domain.product
    private val store = StoreData().domain.store
    private val productCellModel: ProductCellLayout.Model = product.toCellModel(locale = Locale.FRANCE, resources = resources)

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        ItmSchedulers.initForTests()
        shoppingCart = MemoryShoppingCart(emptyList())

        given(usualProductsRepository.usualProducts(any(), any()))
                .willAnswer { Single.just(listOf(product)) }

        given(userProfile.getAuthProfile()).willReturn(AuthProfile("access_token", "account_id"))
        given(userProfile.getDriveStore()).willReturn(store)
        given(userSession.isSignedIn()).willReturn(true)

    }

    @Test
    fun should_observe_usual_products() {
        //given
        given(usualProductsRepository.usualProducts(any(), any()))
                .willAnswer { Single.just(listOf(product)) }
        //when
        viewModel = instantiateUsualProductsViewModel()

        //then
        assertThat(viewModel.productsViewModel).hasSize(1)
        assertThat(viewModel.productsViewModel[0]).isInstanceOf(UsualProductViewModel::class.java)
        assertThat((viewModel.productsViewModel[0] as UsualProductViewModel).cellModel).isEqualTo(productCellModel)
        assertThat(viewModel.emptyStateViewModel.get()).isNull()
    }

    @Test
    fun should_be_in_empty_state_when_no_usual_products() {
        //given
        given(usualProductsRepository.usualProducts(any(), any()))
                .willAnswer { Single.just(emptyList<Product>()) }
        //when
        viewModel = instantiateUsualProductsViewModel()
        //then
        assertThat(viewModel.productsViewModel).hasSize(0)
        assertThat(viewModel.emptyStateViewModel.get().titleRes).isEqualTo(R.string.usual_products_empty_state_title)
        assertThat(viewModel.emptyStateViewModel.get().imageRes).isEqualTo(R.drawable.ic_cart_empty)
        assertThat(viewModel.emptyStateViewModel.get().infoRes).isEqualTo(R.string.usual_products_empty_state_msg)
    }

    @Test
    fun should_be_in_error_state_when_error() {
        //given
        given(usualProductsRepository.usualProducts(any(), any()))
                .willAnswer { Single.error<List<Product>>(Exception()) }
        //when
        viewModel = instantiateUsualProductsViewModel()
        //then
        assertThat(viewModel.productsViewModel).hasSize(0)
        assertThat(viewModel.emptyStateViewModel.get().titleRes).isEqualTo(R.string.error_unexpected)
        assertThat(viewModel.emptyStateViewModel.get().imageRes).isEqualTo(R.drawable.img_warning)
        assertThat(viewModel.emptyStateViewModel.get().actions.size).isEqualTo(1)
        assertThat(viewModel.emptyStateViewModel.get().actions[0].actionRes).isEqualTo(R.string.retry)
    }


    @Test
    fun should_search_availability_be_available() {
        //given
        given(userProfile.getDriveStore()).willReturn(store.copy(eCommerceServices = listOf(Store.ECommerceService(Store.AccessMode.DRIVE),
                                                                                            Store.ECommerceService(Store.AccessMode.DRIVE24))))
        //when
        viewModel = instantiateUsualProductsViewModel()
        //then
        assertThat(viewModel.isSearchAvailable.get()).isTrue()
    }

    @Test
    fun should_search_availability_be_unavailable() {
        //given
        given(userProfile.getDriveStore()).willReturn(store.copy(eCommerceServices = emptyList()))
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
        given(userProfile.getDriveStore()).willReturn(store.copy(eCommerceServices = emptyList()))
        //when
        viewModel = instantiateUsualProductsViewModel()
        //then
        assertThat(viewModel.shoppingCartInfo.get()).isInstanceOf(ToolbarShoppingCartSummary.Model.UnavailableCart::class.java)
    }

    @Test
    fun should_toolbar_shopping_cart_be_filled() {
        //given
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
        viewModel = instantiateUsualProductsViewModel()
        val product = product.copy(ean13 = "newProductId", initialPrice = 5.0, type = PU)
        //when
        viewModel.updateShoppingCart(product, 2)
        //then
        assertThat(shoppingCart.countTotal).isEqualTo(2)
        assertThat(shoppingCart.countUnique).isEqualTo(1)
        assertThat(shoppingCart["newProductId"]).isEqualTo(ShoppingCart.Item(product, 10.00, 2))
    }

    @Test
    fun should_get_shopping_cart_item() {
        //given
        val product = product.copy(ean13 = "newProductId", initialPrice = 5.0, type = PU)
        val expectedItem = ShoppingCart.Item(product, 10.00, 2)
        shoppingCart.addOrUpdate(product, 2)
        viewModel = instantiateUsualProductsViewModel()
        //when
        val item = viewModel.getShoppingCartItem("newProductId")
        //then
        assertThat(item).isEqualTo(expectedItem)
    }

    @Test
    fun should_expand_view_keep_track_of_expanded_product() {
        //given
        val product = product.copy(ean13 = "newProductId", initialPrice = 5.0, type = PU)
        given(usualProductsRepository.usualProducts(any(), any()))
                .willAnswer { Single.just(listOf(product)) }
        viewModel = instantiateUsualProductsViewModel()

        //when
        viewModel.expandView(product.ean13)
        viewModel.updateShoppingCart(product, 2)

        //then
        assertThat((viewModel.productsViewModel[0] as UsualProductViewModel).isExpanded.get()).isEqualTo(true)
    }

    @Test
    fun should_collapse_view_keep_track_of_collapsed_product() {
        //given
        val product = product.copy(ean13 = "newProductId", initialPrice = 5.0, type = PU)
        given(usualProductsRepository.usualProducts(any(), any()))
                .willAnswer { Single.just(listOf(product)) }
        viewModel = instantiateUsualProductsViewModel()

        //when
        viewModel.collapseView(product.ean13)
        viewModel.updateShoppingCart(product, 2)

        //then
        assertThat((viewModel.productsViewModel[0] as UsualProductViewModel).isExpanded.get()).isEqualTo(false)
    }

    private fun instantiateUsualProductsViewModel(): UsualProductsViewModel {
        return UsualProductsViewModel(context = context,
                                      resources = resources,
                                      userProfile = userProfile,
                                      userSession = userSession,
                                      shoppingCart = shoppingCart,
                                      usualProductsRepository = usualProductsRepository,
                                      locale = Locale.FRANCE)
    }

}