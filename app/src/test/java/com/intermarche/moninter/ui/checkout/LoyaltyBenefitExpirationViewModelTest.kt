package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.delivery.BaseDeliveryAlertDialogViewModel.OnDialogClickListener
import com.intermarche.moninter.ui.checkout.delivery.DeliveryAlertDialogViewModelFactory
import com.intermarche.moninter.ui.checkout.delivery.LoyaltyBenefitExpirationViewModel
import com.intermarche.moninter.ui.product.Data
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.ZonedDateTime
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class LoyaltyBenefitExpirationViewModelTest {

    private lateinit var androidResources: AndroidResources
    private val context: Context = RuntimeEnvironment.application
    private lateinit var viewModelFactory: DeliveryAlertDialogViewModelFactory
    lateinit var viewModel: LoyaltyBenefitExpirationViewModel

    @Before
    fun before() {
        Locale.setDefault(Locale.FRANCE)
        androidResources = AndroidResources(context)
        viewModelFactory = DeliveryAlertDialogViewModelFactory(androidResources, context)
    }

    @Test
    fun should_product_list_title_be_singular() {
        // when
        viewModel = viewModelFactory.supplyLoyaltyBenefitExpirationViewModel(getShoppingCartItems(1), 1.01, timeSlot, onDialogClickListener)

        // then
        assertThat(viewModel.productListTitle).isEqualTo("Produit concerné (1)")
    }

    @Test
    fun should_product_list_title_be_plural() {
        // when
        viewModel = viewModelFactory.supplyLoyaltyBenefitExpirationViewModel(getShoppingCartItems(3), 1.01, timeSlot, onDialogClickListener)

        // then
        assertThat(viewModel.productListTitle).isEqualTo("Produits concernés (3)")
    }

    @Test
    fun should_warning_be_singular() {
        // when
        viewModel = viewModelFactory.supplyLoyaltyBenefitExpirationViewModel(getShoppingCartItems(1), 1.0, timeSlot, onDialogClickListener)

        // then
        assertThat(viewModel.warningMessage.toString()).isEqualTo("Les avantages carte d\'un produit (soit 1 €) expireront avant votre créneau du Lundi 01/01 (17h-19h)")
    }

    @Test
    fun should_warning_be_plural() {
        // when
        viewModel = viewModelFactory.supplyLoyaltyBenefitExpirationViewModel(getShoppingCartItems(3), 1.01, timeSlot, onDialogClickListener)

        // then
        assertThat(viewModel.warningMessage.toString()).isEqualTo("Les avantages carte de 3 produits (soit 1,01 €) expireront avant votre créneau du Lundi 01/01 (17h-19h)")
    }

    @Test
    fun should_item_title_contain_brand() {
        // when
        viewModel = viewModelFactory.supplyLoyaltyBenefitExpirationViewModel(getShoppingCartItems(3, product = Data().domain.product.copy(brand = "Nintendo", label = "Switch")), 1.01, timeSlot, onDialogClickListener)

        // then
        assertThat(viewModel.itemsViewModel.first().productTitle.toString()).isEqualTo("Nintendo - Switch")
    }

    @Test
    fun should_item_title_not_contain_brand() {
        // when
        viewModel = viewModelFactory.supplyLoyaltyBenefitExpirationViewModel(getShoppingCartItems(3, product = Data().domain.product.copy(brand = "", label = "Switch")), 1.01, timeSlot, onDialogClickListener)

        // then
        assertThat(viewModel.itemsViewModel.first().productTitle.toString()).isEqualTo("Switch")
    }


    private fun getShoppingCartItems(size: Int, product: Product = Data().domain.product): List<ShoppingCart.Item> =
            mutableListOf<ShoppingCart.Item>().apply {
                for (i in 1..size) add(ShoppingCart.Item(product, 1, product.isSubstitutable, true))
            }

    private val start = ZonedDateTime.now().withDayOfYear(1)
            .withYear(2018)
            .withHour(17)
            .withMinute(0)

    private val timeSlot = DeliveryMethod.TimeSlot(start = start,
                                                   end = start.plusHours(2),
                                                   id = 40058,
                                                   fees = 0.0,
                                                   type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                                   status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
                                                   freeShipping = true, rayonTimeSlots = emptyList())

    private val onDialogClickListener: OnDialogClickListener = object : OnDialogClickListener {
        override fun onConfirm(timeSlot: TimeSlot, items: List<Item>, isClosedRyaon: Boolean, accessMode: AccessMode?) {
        }


        override fun onCancel() {}
    }
}
