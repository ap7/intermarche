package com.intermarche.moninter.ui.cart.v2

import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartInfo
import com.intermarche.moninter.domain.cart.SynchronizedItems.DetailsPaniers
import com.intermarche.moninter.ui.cart.v2.STATE_CART.DOUBLE
import com.intermarche.moninter.ui.cart.v2.STATE_CART.EMPTY
import com.intermarche.moninter.ui.cart.v2.STATE_CART.NOT_ECOMERCE
import com.intermarche.moninter.ui.cart.v2.STATE_CART.PDV_ONLY
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class TwoShoppingCartViewModelTest {
    lateinit var viewModel: TwoShoppingCartViewModel
    @Mock
    lateinit var userSession: UserSession

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        viewModel = TwoShoppingCartViewModel(mock(), userSession, mock(), mock(), mock(), mock(), mock())
    }

    @Test
    fun should_empty_cart_when_no_products_mkp_neither_pdv() {
        // Given
        val detailsPaniers = DetailsPaniers(
                markertPlaceCart = CartInfo(0.0, nombreArticles = 0, valorisation = null),
                pdvCar = CartInfo(0.0, nombreArticles = 0, valorisation = null)
        )
        val uiTwoShopping = UiTwoShopping(
                isEcommerce = true,
                discountMkp = 0.0,
                discountItm = 0.0,
                eCommerceServices = emptyList(),
                detailsPaniers = detailsPaniers,
                numberProductIntermarche = 0
        )
        // When
        val cartState = viewModel.getStateCart(uiTwoShopping)

        //then
        Truth.assertThat(cartState.name == EMPTY.name).isTrue()

    }

    @Test
    fun should_empty_cart_when_details_panier_null_neither_pdv() {
        // Given
        val detailsPaniers = null
        val uiTwoShopping = UiTwoShopping(
                isEcommerce = true,
                discountMkp = 0.0,
                discountItm = 0.0,
                eCommerceServices = emptyList(),
                detailsPaniers = detailsPaniers,
                numberProductIntermarche = 0
        )
        // When
        val cartState = viewModel.getStateCart(uiTwoShopping)

        //then
        Truth.assertThat(cartState.name == EMPTY.name).isTrue()

    }

    @Test
    fun should_pdv_cart_when_no_products_mkp_not_empty_pdv() {
        // Given
        val detailsPaniers = DetailsPaniers(
                markertPlaceCart = CartInfo(0.0, nombreArticles = 0, valorisation = null),
                pdvCar = CartInfo(0.0, nombreArticles = 0, valorisation = null)
        )
        val uiTwoShopping = UiTwoShopping(
                isEcommerce = true,
                discountMkp = 0.0,
                discountItm = 0.0,
                eCommerceServices = emptyList(),
                detailsPaniers = detailsPaniers,
                numberProductIntermarche = 1
        )
        // When
        val cartState = viewModel.getStateCart(uiTwoShopping)

        //then
        Truth.assertThat(cartState.name == PDV_ONLY.name).isTrue()

    }

    @Test
    fun should_pdv_cart_when_details_panier_null_not_empty_pdv() {
        // Given
        val detailsPaniers = null
        val uiTwoShopping = UiTwoShopping(
                isEcommerce = true,
                discountMkp = 0.0,
                discountItm = 0.0,
                eCommerceServices = emptyList(),
                detailsPaniers = detailsPaniers,
                numberProductIntermarche = 1
        )
        // When
        val cartState = viewModel.getStateCart(uiTwoShopping)

        //then
        Truth.assertThat(cartState.name == PDV_ONLY.name).isTrue()

    }

    @Test
    fun should_double_cart_when_details_panier_not_empty_not_empty_pdv() {
        // Given
        given(userSession.isSignedIn()).willReturn(true)
        val detailsPaniers = DetailsPaniers(
                markertPlaceCart = CartInfo(0.0, nombreArticles = 1, valorisation = null),
                pdvCar = CartInfo(0.0, nombreArticles = 0, valorisation = null)
        )
        val uiTwoShopping = UiTwoShopping(
                isEcommerce = true,
                discountMkp = 0.0,
                discountItm = 0.0,
                eCommerceServices = emptyList(),
                detailsPaniers = detailsPaniers,
                numberProductIntermarche = 1
        )
        // When
        val cartState = viewModel.getStateCart(uiTwoShopping)

        //then
        Truth.assertThat(cartState.name == DOUBLE.name).isTrue()

    }

    @Test
    fun should_not_ecommerce_cart_when_is_not_ecommerce() {
        // Given
        val detailsPaniers = DetailsPaniers(
                markertPlaceCart = null,
                pdvCar = null
        )
        val uiTwoShopping = UiTwoShopping(
                isEcommerce = false,
                discountMkp = 0.0,
                discountItm = 0.0,
                eCommerceServices = emptyList(),
                detailsPaniers = detailsPaniers,
                numberProductIntermarche = 1
        )
        // When
        val cartState = viewModel.getStateCart(uiTwoShopping)

        //then
        Truth.assertThat(cartState.name == NOT_ECOMERCE.name).isTrue()

    }
}