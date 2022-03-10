package com.intermarche.moninter.ui.store.shop

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import java.util.Locale
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runBlockingTest
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers
import org.mockito.Mockito.isNull
import org.mockito.Mockito.verify

class ShopViewModelTest {

    private lateinit var locale: Locale
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var useCase: GetShopUseCase
    private lateinit var viewModel: ShopViewModel
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private lateinit var localPreferences: LocalPreferences
    private lateinit var storesManager: UserStoresManager

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        productData = productData()
        storeData = storeData()
        useCase = mock()
        locale = Locale.FRANCE
        shoppingCart = mock()
        localPreferences = mock()
        storesManager = mock()
        viewModel = ShopViewModel(useCase, shoppingCart, mock(), storesManager, mock(), mock())
    }

    @ExperimentalCoroutinesApi
    @Test
    fun should_observe_shop() {
        // Given
        runBlockingTest {
            given(localPreferences.getOnlyItmProductOptin()).willReturn(false)
            given(useCase.execute(any(), any())).willReturn(Single.create(mock()))
            // When
            val observer = viewModel.observeShop("shopId", "imageUrl").test()
            // Then
            observer.assertNoErrors()
                .assertNotComplete()
                .assertValueCount(1)
        }
    }

    @Test
    fun should_get_shopping_cart_item() {
        // Given
        val product = productData.domain.product
        val shoppingCartItem = Item(product, 1, false, true)
        given(shoppingCart[eq("3571492480009"), isNull()]).willReturn(shoppingCartItem)

        // When
        val cartItem = viewModel.getShoppingCartItem("3571492480009")

        // Then
        Truth.assertThat(cartItem).isEqualTo(shoppingCartItem)
    }

    @Test
    fun should_add_or_update_shopping_cart_item() {
        // Given
        val product = productData.domain.product

        // When
        viewModel.updateItemQuantity(product, 2)

        // Then
        verify(shoppingCart).addProductIntoCart(
            eq(product),
            eq(2),
            eq(true),
            ArgumentMatchers.isNull(),
            ArgumentMatchers.isNull()
        )
    }
}
