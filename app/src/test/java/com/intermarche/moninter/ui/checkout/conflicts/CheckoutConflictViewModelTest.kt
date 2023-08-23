package com.intermarche.moninter.ui.checkout.conflicts

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartsUseCase
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.deliveries.deliveriesFixtures
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.toJavaArrayList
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

    @Mock
    private lateinit var quantityUpdateUseCase: QuantityUpdateUseCase

    @Mock
    private lateinit var shoppingCartsUseCase: ShoppingCartsUseCase
    private lateinit var resources: AndroidResources
    private val locale = Locale.FRANCE

    private fun buildViewModel(checkoutConflicts: CheckoutConflicts): CheckoutConflictViewModel {
        val deliveries = deliveriesFixtures.copy(
            amount = 10.0,
            itemsCount = 2,
            valuations = SynchronizedItems.Valorization(
                totalDiscount = 1.0,
                totalLoyaltyCardBenefit = null,
                collectors = emptyList(),
            ),
            itmDeliveryMethods = deliveriesFixtures.itmDeliveryMethods!!.copy(
                deliveryMethods = mapOf(),
                conflict = checkoutConflicts,
            ),
            conflict = checkoutConflicts,
            mkpDeliveries = null,
        )
        return CheckoutConflictViewModel(
            shoppingCart,
            resources,
            locale,
            deliveries,
            tagContext = mock(),
            conflict = checkoutConflicts,
            quantityUpdateUseCase = quantityUpdateUseCase,
            shoppingCartsUseCase = shoppingCartsUseCase,
        )
    }

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        shoppingCart = mock()
        resources = AndroidResources(RuntimeEnvironment.application)
    }

    @Test
    fun should_redirect_to_delivery_methods_when_invalid_advantages_only() {
        val checkoutConflicts = CheckoutConflicts(
            invalidAdvantagesProducts = listOf("1").toJavaArrayList(),
            unavailableProducts = ArrayList(),
            noStockProducts = ArrayList(),
        )
        val viewModel = buildViewModel(checkoutConflicts)
        Truth.assertThat(viewModel.getRedirectionOnActionButton())
            .isInstanceOf(ToDeliveryMethods::class.java)
    }

    @Test
    fun should_redirect_to_shopping_cart_when_invalid_advantages_empty_or_with_others() {
        val checkoutConflicts = CheckoutConflicts(
            invalidAdvantagesProducts = listOf("1").toJavaArrayList(),
            unavailableProducts = (listOf("2").toJavaArrayList()),
            noStockProducts = ArrayList(),
        )
        val viewModel = buildViewModel(checkoutConflicts)
        Truth.assertThat(viewModel.getRedirectionOnActionButton())
            .isInstanceOf(ToShoppingCart::class.java)

        val checkoutConflicts2 = CheckoutConflicts(
            invalidAdvantagesProducts = listOf("1").toJavaArrayList(),
            unavailableProducts = ArrayList(),
            noStockProducts = (listOf("2").toJavaArrayList()),
        )
        val viewModel2 = buildViewModel(checkoutConflicts2)
        Truth.assertThat(viewModel2.getRedirectionOnActionButton())
            .isInstanceOf(ToShoppingCart::class.java)

        val checkoutConflicts3 = CheckoutConflicts(
            invalidAdvantagesProducts = listOf("1").toJavaArrayList(),
            unavailableProducts = (listOf("3").toJavaArrayList()),
            noStockProducts = (listOf("2").toJavaArrayList()),
        )
        val viewModel3 = buildViewModel(checkoutConflicts3)
        Truth.assertThat(viewModel3.getRedirectionOnActionButton())
            .isInstanceOf(ToShoppingCart::class.java)

        val checkoutConflicts4 = CheckoutConflicts(
            invalidAdvantagesProducts = ArrayList(),
            unavailableProducts = (listOf("3").toJavaArrayList()),
            noStockProducts = (listOf("2").toJavaArrayList()),
        )
        val viewModel4 = buildViewModel(checkoutConflicts4)
        Truth.assertThat(viewModel4.getRedirectionOnActionButton())
            .isInstanceOf(ToShoppingCart::class.java)
    }
}
