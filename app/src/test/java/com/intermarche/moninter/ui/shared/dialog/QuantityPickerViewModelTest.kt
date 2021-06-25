package com.intermarche.moninter.ui.shared.dialog

import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers
import org.mockito.Mock
import org.mockito.Mockito.verify

class QuantityPickerViewModelTest {
    private val viewModel: QuantityUpdateViewModel by unsafeLazy {
        QuantityUpdateViewModel(shoppingCart, mock(), tagContext = mock())
    }
    private lateinit var shoppingCart: ShoppingCart

    private val product = Data().domain.product.copy(shelveId = 15, familyId = 18)

    @Before
    fun setUp() {
        shoppingCart = mock()
    }

    @Test
    fun should_update_with_quantity_diff_when_change_quantity() {
        //Given
        val newQuantity = 5
        val oldQuantity = 1
        val expectedQuantity = 4
        //When
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
        //Then
        verify(shoppingCart).addProductIntoCart(eq(product), eq(expectedQuantity), eq(true), ArgumentMatchers.isNull(), ArgumentMatchers.isNull())
    }

    @Test
    fun should_update_with_negative_quantity_diff_when_change_with_low_quantity() {
        //Given
        val newQuantity = 1
        val oldQuantity = 5
        val expectedQuantity = -4
        //When
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
        //Then
        verify(shoppingCart).addProductIntoCart(eq(product), eq(expectedQuantity), eq(true), ArgumentMatchers.isNull(), offerId = ArgumentMatchers.isNull())

    }

}
