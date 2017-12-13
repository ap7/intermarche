package com.intermarche.moninter.ui.checkout

import com.google.common.truth.Truth
import com.google.gson.Gson
import com.intermarche.moninter.R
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
import com.intermarche.moninter.utils.Either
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
    private var checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.DRIVE to mock<DeliveryMethod>(),
                                                              Store.AccessMode.SHIPPING to mock<DeliveryMethod>(),
                                                              Store.AccessMode.DRIVE24 to mock<DeliveryMethod>(),
                                                              Store.AccessMode.PICKUP to mock<DeliveryMethod>()))
    private lateinit var shoppingCart: ShoppingCart
    private lateinit var localPreferences: IntermarcheLocalPreferences
    @Mock private lateinit var sharedPreferencesStorage: PreferencesStorage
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

    private fun checkoutMethods(deliveryMethod: Map<Store.AccessMode, DeliveryMethod>) = CheckoutMethods(isDiscountActive = false,
                                                                                                         isLoyaltyActive = false,
                                                                                                         deliveryMethods = deliveryMethod)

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
    fun should_delagate_delivery_methods_to_viewmodel() {
        //then
        Truth.assertThat(viewModel.deliveryMethods).isEqualTo(checkoutMethod.deliveryMethods)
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

    @Test
    fun should_position_drive_if_present_at_0() {
        //given
        val checkoutMethods = checkoutMethods(mutableMapOf(
                Store.AccessMode.SHIPPING to mock<DeliveryMethod>(),
                Store.AccessMode.DRIVE24 to mock<DeliveryMethod>(),
                Store.AccessMode.DRIVE to mock<DeliveryMethod>(),
                Store.AccessMode.PICKUP to mock<DeliveryMethod>()))
        val viewModel = CheckoutViewModel(checkoutMethods, mock(), mock(), mock(), true)
        //when
        val deliveryMethod = viewModel.sortedDeliveryMethodList[0]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(Store.AccessMode.DRIVE)
    }

    @Test
    fun should_position_pickup_if_present_at_1() {
        //given
        val checkoutMethods = checkoutMethods(mutableMapOf(
                Store.AccessMode.SHIPPING to mock<DeliveryMethod>(),
                Store.AccessMode.DRIVE to mock<DeliveryMethod>(),
                Store.AccessMode.DRIVE24 to mock<DeliveryMethod>(),
                Store.AccessMode.PICKUP to mock<DeliveryMethod>()))
        val viewModel = CheckoutViewModel(checkoutMethods, mock(), mock(), mock(), true)
        //when
        val deliveryMethod = viewModel.sortedDeliveryMethodList[1]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(Store.AccessMode.PICKUP)
    }

    @Test
    fun should_position_drive24_if_present_at_2() {
        //given
        val checkoutMethods = checkoutMethods(mutableMapOf(
                Store.AccessMode.SHIPPING to mock<DeliveryMethod>(),
                Store.AccessMode.DRIVE to mock<DeliveryMethod>(),
                Store.AccessMode.DRIVE24 to mock<DeliveryMethod>(),
                Store.AccessMode.PICKUP to mock<DeliveryMethod>()))
        val viewModel = CheckoutViewModel(checkoutMethods, mock(), mock(), mock(), true)
        //when
        val deliveryMethod = viewModel.sortedDeliveryMethodList[2]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(Store.AccessMode.DRIVE24)
    }

    @Test
    fun should_position_shipping_if_present_at_3() {
        //given
        val checkoutMethods = checkoutMethods(mutableMapOf(
                Store.AccessMode.SHIPPING to mock<DeliveryMethod>(),
                Store.AccessMode.DRIVE to mock<DeliveryMethod>(),
                Store.AccessMode.DRIVE24 to mock<DeliveryMethod>(),
                Store.AccessMode.PICKUP to mock<DeliveryMethod>()))
        val viewModel = CheckoutViewModel(checkoutMethods, mock(), mock(), mock(), true)
        //when
        val deliveryMethod = viewModel.sortedDeliveryMethodList[3]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(Store.AccessMode.SHIPPING)
    }

    @Test
    fun should_validate_drive_delivery_method() {
        //given
        viewModel.updateSlot(CheckoutViewModel.TimeSlotInfo(Store.AccessMode.DRIVE, mock()))
        viewModel.sortedDeliveryMethodList.indexOf(Store.AccessMode.DRIVE)
        //when
        val validationResult = viewModel.validate(viewModel.sortedDeliveryMethodList.indexOf(Store.AccessMode.DRIVE))
        //then
        Truth.assertThat(validationResult).isEqualTo(Either.OK)
    }

    @Test
    fun should_validate_drive24_delivery_method() {
        //given
        viewModel.updateSlot(CheckoutViewModel.TimeSlotInfo(Store.AccessMode.DRIVE24, mock()))
        //when
        val validationResult = viewModel.validate(viewModel.sortedDeliveryMethodList.indexOf(Store.AccessMode.DRIVE24))
        //then
        Truth.assertThat(validationResult).isEqualTo(Either.OK)
    }

    @Test
    fun should_validate_pickup_delivery_method() {
        //given
        viewModel.updateSlot(CheckoutViewModel.TimeSlotInfo(Store.AccessMode.PICKUP, mock()))
        //when
        val validationResult = viewModel.validate(viewModel.sortedDeliveryMethodList.indexOf(Store.AccessMode.PICKUP))
        //then
        Truth.assertThat(validationResult).isEqualTo(Either.OK)
    }

    @Test
    fun should_validate_shipping_delivery_method() {
        //given
        viewModel.updateShippingAddress(mock())
        viewModel.updateSlot(CheckoutViewModel.TimeSlotInfo(Store.AccessMode.SHIPPING, mock()))
        //when
        val validationResult = viewModel.validate(viewModel.sortedDeliveryMethodList.indexOf(Store.AccessMode.SHIPPING))
        //then
        Truth.assertThat(validationResult).isEqualTo(Either.OK)
    }

    @Test
    fun should_fail_shipping_validation_when_no_address() {
        //given
        viewModel.updateSlot(CheckoutViewModel.TimeSlotInfo(Store.AccessMode.SHIPPING, mock()))
        //when
        val validationResult = viewModel.validate(viewModel.sortedDeliveryMethodList.indexOf(Store.AccessMode.SHIPPING))
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_address))
    }

    @Test
    fun should_fail_shipping_validation_when_no_slot() {
        //given
        viewModel.updateShippingAddress(mock())
        //when
        val validationResult = viewModel.validate(viewModel.sortedDeliveryMethodList.indexOf(Store.AccessMode.SHIPPING))
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_fail_shipping_validation_when_slot_and_address_missing() {
        //when
        val validationResult = viewModel.validate(viewModel.sortedDeliveryMethodList.indexOf(Store.AccessMode.SHIPPING))
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_address_and_slot))
    }

    @Test
    fun should_fail_drive_validation_when_slot_missing() {
        //when
        val validationResult = viewModel.validate(viewModel.sortedDeliveryMethodList.indexOf(Store.AccessMode.DRIVE))
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_fail_pickup_validation_when_slot_missing() {
        //when
        val validationResult = viewModel.validate(viewModel.sortedDeliveryMethodList.indexOf(Store.AccessMode.PICKUP))
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_fail_drive24_validation_when_slot_missing() {
        //when
        val validationResult = viewModel.validate(viewModel.sortedDeliveryMethodList.indexOf(Store.AccessMode.DRIVE24))
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_fail_drive_validation_when_slot_for_another_method() {
        //given
        viewModel.updateSlot(CheckoutViewModel.TimeSlotInfo(Store.AccessMode.DRIVE24, mock()))
        //when
        val validationResult = viewModel.validate(viewModel.sortedDeliveryMethodList.indexOf(Store.AccessMode.DRIVE))
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_be_in_single_tab_mode() {
        //given
        val checkoutMethods = checkoutMethods(mutableMapOf(Store.AccessMode.SHIPPING to mock<DeliveryMethod>()))
        val viewModel = CheckoutViewModel(checkoutMethods, mock(), mock(), mock(), true)
        //when
        val isSingleMode = viewModel.isSingleMode()
        //then
        Truth.assertThat(isSingleMode).isTrue()
    }
}