package com.intermarche.moninter.ui.checkout

import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.checkout.OrderPaymentRedirection
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.product.BenefitType.AMOUNT
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.delivery.Amount
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.domain.store.delivery.Fee.Type.LOCATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.PREPARATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.VOLUME
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.deepMock
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZonedDateTime
import java.util.Locale
import com.intermarche.moninter.ui.product.Data as ProductData

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class CheckoutViewModelTest {

    private lateinit var viewModel: CheckoutViewModel
    private val checkoutMethod = checkoutMethods(mapOf(Store.AccessMode.DRIVE to fullMock(),
                                                       Store.AccessMode.SHIPPING to fullMock(),
                                                       Store.AccessMode.DRIVE24 to fullMock(),
                                                       Store.AccessMode.PICKUP to fullMock()))
    private val product = ProductData().domain.product
    @Mock private lateinit var shoppingCartSummary: ShoppingCartSummary
    @Mock private lateinit var shoppingCart: ShoppingCart
    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var userAccount: Account
    @Mock private lateinit var checkoutRepository: CheckoutRepository
    @Mock private lateinit var couponRepository: CouponRepository

    private val stringResource = AndroidResources(RuntimeEnvironment.application)
    private val formModel = CheckoutViewModel.CheckoutFormModel(fullMock(), null, country = mock())

    private fun checkoutMethods(deliveryMethod: Map<Store.AccessMode, DeliveryMethod>) = DeliveryMethods(isDiscountActive = false,
                                                                                                         isLoyaltyActive = false,
                                                                                                         deliveryMethods = deliveryMethod)

    private val itemsWithCumbersome = listOf(Item(product = product.copy(ean13 = "1", isCumbersome = false), price = 10.0, quantityIncrementCount = 3),
                                             Item(product = product.copy(ean13 = "2", isCumbersome = true), price = 10.0, quantityIncrementCount = 2),
                                             Item(product = product.copy(ean13 = "3", isCumbersome = false), price = 10.0, quantityIncrementCount = 4))
    private val itemsWithoutCumbersome = listOf(Item(product = product.copy(ean13 = "1", isCumbersome = false), price = 10.0, quantityIncrementCount = 3),
                                                Item(product = product.copy(ean13 = "2", isCumbersome = false), price = 10.0, quantityIncrementCount = 2),
                                                Item(product = product.copy(ean13 = "3", isCumbersome = false), price = 10.0, quantityIncrementCount = 4))

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        given(userProfile.getAccount()).willAnswer { userAccount }
        viewModel = CheckoutViewModel(checkoutMethods = checkoutMethod,
                                      checkoutRepository = checkoutRepository,
                                      shoppingCartSummary = shoppingCartSummary,
                                      shoppingCart = shoppingCart,
                                      userProfile = userProfile,
                                      form = formModel,
                                      shouldResetCheckoutFlow = true,
                                      androidResources = stringResource,
                                      couponRepository = couponRepository)
    }

    @Test
    fun should_extract_cumbersome_items_from_list() {
        // given
        val expected = listOf(Item(product = product.copy(ean13 = "2", isCumbersome = true), price = 10.0, quantityIncrementCount = 2))
        //then
        Truth.assertThat(itemsWithCumbersome.extractCumbersome()).isEqualTo(expected)
    }

    @Test
    fun should_cumbersome_items_be_empty() {
        // given
        val expected = emptyList<Item>()
        //then
        Truth.assertThat(itemsWithoutCumbersome.extractCumbersome()).isEqualTo(expected)
    }

    @Test
    fun should_cumbersome_items_be_empty_when_list_empty() {
        // given
        val expected = emptyList<Item>()
        //then
        Truth.assertThat(emptyList<Item>().extractCumbersome()).isEqualTo(expected)
    }

    @Test
    fun should_init_cumbersome_items_from_cart_snapshot() {
        // given
        val cartSnapshot = FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                   items = itemsWithCumbersome,
                                                   totalLoyaltyCardBenefit = 1.01,
                                                   totalDiscount = 2.02)
        val viewModel = CheckoutViewModel(checkoutMethods = checkoutMethod.copy(cartSnapshot = cartSnapshot),
                                          checkoutRepository = checkoutRepository,
                                          shoppingCartSummary = shoppingCartSummary,
                                          shoppingCart = shoppingCart,
                                          userProfile = userProfile,
                                          form = formModel,
                                          shouldResetCheckoutFlow = true,
                                          androidResources = stringResource,
                                          couponRepository = couponRepository)
        val expected = listOf(Item(product = product.copy(ean13 = "2", isCumbersome = true), price = 10.0, quantityIncrementCount = 2))
        //then
        Truth.assertThat(viewModel.cumbersomeProducts).isEqualTo(expected)
    }

    @Test
    fun should_cumbersome_products_be_empty_when_no_cumbersome_in_cart() {
        // given
        val cartSnapshot = FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                   items = itemsWithoutCumbersome,
                                                   totalLoyaltyCardBenefit = 1.01,
                                                   totalDiscount = 2.02)
        val viewModel = CheckoutViewModel(checkoutMethods = checkoutMethod.copy(cartSnapshot = cartSnapshot),
                                          checkoutRepository = checkoutRepository,
                                          shoppingCartSummary = shoppingCartSummary,
                                          shoppingCart = shoppingCart,
                                          userProfile = userProfile,
                                          form = formModel,
                                          shouldResetCheckoutFlow = true,
                                          androidResources = stringResource,
                                          couponRepository = couponRepository)
        val expected = emptyList<Item>()
        //then
        Truth.assertThat(viewModel.cumbersomeProducts).isEqualTo(expected)
    }

    @Test
    fun should_cumbersome_products_be_empty_when_cart_empty() {
        // given
        val cartSnapshot = ShoppingCartSyncer.SynchronizedItems.Empty
        val viewModel = CheckoutViewModel(checkoutMethods = checkoutMethod.copy(cartSnapshot = cartSnapshot),
                                          checkoutRepository = checkoutRepository,
                                          shoppingCartSummary = shoppingCartSummary,
                                          shoppingCart = shoppingCart,
                                          userProfile = userProfile,
                                          form = formModel,
                                          shouldResetCheckoutFlow = true,
                                          androidResources = stringResource,
                                          couponRepository = couponRepository)
        val expected = emptyList<Item>()
        //then
        Truth.assertThat(viewModel.cumbersomeProducts).isEqualTo(expected)
    }

    @Test
    fun should_delete_cumbersome_items_trigger_product_deletion_from_cart() {
        // given
        val cartSnapshot = FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                   items = itemsWithCumbersome,
                                                   totalLoyaltyCardBenefit = 1.01,
                                                   totalDiscount = 2.02)
        val viewModel = CheckoutViewModel(checkoutMethods = checkoutMethod.copy(cartSnapshot = cartSnapshot),
                                          checkoutRepository = checkoutRepository,
                                          shoppingCartSummary = shoppingCartSummary,
                                          shoppingCart = shoppingCart,
                                          userProfile = userProfile,
                                          form = formModel,
                                          shouldResetCheckoutFlow = true,
                                          androidResources = stringResource,
                                          couponRepository = couponRepository)
        val expected = listOf(product.copy(ean13 = "2", isCumbersome = true))
        //when
        viewModel.deleteCumbersomeProducts()
        //then
        then(shoppingCart).should(once()).delete(expected, true)
    }

    @Test
    fun should_delete_cumbersome_items_do_nothing_when_no_cumbersome() {
        // given
        val cartSnapshot = FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                   items = itemsWithoutCumbersome,
                                                   totalLoyaltyCardBenefit = 1.01,
                                                   totalDiscount = 2.02)
        val viewModel = CheckoutViewModel(checkoutMethods = checkoutMethod.copy(cartSnapshot = cartSnapshot),
                                          checkoutRepository = checkoutRepository,
                                          shoppingCartSummary = shoppingCartSummary,
                                          shoppingCart = shoppingCart,
                                          userProfile = userProfile,
                                          form = formModel,
                                          shouldResetCheckoutFlow = true,
                                          androidResources = stringResource,
                                          couponRepository = couponRepository)
        //when
        viewModel.deleteCumbersomeProducts()
        //then
        then(shoppingCart).should(never()).delete(listOf(any()), any())
    }

    @Test
    fun should_delegate_product_count_to_cart_summary() {
        // given
        val viewModel = CheckoutViewModel(checkoutMethods = checkoutMethod,
                                          checkoutRepository = checkoutRepository,
                                          shoppingCartSummary = ShoppingCartSummary(32.0, 12),
                                          shoppingCart = shoppingCart,
                                          userProfile = userProfile,
                                          form = formModel,
                                          shouldResetCheckoutFlow = true,
                                          androidResources = stringResource,
                                          couponRepository = couponRepository)
        val expected = 12
        //then
        Truth.assertThat(viewModel.productCount).isEqualTo(expected)
    }

    @Test
    fun should_init_order_phone_number_with_user_cell_phone() {
        //given
        val phoneNumber = "0634127683"
        val viewModel = CheckoutViewModel(checkoutMethod,
                                          mock(), mock(), mock(), mock(),
                                          userProfile,
                                          CheckoutViewModel.CheckoutFormModel(driveStore = mock(), orderPhoneNumber = phoneNumber, country = mock()),
                                          true,
                                          stringResource)
        //then
        Truth.assertThat(viewModel.form.orderPhoneNumber).isEqualTo(phoneNumber)
    }


    @Test
    fun should_order_phone_number_be_null_if_no_user_cell_phone() {
        //given
        val viewModel = CheckoutViewModel(checkoutMethod,
                                          mock(), mock(), mock(), mock(),
                                          userProfile,
                                          CheckoutViewModel.CheckoutFormModel(driveStore = mock(), orderPhoneNumber = null, country = mock()),
                                          true,
                                          stringResource)
        //then
        Truth.assertThat(viewModel.form.orderPhoneNumber).isNull()
    }


    @Test
    fun should_delegate_delivery_methods_to_viewmodel() {
        //then
        Truth.assertThat(viewModel.deliveryMethods).isEqualTo(checkoutMethod.deliveryMethods)
    }

    @Test
    fun should_delegate_drive_delivery_method_to_viewmodel() {
        //then
        Truth.assertThat(viewModel.driveDeliveryMethod).isEqualTo(checkoutMethod.deliveryMethods[Store.AccessMode.DRIVE])
    }

    @Test
    fun should_delegate_pickup_delivery_method_to_viewmodel() {
        //then
        Truth.assertThat(viewModel.pickupDeliveryMethod).isEqualTo(checkoutMethod.deliveryMethods[Store.AccessMode.PICKUP])
    }

    @Test
    fun should_delegate_drive24_delivery_method_to_viewmodel() {
        //then
        Truth.assertThat(viewModel.drive24DeliveryMethod).isEqualTo(checkoutMethod.deliveryMethods[Store.AccessMode.DRIVE24])
    }

    @Test
    fun should_delegate_shipping_delivery_method_to_viewmodel() {
        //then
        Truth.assertThat(viewModel.shippingDeliveryMethod).isEqualTo(checkoutMethod.deliveryMethods[Store.AccessMode.SHIPPING])
    }

    @Test
    fun should_compute_drive_empty_state_to_true() {
        //given
        given(checkoutMethod.deliveryMethods[Store.AccessMode.DRIVE]!!.minAmount).willAnswer { 50.0 }
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, stringResource)
        //when
        val isEmptyState = viewModel.isDriveEmptyState
        //then
        Truth.assertThat(isEmptyState).isTrue()
    }

    @Test
    fun should_compute_drive_empty_state_to_false() {
        //given
        given(checkoutMethod.deliveryMethods[Store.AccessMode.DRIVE]!!.minAmount).willAnswer { 30.0 }
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, stringResource)
        //when
        val isEmptyState = viewModel.isDriveEmptyState
        //then
        Truth.assertThat(isEmptyState).isFalse()
    }

    @Test
    fun should_compute_drive_empty_state_to_true_when_no_drive_option() {
        //given
        val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.PICKUP to mock()))
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, stringResource)
        //when
        val isEmptyState = viewModel.isDriveEmptyState
        //then
        Truth.assertThat(isEmptyState).isTrue()
    }

    @Test
    fun should_compute_pickup_empty_state_to_true() {
        //given
        given(checkoutMethod.deliveryMethods[Store.AccessMode.PICKUP]!!.minAmount).willAnswer { 50.0 }
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, stringResource)
        //whenPickup
        val isEmptyState = viewModel.isPickupEmptyState
        //then
        Truth.assertThat(isEmptyState).isTrue()
    }

    @Test
    fun should_compute_pickup_empty_state_to_false() {
        //given
        given(checkoutMethod.deliveryMethods[Store.AccessMode.PICKUP]!!.minAmount).willAnswer { 30.0 }
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, stringResource)
        //when
        val isEmptyState = viewModel.isPickupEmptyState
        //then
        Truth.assertThat(isEmptyState).isFalse()
    }

    @Test
    fun should_compute_pickup_empty_state_to_true_when_no_pickup_option() {
        //given
        val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.DRIVE to mock()))
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, stringResource)
        //when
        val isEmptyState = viewModel.isPickupEmptyState
        //then
        Truth.assertThat(isEmptyState).isTrue()
    }

    @Test
    fun should_compute_drive24_empty_state_to_true() {
        //given
        given(checkoutMethod.deliveryMethods[Store.AccessMode.DRIVE24]!!.minAmount).willAnswer { 50.0 }
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, shoppingCart, userProfile, mock(), true, stringResource)
        //when
        val isEmptyState = viewModel.isDrive24EmptyState
        //then
        Truth.assertThat(isEmptyState).isTrue()
    }

    @Test
    fun should_compute_drive24_empty_state_to_false() {
        //given
        given(checkoutMethod.deliveryMethods[Store.AccessMode.DRIVE24]!!.minAmount).willAnswer { 30.0 }
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, stringResource)
        //when
        val isEmptyState = viewModel.isDrive24EmptyState
        //then
        Truth.assertThat(isEmptyState).isFalse()
    }

    @Test
    fun should_compute_drive24_empty_state_to_true_when_no_drive24_option() {
        //given
        val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.DRIVE to mock()))
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, stringResource)
        //when
        val isEmptyState = viewModel.isDrive24EmptyState
        //then
        Truth.assertThat(isEmptyState).isTrue()
    }

    @Test
    fun should_compute_shipping_empty_state_to_true() {
        //given
        given(checkoutMethod.deliveryMethods[Store.AccessMode.SHIPPING]!!.minAmount).willAnswer { 50.0 }
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, stringResource)
        //when
        val isEmptyState = viewModel.isShippingEmptyState
        //then
        Truth.assertThat(isEmptyState).isTrue()
    }

    @Test
    fun should_compute_shipping_empty_state_to_false() {
        //given
        given(checkoutMethod.deliveryMethods[Store.AccessMode.SHIPPING]!!.minAmount).willAnswer { 30.0 }
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, stringResource)
        //when
        val isEmptyState = viewModel.isShippingEmptyState
        //then
        Truth.assertThat(isEmptyState).isFalse()
    }

    @Test
    fun should_compute_shipping_empty_state_to_true_when_no_shipping_option() {
        //given
        val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.DRIVE to mock()))
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, stringResource)
        //when
        val isEmptyState = viewModel.isShippingEmptyState
        //then
        Truth.assertThat(isEmptyState).isTrue()
    }

    @Test
    fun should_observe_drive_store() {
        //given
        val driveStore = mock<Store>()
        given(userProfile.getDriveStore()).willAnswer { driveStore }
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
        val selectedSlot = mock<DeliveryMethod.TimeSlot>()
        val observer = TestObserver<TimeSlotInfo>()
        viewModel.observeSelectedSlot().subscribe(observer)
        //when
        viewModel.updateSlot(Store.AccessMode.PICKUP, selectedSlot)
        //then
        observer.assertValueCount(1)
        observer.assertValueAt(0) { it.timeSlot == selectedSlot }
        observer.assertNotComplete()
    }

    @Test
    fun should_update_picked_delivery_slot() {
        //given
        val selectedSlot = mock<DeliveryMethod.TimeSlot>()
        //when
        viewModel.updateSlot(Store.AccessMode.PICKUP, selectedSlot)
        //then
        Truth.assertThat(viewModel.form.pickedSlot!!.timeSlot).isEqualTo(selectedSlot)
    }

    @Test
    fun should_observe_last_picked_delivery_slot_before_subscription() {
        //given
        val selectedSlot1 = mock<DeliveryMethod.TimeSlot>()
        val selectedSlot2 = mock<DeliveryMethod.TimeSlot>()
        viewModel.updateSlot(Store.AccessMode.PICKUP, selectedSlot1)
        viewModel.updateSlot(Store.AccessMode.PICKUP, selectedSlot2)
        //when
        val observer = TestObserver<TimeSlotInfo>()
        viewModel.observeSelectedSlot().subscribe(observer)
        //then
        observer.assertValueCount(1)
        observer.assertValueAt(0) { it.timeSlot == selectedSlot2 }
        observer.assertNotComplete()
    }

    @Test
    fun should_wait_for_picked_delivery_slot() {
        //given
        val observer = TestObserver<TimeSlotInfo>()
        viewModel.observeSelectedSlot().subscribe(observer)
        //then
        observer.assertValueCount(0)
        observer.assertNotComplete()
    }

    @Test
    fun should_position_drive_if_present_at_0() {
        //given
        val deliveryMethod = viewModel.sortedAccessModeList[0]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(Store.AccessMode.DRIVE)
    }

    @Test
    fun should_position_pickup_if_present_at_1() {
        //given
        val deliveryMethod = viewModel.sortedAccessModeList[1]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(Store.AccessMode.PICKUP)
    }

    @Test
    fun should_position_drive24_if_present_at_2() {
        //given
        val deliveryMethod = viewModel.sortedAccessModeList[2]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(Store.AccessMode.DRIVE24)
    }

    @Test
    fun should_position_shipping_if_present_at_3() {
        //given
        val deliveryMethod = viewModel.sortedAccessModeList[3]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(Store.AccessMode.SHIPPING)
    }

    @Test
    fun should_validate_drive_delivery_method() {
        //given
        viewModel.updateSlot(Store.AccessMode.DRIVE, mock())
        viewModel.sortedAccessModeList.indexOf(Store.AccessMode.DRIVE)
        //when
        val validationResult = viewModel.validateDeliveryMethod(Store.AccessMode.DRIVE)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either.OK)
    }

    @Test
    fun should_validate_drive24_delivery_method() {
        //given
        viewModel.updateSlot(Store.AccessMode.DRIVE24, mock())
        //when
        val validationResult = viewModel.validateDeliveryMethod(Store.AccessMode.DRIVE24)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either.OK)
    }

    @Test
    fun should_validate_pickup_delivery_method() {
        //given
        viewModel.updateSlot(Store.AccessMode.PICKUP, mock())
        //when
        val validationResult = viewModel.validateDeliveryMethod(Store.AccessMode.PICKUP)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either.OK)
    }

    @Test
    fun should_validate_shipping_delivery_method() {
        //given
        viewModel.updateShippingAddress(mock())
        viewModel.updateSlot(Store.AccessMode.SHIPPING, mock())
        //when
        val validationResult = viewModel.validateDeliveryMethod(Store.AccessMode.SHIPPING)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either.OK)
    }

    @Test
    fun should_fail_shipping_validation_when_no_address() {
        //given
        viewModel.updateSlot(Store.AccessMode.SHIPPING, mock())
        //when
        val validationResult = viewModel.validateDeliveryMethod(Store.AccessMode.SHIPPING)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_address))
    }

    @Test
    fun should_fail_shipping_validation_when_no_slot() {
        //given
        viewModel.updateShippingAddress(mock())
        //when
        val validationResult = viewModel.validateDeliveryMethod(Store.AccessMode.SHIPPING)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_fail_shipping_validation_when_slot_and_address_missing() {
        //when
        val validationResult = viewModel.validateDeliveryMethod(Store.AccessMode.SHIPPING)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_address_and_slot))
    }

    @Test
    fun should_fail_drive_validation_when_slot_missing() {
        //when
        val validationResult = viewModel.validateDeliveryMethod(Store.AccessMode.DRIVE)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_fail_pickup_validation_when_slot_missing() {
        //when
        val validationResult = viewModel.validateDeliveryMethod(Store.AccessMode.PICKUP)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_fail_drive24_validation_when_slot_missing() {
        //when
        val validationResult = viewModel.validateDeliveryMethod(Store.AccessMode.DRIVE24)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_fail_drive_validation_when_slot_for_another_method() {
        //given
        viewModel.updateSlot(Store.AccessMode.DRIVE24, mock())
        //when
        val validationResult = viewModel.validateDeliveryMethod(Store.AccessMode.DRIVE)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_be_in_single_tab_mode() {
        //given
        val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.SHIPPING to mock()))
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), mock(), mock(), userProfile, mock(), true, stringResource)
        //when
        val isSingleMode = viewModel.isSingleMode
        //then
        Truth.assertThat(isSingleMode).isTrue()
    }

    @Test
    fun should_delivery_method_be_available() {
        //given
        val deliveryMethod = mock<DeliveryMethod>()
        given(deliveryMethod.minAmount).willAnswer { 30.0 }
        //when
        val isAvailable = deliveryMethod.isAvailable(45.0)
        //then
        Truth.assertThat(isAvailable).isTrue()
    }

    @Test
    fun should_delivery_method_not_be_available() {
        //given
        val deliveryMethod = mock<DeliveryMethod>()
        given(deliveryMethod.minAmount).willAnswer { 30.0 }
        //when
        val isAvailable = deliveryMethod.isAvailable(25.0)
        //then
        Truth.assertThat(isAvailable).isFalse()
    }

    @Test
    fun should_compute_min_amount_label() {
        //given
        val deliveryMethod = mock<DeliveryMethod>()
        given(deliveryMethod.minAmount).willAnswer { 30.0 }
        //when
        val priceLabel = deliveryMethod.minAmountLabel(Locale.FRANCE)
        //then
        Truth.assertThat(priceLabel).isEqualTo("30,00 €")
    }

    @Test
    fun should_accept_terminal_payment_option() {
        //given
        val form = CheckoutViewModel.CheckoutFormModel(driveStore = mock(),
                                                       orderPhoneNumber = null,
                                                       country = mock())
        val terminalPaymentOption = mock<DeliveryMethod.PaymentOption>()
        given(terminalPaymentOption.type).willAnswer { DeliveryMethod.PaymentOption.Type.TERMINAL }
        form.paymentMethod = UiPaymentOption("", terminalPaymentOption)
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), mock(), mock(), mock(), form, true, stringResource)
        //when
        val isValid = viewModel.validatePaymentOption()
        //then
        Truth.assertThat(isValid.value).isTrue()
    }

    @Test
    fun should_accept_online_payment_option() {
        //given
        val onlinePaymentOption = mock<DeliveryMethod.PaymentOption>()
        given(onlinePaymentOption.type).willAnswer { DeliveryMethod.PaymentOption.Type.ONLINE }
        viewModel.form.paymentMethod = UiPaymentOption("", onlinePaymentOption)
        //when
        val isValid = viewModel.validatePaymentOption()
        //then
        Truth.assertThat(isValid.value).isTrue()
    }

    @Test
    fun should_reject_null_payment_option() {
        //given
        viewModel.form.paymentMethod = null
        //when
        val isValid = viewModel.validatePaymentOption()
        //then
        Truth.assertThat(isValid.value).isFalse()
    }

    @Test
    fun should_init_total_payable_with_total_cart_amount() {
        //given
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, stringResource)

        //then
        Truth.assertThat(viewModel.totalPayable).isEqualTo(45.0)
    }

    @Test
    fun should_pick_delivery_method() {
        //given
        val selectedDeliveryMethod = mock<DeliveryMethod>()
        //when
        viewModel.updateDeliveryMethod(selectedDeliveryMethod)
        //then
        Truth.assertThat(viewModel.form.pickedDeliveryMethod).isEqualTo(selectedDeliveryMethod)
    }


    @Test
    fun should_picking_delivery_method_update_total_payable_with_fees() {
        //given
        val selectedDeliveryMethod = fullMock<DeliveryMethod>()
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, fullMock())
        viewModel.fees = listOf(Fee(PREPARATION, Amount(2.0, false)),
                                Fee(VOLUME, Amount(1.9, false)),
                                Fee(LOCATION, Amount(2.1, false)))
        //when
        viewModel.updateDeliveryMethod(selectedDeliveryMethod)
        //then
        Truth.assertThat(viewModel.totalPayable).isEqualTo(51.0)
    }

    @Test
    fun should_update_slot_calculate_fees() {
        //given
        val selectedDeliveryMethod = fullMock<DeliveryMethod>()
        val selectedTimeSlot = mock<DeliveryMethod.TimeSlot>()
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        given(selectedDeliveryMethod.volumeFees).willAnswer { 1.9 }
        given(selectedDeliveryMethod.locationFees).willAnswer { 2.1 }
        given(selectedTimeSlot.fees).willAnswer { 2.0 }
        given(selectedTimeSlot.freeShipping).willAnswer { false }
        val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.PICKUP to selectedDeliveryMethod))
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), true, fullMock())

        //when
        viewModel.updateSlot(Store.AccessMode.PICKUP, selectedTimeSlot)
        //then
        Truth.assertThat(viewModel.fees.size).isEqualTo(3)
        Truth.assertThat(viewModel.fees[0].type).isEqualTo(Fee.Type.PREPARATION)
        Truth.assertThat(viewModel.fees[0].amount.value).isEqualTo(2.0)
        Truth.assertThat(viewModel.fees[1].type).isEqualTo(Fee.Type.VOLUME)
        Truth.assertThat(viewModel.fees[1].amount.value).isEqualTo(1.9)
        Truth.assertThat(viewModel.fees[2].type).isEqualTo(Fee.Type.LOCATION)
        Truth.assertThat(viewModel.fees[2].amount.value).isEqualTo(2.1)
    }

    @Test
    fun should_create_order_summary_ui_model() {
        //given
        val formModel = deepMock<CheckoutViewModel.CheckoutFormModel>()
        val expected = UiOrderSummary("N°123",
                                      "45,00 €",
                                      "14 articles",
                                      "Jeudi 18/01 à 11:00",
                                      "Drive",
                                      R.drawable.ic_drive,
                                      "Intermarché Bastille",
                                      "33 rue du chemin pourpre, Paris",
                                      "Paiement à la borne")
        /**
         * Cart
         */
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        given(shoppingCartSummary.itemCount).willAnswer { 14 }
        /**
         * Slot
         */
        given(formModel.pickedSlot?.method).willAnswer { Store.AccessMode.DRIVE }
        given(formModel.pickedSlot?.timeSlot?.start).willAnswer { ZonedDateTime.of(LocalDateTime.of(2018, 1, 18, 11, 0), ZONE_ID_PARIS) }
        /**
         * Drive
         */
        given(formModel.driveStore.tradeNameLabel).willAnswer { "Intermarché Bastille" }
        given(formModel.driveStore.address.address).willAnswer { "33 rue du chemin pourpre" }
        given(formModel.driveStore.address.townLabel).willAnswer { "Paris" }
        /**
         * Payment
         */
        given(formModel.paymentMethod?.label).willAnswer { "Paiement à la borne" }

        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, formModel, true, stringResource)
        viewModel.orderRecap = OrderRecap("123")

        //then
        Truth.assertThat(viewModel.orderSummary(Locale.FRANCE)).isEqualTo(expected)
    }

    @Test
    fun should_create_payment_summary_ui_model() {
        //given
        val formModel = deepMock<CheckoutViewModel.CheckoutFormModel>()
        val expected = UiPaymentSummary(listOf())
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        given(formModel.pickedDeliveryMethod?.paymentsList).willAnswer { listOf<DeliveryMethod.PaymentOption>() }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), shoppingCartSummary, mock(), userProfile, formModel, true, stringResource)

        //then
        Truth.assertThat(viewModel.paymentSummary()).isEqualTo(expected)
    }

    @Test
    fun should_create_cart_footer_ui_model() {
        //given
        val expected = UiCartFooter("45,00 €", "12 articles")
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        given(shoppingCartSummary.itemCount).willAnswer { 12 }
        val viewModel = CheckoutViewModel(mock(), mock(), mock(), shoppingCartSummary, mock(), mock(), mock(), true, stringResource)

        //then
        Truth.assertThat(viewModel.cartFooter(Locale.FRANCE)).isEqualTo(expected)
    }

    @Test
    fun should_observe_placing_order() {
        //given
        val orderRecap = OrderRecap("1234")
        val pickedSlot = deepMock<TimeSlotInfo>()
        val paymentOption = deepMock<UiPaymentOption>()
        val deliveryMethod = mock<DeliveryMethod>()
        given(paymentOption.value.type).willAnswer { DeliveryMethod.PaymentOption.Type.TERMINAL }
        given(deliveryMethod.deliveryType).willAnswer { Store.AccessMode.DRIVE.value }
        given(pickedSlot.timeSlot.id).willAnswer { 1234 }
        given(viewModel.form.driveStore.id).willAnswer { "storeId" }
        viewModel.form.checkoutInstructions = "instructions"
        viewModel.form.orderPhoneOptin = true
        viewModel.form.orderPhoneNumber = "0712985212"
        viewModel.form.paymentMethod = paymentOption
        viewModel.form.pickedSlot = pickedSlot
        viewModel.form.pickedDeliveryMethod = deliveryMethod

        val orderExpected = OrderPlacement(storeId = "storeId",
                                           usedCreditNote = false,
                                           deliveryInstruction = "instructions",
                                           acceptsSubstitution = false,
                                           slotId = 1234,
                                           smsInfos = OrderPlacement.SmsInfos(optin = true, phoneNumber = "0712985212"),
                                           usingLoyalty = 0.0,
                                           discountCode = null,
                                           nif = null,
                                           deliveryMethod = DRIVE.value,
                                           orderTypeId = "COMMANDE",
                                           paymentType = DeliveryMethod.PaymentOption.Type.TERMINAL)

        given(checkoutRepository.placeOrder(orderExpected)).will {
            Single.create<OrderRecap> { emitter -> emitter.onSuccess(orderRecap) }
        }
        //when
        val observer = TestObserver<OrderRecap>()
        viewModel.observePlacingOrder().subscribe(observer)
        //then
        observer.assertComplete()
                .assertNoErrors()
    }

    @Test
    fun should_placing_order_update_order_recap() {
        //given
        val orderRecap = OrderRecap("1234")
        val pickedSlot = deepMock<TimeSlotInfo>()
        val paymentOption = deepMock<UiPaymentOption>()
        val deliveryMethod = mock<DeliveryMethod>()
        given(paymentOption.value.type).willAnswer { DeliveryMethod.PaymentOption.Type.TERMINAL }
        given(deliveryMethod.deliveryType).willAnswer { Store.AccessMode.DRIVE.value }
        given(pickedSlot.timeSlot.id).willAnswer { 1234 }
        given(viewModel.form.driveStore.id).willAnswer { "storeId" }
        viewModel.form.checkoutInstructions = "instructions"
        viewModel.form.orderPhoneOptin = true
        viewModel.form.orderPhoneNumber = "0712985212"
        viewModel.form.paymentMethod = paymentOption
        viewModel.form.pickedSlot = pickedSlot
        viewModel.form.pickedDeliveryMethod = deliveryMethod

        val orderExpected = OrderPlacement(storeId = "storeId",
                                           usedCreditNote = false,
                                           deliveryInstruction = "instructions",
                                           acceptsSubstitution = false,
                                           slotId = 1234,
                                           smsInfos = OrderPlacement.SmsInfos(optin = true, phoneNumber = "0712985212"),
                                           usingLoyalty = 0.0,
                                           discountCode = null,
                                           nif = null,
                                           deliveryMethod = DRIVE.value,
                                           orderTypeId = "COMMANDE",
                                           paymentType = DeliveryMethod.PaymentOption.Type.TERMINAL)

        given(checkoutRepository.placeOrder(orderExpected)).will {
            Single.create<OrderRecap> { emitter -> emitter.onSuccess(orderRecap) }
        }
        //when
        viewModel.observePlacingOrder().test()
        //then
        Truth.assertThat(viewModel.orderRecap).isEqualTo(orderRecap)
    }

    @Test
    fun should_fail_placing_order_propagate_exception() {
        //given
        given(viewModel.form.driveStore.id).willAnswer { "storeId" }
        viewModel.form.checkoutInstructions = "instructions"
        viewModel.form.orderPhoneOptin = true
        viewModel.form.orderPhoneNumber = "0712985212"
        viewModel.form.paymentMethod = fullMock()
        viewModel.form.pickedSlot = fullMock()
        viewModel.form.pickedDeliveryMethod = fullMock()

        given(checkoutRepository.placeOrder(any())).will {
            Single.create<OrderRecap> { emitter -> emitter.onError(Exception()) }
        }
        //when
        viewModel.observePlacingOrder().test()
                //then
                .assertNotComplete()
                .assertNoValues()
                .assertError(Exception::class.java)
    }

    @Test
    fun should_observe_placing_order_with_payment() {
        //given
        val orderPaymentRedirection = OrderPaymentRedirection("url")
        val pickedSlot = deepMock<TimeSlotInfo>()
        val paymentOption = deepMock<UiPaymentOption>()
        val deliveryMethod = mock<DeliveryMethod>()
        given(paymentOption.value.type).willAnswer { DeliveryMethod.PaymentOption.Type.ONLINE }
        given(deliveryMethod.deliveryType).willAnswer { Store.AccessMode.DRIVE.value }
        given(pickedSlot.timeSlot.id).willAnswer { 1234 }
        given(viewModel.form.driveStore.id).willAnswer { "storeId" }
        viewModel.form.checkoutInstructions = "instructions"
        viewModel.form.orderPhoneOptin = true
        viewModel.form.orderPhoneNumber = "0712985212"
        viewModel.form.paymentMethod = paymentOption
        viewModel.form.pickedSlot = pickedSlot
        viewModel.form.pickedDeliveryMethod = deliveryMethod
        viewModel.form.paymentCard = PaymentCard.CB

        val orderExpected = OrderPlacement(storeId = "storeId",
                                           usedCreditNote = false,
                                           deliveryInstruction = "instructions",
                                           acceptsSubstitution = false,
                                           slotId = 1234,
                                           smsInfos = OrderPlacement.SmsInfos(optin = true, phoneNumber = "0712985212"),
                                           usingLoyalty = 0.0,
                                           discountCode = null,
                                           nif = null,
                                           deliveryMethod = DRIVE.value,
                                           orderTypeId = "COMMANDE",
                                           paymentType = DeliveryMethod.PaymentOption.Type.ONLINE,
                                           paymentCard = PaymentCard.CB)

        given(checkoutRepository.placeOrderWithPayment(orderExpected)).will {
            Single.create<OrderPaymentRedirection> { emitter -> emitter.onSuccess(orderPaymentRedirection) }
        }
        //when
        val observer = TestObserver<OrderRecap>()
        viewModel.observePlacingOrderWithPayment().subscribe(observer)
        //then
        observer.assertComplete()
                .assertNoErrors()
    }

    @Test
    fun should_have_loyalty_expiration_date() {
        // given
        given(shoppingCart.getItems()).willReturn(listOf(Item(product = product.copy(benefits = listOf(amountLoyaltyCardBenefit)), price = 10.0, quantityIncrementCount = 1),
                                                         Item(product = product, price = 10.0, quantityIncrementCount = 1)))

        // when
        viewModel = CheckoutViewModel(checkoutMethod, checkoutRepository, couponRepository, shoppingCartSummary, shoppingCart, userProfile, formModel, false, stringResource)

        // then
        Truth.assertThat(viewModel.loyaltyBenefitExpirationDate).isNotNull()
    }

    @Test
    fun should_not_have_loyalty_expiration_date() {
        // given
        given(shoppingCart.getItems()).willReturn(listOf(Item(product = product.copy(benefits = emptyList()), price = 10.0, quantityIncrementCount = 1),
                                                         Item(product = product.copy(benefits = listOf(amountImmediateReduction.copy(expirationDate = ZonedDateTime.now()))), price = 10.0, quantityIncrementCount = 1)))

        // when
        viewModel = CheckoutViewModel(checkoutMethod, checkoutRepository, couponRepository, shoppingCartSummary, shoppingCart, userProfile, formModel, false, stringResource)

        // then
        Truth.assertThat(viewModel.loyaltyBenefitExpirationDate).isNull()
    }

    fun should_have_no_item_with_expiration() {
        // given
        given(shoppingCart.getItems()).willReturn(listOf(Item(product = product.copy(benefits = emptyList()), price = 10.0, quantityIncrementCount = 1),
                                                         Item(product = product.copy(benefits = listOf(amountLoyaltyCardBenefit.copy(expirationDate = ZonedDateTime.now().plusDays(2)))), price = 10.0, quantityIncrementCount = 1),
                                                         Item(product = product.copy(benefits = listOf(amountImmediateReduction.copy(expirationDate = ZonedDateTime.now()))), price = 10.0, quantityIncrementCount = 1)))

        // when
        viewModel = CheckoutViewModel(checkoutMethod, checkoutRepository, couponRepository, shoppingCartSummary, shoppingCart, userProfile, formModel, false, stringResource)

        // then
        Truth.assertThat(viewModel.loyaltyBenefitExpirationItemList(ZonedDateTime.now())).isEmpty()
    }

    @Test
    fun should_have_one_item_with_expiration() {
        // given
        given(shoppingCart.getItems()).willReturn(listOf(Item(product = product.copy(benefits = emptyList()), price = 10.0, quantityIncrementCount = 1),
                                                         Item(product = product.copy(benefits = listOf(amountLoyaltyCardBenefit.copy(expirationDate = ZonedDateTime.now().plusDays(2)))), price = 10.0, quantityIncrementCount = 1),
                                                         Item(product = product.copy(benefits = listOf(amountImmediateReduction.copy(expirationDate = ZonedDateTime.now()))), price = 10.0, quantityIncrementCount = 1),
                                                         Item(product = product.copy(benefits = listOf(amountLoyaltyCardBenefit.copy(expirationDate = ZonedDateTime.now().minusHours(2)))), price = 10.0, quantityIncrementCount = 1)))

        // when
        viewModel = CheckoutViewModel(checkoutMethod, checkoutRepository, couponRepository, shoppingCartSummary, shoppingCart, userProfile, formModel, false, stringResource)

        // then
        Truth.assertThat(viewModel.loyaltyBenefitExpirationItemList(ZonedDateTime.now())).isNotEmpty()
        Truth.assertThat(viewModel.loyaltyBenefitExpirationItemList(ZonedDateTime.now())).hasSize(1)
    }

    private val amountImmediateReduction = ImmediateReduction(AMOUNT, 2.5, 2.5, 3, ZonedDateTime.now())
    private val amountLoyaltyCardBenefit = LoyaltyCardBenefit(AMOUNT, 2.5, 2.5, 3, ZonedDateTime.now())

}
