package com.intermarche.moninter.ui.checkout.conflicts

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.toJavaArrayList
import io.reactivex.Observable
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RuntimeEnvironment
import java.util.Locale

class CheckoutConflictViewModelTest {

    @Mock lateinit var shoppingCart: ShoppingCart
    @Mock lateinit var filledSynchronizedItems: FilledSynchronizedItems
    @Mock lateinit var footerCartView: FooterCartView
    private lateinit var resources: AndroidResources
    private val locale = Locale.FRANCE


    private val model: CheckoutConflictViewModel by lazy {
        CheckoutConflictViewModel(shoppingCart, resources, locale, filledSynchronizedItems,
                                  footerCartView,
                                  replaceItem = mock(),
                                  showQuantitypicker = mock(),
                                  finishActivity = mock())
    }



    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        shoppingCart = mock()
        resources = AndroidResources(RuntimeEnvironment.application)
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

        Truth.assertThat(model.views.size == 6).isTrue()

    }


    val checkoutConflicts = CheckoutConflicts(invalidAdvantagesProducts = listOf("1").toJavaArrayList(),
                                              unavailableProducts = (listOf("2").toJavaArrayList()),
                                              noStockProducts = (listOf("3").toJavaArrayList()))


    /* *********************************************
     * Helper
     * *********************************************/
    private fun givenCart(items: List<Item>) {
        given(shoppingCart.getItems()).willReturn(items)
        given(shoppingCart.observeItems()).willReturn(Observable.just(items))
    }

}
