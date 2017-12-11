package com.intermarche.moninter.ui.checkout

import com.google.common.truth.Truth
import com.google.gson.Gson
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.cart.MemoryShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.add
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import java.util.Currency
import java.util.Locale

@RunWith(MockitoJUnitRunner::class)
class CheckoutViewModelTest {

    private lateinit var viewModel: CheckoutViewModel
    @Mock private lateinit var checkoutMethod: CheckoutMethods
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var localPreferences: IntermarcheLocalPreferences
    @Mock lateinit var sharedPreferencesStorage: PreferencesStorage
    private val locale = Locale.FRANCE
    private val product = Product(ean13 = "3571492480009",
                                  volume = 130,
                                  brand = "labeyrie",
                                  label = "Saumon fumé BIO",
                                  conditioning = "La barquette de 4 tranches ",
                                  priceOrigin = null,
                                  price = 7.43,
                                  minQuantity = 1,
                                  maxQuantity = 99,
                                  stock = 500,
                                  quantityInterval = 1,
                                  measureUnit = "g",
                                  measureUnitCalculated = MeasureUnitCalculated(label = "€/Kilo",
                                                                                ratio = 1000,
                                                                                price = 57.15),
                                  type = PU,
                                  imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                                  stockFlag = false)

    @Before
    fun before() {
        shoppingCart = MemoryShoppingCart(listOf())
        localPreferences = IntermarcheLocalPreferences(sharedPreferencesStorage, Gson())
        viewModel = CheckoutViewModel(checkoutMethod, shoppingCart, localPreferences, Locale.FRANCE, true)
    }

    @Test
    fun should_observe_shopping_cart_and_stop() {
        shoppingCart.add(product)
        shoppingCart.add(product)

        val observer = TestObserver<Pair<String, Int>>()
        viewModel.observeShoppingCart().subscribe(observer)

        observer.assertValueCount(1)
        observer.assertValueAt(0) { (formattedPrice, count) ->
            formattedPrice == PriceFormatter.format(locale, Currency.getInstance("EUR"), 2 * product.price)
                    && count == 1
        }
        observer.assertComplete()
    }

    @Test
    fun should_get_delivery_methods() {
        //given
        val deliveryMethods = mock<Map<Store.AccessMode, DeliveryMethod>>()
        given(checkoutMethod.deliveryMethods).willAnswer { deliveryMethods }
        //then
        Truth.assertThat(viewModel.deliveryMethods).isEqualTo(deliveryMethods)
    }

    @Test
    fun should_observe_drive_store() {
        //given
        val store = mock<Store>()
        given(sharedPreferencesStorage.get(any())).willAnswer { Gson().toJson(store) }
        val driveStore = mock<Store>()
        val observer = TestObserver<Store>()
        //when
        viewModel.observeDriveStore().subscribe(observer)
        //then
        observer.assertValueCount(1)
        observer.assertValueAt(0) { it == driveStore }
        observer.assertComplete()
    }


    @Test
    fun should_observe_picked_delivery_slot() {
        //given
        val selectedSlotInfo = mock<CheckoutViewModel.TimeSlotInfo>()
        val observer = TestObserver<CheckoutViewModel.TimeSlotInfo>()
        viewModel.observeSelectedSlot().subscribe(observer)
        //when
        viewModel.updateSlot(selectedSlotInfo)
        //then
        observer.assertValueCount(1)
        observer.assertValueAt(0) { it == selectedSlotInfo }
        observer.assertNotComplete()
    }

    @Test
    fun should_observe_last_picked_delivery_slot_before_subscription() {
        //given
        val selectedSlotInfo1 = mock<CheckoutViewModel.TimeSlotInfo>()
        val selectedSlotInfo2 = mock<CheckoutViewModel.TimeSlotInfo>()
        viewModel.updateSlot(selectedSlotInfo1)
        viewModel.updateSlot(selectedSlotInfo2)
        //when
        val observer = TestObserver<CheckoutViewModel.TimeSlotInfo>()
        viewModel.observeSelectedSlot().subscribe(observer)
        //then
        observer.assertValueCount(1)
        observer.assertValueAt(0) { it == selectedSlotInfo2 }
        observer.assertNotComplete()
    }

    @Test
    fun should_wait_for_picked_delivery_slot() {
        //given
        val observer = TestObserver<CheckoutViewModel.TimeSlotInfo>()
        viewModel.observeSelectedSlot().subscribe(observer)
        //then
        observer.assertValueCount(0)
        observer.assertNotComplete()
    }
}