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
