package com.intermarche.moninter.ui.checkout.conflicts

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import org.junit.Assert.assertThat
import org.junit.Test
import org.mockito.Mock

class CheckoutConflictViewModelTest {

    @Mock lateinit var shoppingCart: ShoppingCart
    @Mock lateinit var userStoresManager: UserStoresManager


    private val model: CheckoutConflictViewModel by lazy {
        CheckoutConflictViewModel(shoppingCart, userStoresManager, checkoutConflicts)
    }

    private val product = Data().domain.product

    @Test
    fun should_update_to_verifies_view() {
        //Given

        //given
        val product1 = product.copy(ean13 = "1", isSubstitutable = true, pricePerUnit = 2.20, imageUrl = "url1")
        val product2 = product.copy(ean13 = "2", isSubstitutable = true, pricePerUnit = 3.66)
        val product3 = product.copy(ean13 = "3", isSubstitutable = false, pricePerUnit = 2.48)

        val item1 = Item(product = product1,
                         quantityIncrementCount = 1,
                         acceptsSubstitution = true,
                         isSynced = true)

        val item2 = Item(product = product2,
                         quantityIncrementCount = 1,
                         acceptsSubstitution = false,
                         isSynced = true)

        val item3 = Item(product = product3,
                         quantityIncrementCount = 1,
                         acceptsSubstitution = false,
                         isSynced = true)

        givenCart((listOf(item1, item2, item3)))


        //When
        model.setData()

        //Then

        assertThat(model.views.size == 6)

    }

    val checkoutConflicts = CheckoutConflicts(invalidAdvantagesProducts = listOf("1"),
                                              unavailableProducts = (listOf("2")),
                                              noStockProducts = (listOf("3")))


    /* *********************************************
     * Helper
     * *********************************************/
    private fun givenCart(items: List<Item>) {
        given(shoppingCart.getItems()).willReturn(items)
        given(shoppingCart.observeItems()).willReturn(Observable.just(items))
    }

}
