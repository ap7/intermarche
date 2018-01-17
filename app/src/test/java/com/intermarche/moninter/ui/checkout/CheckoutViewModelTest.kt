package com.intermarche.moninter.ui.checkout

import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.checkout.Amount
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.checkout.Fee
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class CheckoutViewModelTest {

    private lateinit var viewModel: CheckoutViewModel
    private val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.DRIVE to fullMock<DeliveryMethod>(),
                                                              Store.AccessMode.SHIPPING to fullMock<DeliveryMethod>(),
                                                              Store.AccessMode.DRIVE24 to fullMock<DeliveryMethod>(),
                                                              Store.AccessMode.PICKUP to fullMock<DeliveryMethod>()))
    @Mock private lateinit var shoppingCartSummary: ShoppingCartSummary
    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var userAccount: Account

    private fun checkoutMethods(deliveryMethod: Map<Store.AccessMode, DeliveryMethod>) = CheckoutMethods(isDiscountActive = false,
                                                                                                         isLoyaltyActive = false,
                                                                                                         deliveryMethods = deliveryMethod)

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        given(userProfile.getAccount()).willAnswer { userAccount }
        viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, fullMock())
    }


    @Test
    fun should_init_order_phone_number_with_user_cell_phone() {
        //given
        val phoneNumber = "0634127683"
        given(userAccount.cellPhone).willAnswer { phoneNumber }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), userProfile, CheckoutViewModel.CheckoutFormModel(mock()), true, mock())
        //then
        Truth.assertThat(viewModel.form.orderPhoneNumber).isEqualTo(phoneNumber)
    }


    @Test
    fun should_order_phone_number_be_null_if_no_user_cell_phone() {
        //given
        given(userAccount.cellPhone).willAnswer { null }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), userProfile, CheckoutViewModel.CheckoutFormModel(mock()), true, mock())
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
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, mock())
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
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, mock())
        //when
        val isEmptyState = viewModel.isDriveEmptyState
        //then
        Truth.assertThat(isEmptyState).isFalse()
    }

    @Test
    fun should_compute_drive_empty_state_to_true_when_no_drive_option() {
        //given
        val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.PICKUP to mock<DeliveryMethod>()))
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, mock())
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
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, mock())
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
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, mock())
        //when
        val isEmptyState = viewModel.isPickupEmptyState
        //then
        Truth.assertThat(isEmptyState).isFalse()
    }

    @Test
    fun should_compute_pickup_empty_state_to_true_when_no_pickup_option() {
        //given
        val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.DRIVE to mock<DeliveryMethod>()))
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, mock())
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
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, mock())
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
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, mock())
        //when
        val isEmptyState = viewModel.isDrive24EmptyState
        //then
        Truth.assertThat(isEmptyState).isFalse()
    }

    @Test
    fun should_compute_drive24_empty_state_to_true_when_no_drive24_option() {
        //given
        val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.DRIVE to mock<DeliveryMethod>()))
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, mock())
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
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, mock())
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
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, mock())
        //when
        val isEmptyState = viewModel.isShippingEmptyState
        //then
        Truth.assertThat(isEmptyState).isFalse()
    }

    @Test
    fun should_compute_shipping_empty_state_to_true_when_no_shipping_option() {
        //given
        val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.DRIVE to mock<DeliveryMethod>()))
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, mock())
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
        val observer = TestObserver<CheckoutViewModel.TimeSlotInfo>()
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
        Truth.assertThat(viewModel.pickedSlot!!.timeSlot).isEqualTo(selectedSlot)
    }

    @Test
    fun should_observe_last_picked_delivery_slot_before_subscription() {
        //given
        val selectedSlot1 = mock<DeliveryMethod.TimeSlot>()
        val selectedSlot2 = mock<DeliveryMethod.TimeSlot>()
        viewModel.updateSlot(Store.AccessMode.PICKUP, selectedSlot1)
        viewModel.updateSlot(Store.AccessMode.PICKUP, selectedSlot2)
        //when
        val observer = TestObserver<CheckoutViewModel.TimeSlotInfo>()
        viewModel.observeSelectedSlot().subscribe(observer)
        //then
        observer.assertValueCount(1)
        observer.assertValueAt(0) { it.timeSlot == selectedSlot2 }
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
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), userProfile, mock(), true, mock())
        //when
        val deliveryMethod = viewModel.sortedAccessModeList[0]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(Store.AccessMode.DRIVE)
    }

    @Test
    fun should_position_pickup_if_present_at_1() {
        //given
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), userProfile, mock(), true, mock())
        //when
        val deliveryMethod = viewModel.sortedAccessModeList[1]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(Store.AccessMode.PICKUP)
    }

    @Test
    fun should_position_drive24_if_present_at_2() {
        //given
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), userProfile, mock(), true, mock())
        //when
        val deliveryMethod = viewModel.sortedAccessModeList[2]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(Store.AccessMode.DRIVE24)
    }

    @Test
    fun should_position_shipping_if_present_at_3() {
        //given
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), userProfile, mock(), true, mock())
        //when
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
        val validationResult = viewModel.validate(Store.AccessMode.DRIVE)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either.OK)
    }

    @Test
    fun should_validate_drive24_delivery_method() {
        //given
        viewModel.updateSlot(Store.AccessMode.DRIVE24, mock())
        //when
        val validationResult = viewModel.validate(Store.AccessMode.DRIVE24)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either.OK)
    }

    @Test
    fun should_validate_pickup_delivery_method() {
        //given
        viewModel.updateSlot(Store.AccessMode.PICKUP, mock())
        //when
        val validationResult = viewModel.validate(Store.AccessMode.PICKUP)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either.OK)
    }

    @Test
    fun should_validate_shipping_delivery_method() {
        //given
        viewModel.updateShippingAddress(mock())
        viewModel.updateSlot(Store.AccessMode.SHIPPING, mock())
        //when
        val validationResult = viewModel.validate(Store.AccessMode.SHIPPING)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either.OK)
    }

    @Test
    fun should_fail_shipping_validation_when_no_address() {
        //given
        viewModel.updateSlot(Store.AccessMode.SHIPPING, mock())
        //when
        val validationResult = viewModel.validate(Store.AccessMode.SHIPPING)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_address))
    }

    @Test
    fun should_fail_shipping_validation_when_no_slot() {
        //given
        viewModel.updateShippingAddress(mock())
        //when
        val validationResult = viewModel.validate(Store.AccessMode.SHIPPING)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_fail_shipping_validation_when_slot_and_address_missing() {
        //when
        val validationResult = viewModel.validate(Store.AccessMode.SHIPPING)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_address_and_slot))
    }

    @Test
    fun should_fail_drive_validation_when_slot_missing() {
        //when
        val validationResult = viewModel.validate(Store.AccessMode.DRIVE)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_fail_pickup_validation_when_slot_missing() {
        //when
        val validationResult = viewModel.validate(Store.AccessMode.PICKUP)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_fail_drive24_validation_when_slot_missing() {
        //when
        val validationResult = viewModel.validate(Store.AccessMode.DRIVE24)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_fail_drive_validation_when_slot_for_another_method() {
        //given
        viewModel.updateSlot(Store.AccessMode.DRIVE24, mock())
        //when
        val validationResult = viewModel.validate(Store.AccessMode.DRIVE)
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_slot))
    }

    @Test
    fun should_be_in_single_tab_mode() {
        //given
        val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.SHIPPING to mock<DeliveryMethod>()))
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), userProfile, mock(), true, mock())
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
    fun should_init_total_payable_with_total_cart_amount() {
        //given
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, mock())

        //then
        Truth.assertThat(viewModel.totalPayable).isEqualTo(45.0)
    }

    @Test
    fun should_pick_delivery_method() {
        //given
        val selectedDeliveryMethod = mock<DeliveryMethod>()
        //when
        viewModel.pickDeliveryMethod(selectedDeliveryMethod)
        //then
        Truth.assertThat(viewModel.pickedDeliveryMethod).isEqualTo(selectedDeliveryMethod)
    }


    @Test
    fun should_picking_delivery_method_update_total_payable_with_fees() {
        //given
        val selectedDeliveryMethod = fullMock<DeliveryMethod>()
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, fullMock())
        viewModel.fees = listOf(Fee(Fee.Type.PREPARATION, Amount(2.0, false)),
                                Fee(Fee.Type.VOLUME, Amount(1.9, false)),
                                Fee(Fee.Type.LOCATION, Amount(2.1, false)))
        //when
        viewModel.pickDeliveryMethod(selectedDeliveryMethod)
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
        val viewModel = CheckoutViewModel(checkoutMethod, shoppingCartSummary, userProfile, mock(), true, fullMock())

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
}