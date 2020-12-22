package com.intermarche.moninter.ui.checkout.conflicts

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.toJavaArrayList
import io.reactivex.Observable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class CheckoutConflictViewModelTest {

    @Mock lateinit var shoppingCart: ShoppingCart
    @Mock lateinit var footerCartView: FooterCartView
    private lateinit var resources: AndroidResources
    private val locale = Locale.FRANCE


    private fun buildViewModel(checkoutConflicts: CheckoutConflicts): CheckoutConflictViewModel {
        val deliveries = Deliveries(itmDeliveryMethods = DeliveryMethods(conflict = checkoutConflicts))
        return CheckoutConflictViewModel(shoppingCart, resources, locale, deliveries,
                                         footerCartView, mock(),
                                         tagContext = mock(),
                                         conflict = checkoutConflicts)
    }


    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        shoppingCart = mock()
        resources = AndroidResources(RuntimeEnvironment.application)
    }


    @Test
    fun should_redirect_to_delivery_methods_when_invalid_advantages_only() {
        val checkoutConflicts = CheckoutConflicts(invalidAdvantagesProducts = listOf("1").toJavaArrayList(),
                                                  unavailableProducts = ArrayList(),
                                                  noStockProducts = ArrayList())
        val viewModel = buildViewModel(checkoutConflicts)
        Truth.assertThat(viewModel.getRedirectionOnActionButton()).isInstanceOf(ToDeliveryMethods::class.java)
    }

    @Test
    fun should_redirect_to_shopping_cart_when_invalid_advantages_empty_or_with_others() {

        val checkoutConflicts = CheckoutConflicts(invalidAdvantagesProducts = listOf("1").toJavaArrayList(),
                                                  unavailableProducts = (listOf("2").toJavaArrayList()),
                                                  noStockProducts = ArrayList())
        val viewModel = buildViewModel(checkoutConflicts)
        Truth.assertThat(viewModel.getRedirectionOnActionButton()).isInstanceOf(ToShoppingCart::class.java)

        val checkoutConflicts2 = CheckoutConflicts(invalidAdvantagesProducts = listOf("1").toJavaArrayList(),
                                                   unavailableProducts = ArrayList(),
                                                   noStockProducts = (listOf("2").toJavaArrayList()))
        val viewModel2 = buildViewModel(checkoutConflicts2)
        Truth.assertThat(viewModel2.getRedirectionOnActionButton()).isInstanceOf(ToShoppingCart::class.java)

        val checkoutConflicts3 = CheckoutConflicts(invalidAdvantagesProducts = listOf("1").toJavaArrayList(),
                                                   unavailableProducts = (listOf("3").toJavaArrayList()),
                                                   noStockProducts = (listOf("2").toJavaArrayList()))
        val viewModel3 = buildViewModel(checkoutConflicts3)
        Truth.assertThat(viewModel3.getRedirectionOnActionButton()).isInstanceOf(ToShoppingCart::class.java)

        val checkoutConflicts4 = CheckoutConflicts(invalidAdvantagesProducts = ArrayList(),
                                                   unavailableProducts = (listOf("3").toJavaArrayList()),
                                                   noStockProducts = (listOf("2").toJavaArrayList()))
        val viewModel4 = buildViewModel(checkoutConflicts4)
        Truth.assertThat(viewModel4.getRedirectionOnActionButton()).isInstanceOf(ToShoppingCart::class.java)
    }

}
