package com.intermarche.moninter.ui.shared.dialog

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.unsafeLazy
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers
import org.mockito.Mockito.verify

class QuantityPickerViewModelTest {
    private val viewModel: QuantityUpdateViewModel by unsafeLazy {
        QuantityUpdateViewModel(shoppingCart, mock(), tagContext = mock())
    }
    private lateinit var shoppingCart: ShoppingCart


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


    private val product = Product(idProduit = "3571492480009",
                                  brand = "labeyrie",
                                  label = "Saumon fumé BIO",
                                  conditioning = "La barquette de 4 tranches ",
                                  volume = 130,
                                  initialPrice = 7.43,
                                  pricePerUnit = 7.43,
                                  firstQuantityIncrement = 1,
                                  quantityIncrement = 1,
                                  maxQuantityIncrementCount = 99,
                                  stock = 500,
                                  isSubstitutable = true,
                                  type = PU,
                                  priceUnitLabel = "€/Kilo",
                                  imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                  privateData = "private data",
                                  isCumbersome = false,
                                  benefits = emptyList(),
                                  universeId = 12,
                                  shelveId = 15,
                                  familyId = 18,
                                  pictograms = emptyList(),
                                  isAvailableInStore = true,
                                  collector = null,
                                  imageUrls = emptyList(),
                                  idProduitNtf = "",
                                  isPresentAlcoholProduct = false)
}
