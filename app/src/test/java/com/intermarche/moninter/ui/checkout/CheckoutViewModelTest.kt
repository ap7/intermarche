package com.intermarche.moninter.ui.checkout

import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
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
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.ui.checkout.shipping.Data.address
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.deepMock
import com.intermarche.moninter.utils.eq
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
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZonedDateTime
import java.util.Locale
import com.intermarche.moninter.ui.product.Data as ProductData
import com.intermarche.moninter.ui.store.delivery.Data as DeliveryMethodsData


@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class CheckoutViewModelTest {

    private lateinit var viewModel: CheckoutViewModel
    private val driveMock = fullMock<DeliveryMethod>()
    private val drive24Mock = fullMock<DeliveryMethod>()
    private val shippingMock = fullMock<DeliveryMethod>()
    private val pickupMock = fullMock<DeliveryMethod>()
    private val checkoutMethod = checkoutMethods(mapOf(Store.AccessMode.DRIVE to driveMock,
                                                       Store.AccessMode.SHIPPING to shippingMock,
                                                       Store.AccessMode.DRIVE24 to drive24Mock,
                                                       Store.AccessMode.PICKUP to pickupMock))

    val productData = ProductData()
    private val product = productData.domain.product
    private val itemsWithCumbersome = productData.domain.itemsWithCumbersome
    private val itemsWithoutCumbersome = productData.domain.itemsWithoutCumbersome

    private val deliveryMethodsData = DeliveryMethodsData().domain
    @Mock private lateinit var shoppingCartSummary: ShoppingCartSummary
    @Mock private lateinit var shoppingCart: ShoppingCart
    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var userAccount: Account
    @Mock private lateinit var checkoutRepository: CheckoutRepository
    @Mock private lateinit var couponRepository: CouponRepository
    @Mock private lateinit var upsertShippingAddressInteractor: UpsertShippingAddressInteractor
    @Mock private lateinit var storeRepository: StoreRepository
    @Mock private lateinit var storesManager: UserStoresManager

    private val stringResource = AndroidResources(RuntimeEnvironment.application)
    private val formModel = CheckoutViewModel.CheckoutFormModel(null, country = mock())

    private fun checkoutMethods(deliveryMethod: Map<Store.AccessMode, DeliveryMethod>) = DeliveryMethods(isDiscountActive = false,
                                                                                                         isLoyaltyActive = false,
                                                                                                         deliveryMethods = deliveryMethod)

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        given(userProfile.getAccount()).willAnswer { userAccount }
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        viewModel = CheckoutViewModel(checkoutMethods = checkoutMethod,
                                      checkoutRepository = checkoutRepository,
                                      couponRepository = couponRepository,
                                      storeRepository = storeRepository,
                                      shoppingCartSummary = shoppingCartSummary,
                                      shoppingCart = shoppingCart,
                                      userProfile = userProfile,
                                      form = formModel,
                                      shouldResetCheckoutFlow = true,
                                      androidResources = stringResource,
                                      storesManager = storesManager,
                                      upsertShippingAddressInteractor = upsertShippingAddressInteractor)
    }

    @Test
    fun should_extract_cumbersome_items_from_list() {
        // given
        val expected = listOf(Item(product = product.copy(ean13 = "2", isCumbersome = true), price = 10.0, quantityIncrementCount = 2, acceptsSubstitution = product.isSubstitutable))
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
                                          couponRepository = couponRepository,
                                          storeRepository = storeRepository,
                                          shoppingCartSummary = shoppingCartSummary,
                                          shoppingCart = shoppingCart,
                                          userProfile = userProfile,
                                          form = formModel,
                                          shouldResetCheckoutFlow = true,
                                          androidResources = stringResource,
                                          storesManager = storesManager,
                                          upsertShippingAddressInteractor = upsertShippingAddressInteractor)
        val expected = listOf(Item(product = product.copy(ean13 = "2", isCumbersome = true), price = 10.0, quantityIncrementCount = 2, acceptsSubstitution = product.isSubstitutable))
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
                                          couponRepository = couponRepository,
                                          storeRepository = storeRepository,
                                          shoppingCartSummary = shoppingCartSummary,
                                          shoppingCart = shoppingCart,
                                          userProfile = userProfile,
                                          form = formModel,
                                          shouldResetCheckoutFlow = true,
                                          storesManager = storesManager,
                                          androidResources = stringResource,
                                          upsertShippingAddressInteractor = upsertShippingAddressInteractor)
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
                                          couponRepository = couponRepository,
                                          storeRepository = storeRepository,
                                          shoppingCartSummary = shoppingCartSummary,
                                          shoppingCart = shoppingCart,
                                          userProfile = userProfile,
                                          form = formModel,
                                          shouldResetCheckoutFlow = true,
                                          storesManager = storesManager,
                                          androidResources = stringResource,
                                          upsertShippingAddressInteractor = upsertShippingAddressInteractor)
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
                                          couponRepository = couponRepository,
                                          storeRepository = storeRepository,
                                          shoppingCartSummary = shoppingCartSummary,
                                          storesManager = storesManager,
                                          shoppingCart = shoppingCart,
                                          userProfile = userProfile,
                                          form = formModel,
                                          shouldResetCheckoutFlow = true,
                                          androidResources = stringResource,
                                          upsertShippingAddressInteractor = upsertShippingAddressInteractor)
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
                                          couponRepository = couponRepository,
                                          storeRepository = storeRepository,
                                          shoppingCartSummary = shoppingCartSummary,
                                          shoppingCart = shoppingCart,
                                          userProfile = userProfile,
                                          form = formModel,
                                          shouldResetCheckoutFlow = true,
                                          storesManager = storesManager,
                                          androidResources = stringResource,
                                          upsertShippingAddressInteractor = upsertShippingAddressInteractor)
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
                                          couponRepository = couponRepository,
                                          storeRepository = storeRepository,
                                          shoppingCartSummary = ShoppingCartSummary(32.0, 12),
                                          shoppingCart = shoppingCart,
                                          userProfile = userProfile,
                                          form = formModel,
                                          shouldResetCheckoutFlow = true,
                                          storesManager = storesManager,
                                          androidResources = stringResource,
                                          upsertShippingAddressInteractor = upsertShippingAddressInteractor)
        val expected = 12
        //then
        Truth.assertThat(viewModel.productCount).isEqualTo(expected)
    }

    @Test
    fun should_init_order_phone_number_with_user_cell_phone() {
        //given
        val phoneNumber = "0634127683"
        val viewModel = CheckoutViewModel(checkoutMethod,
                                          mock(), mock(), mock(), mock(), mock(), mock(),
                                          userProfile,
                                          CheckoutViewModel.CheckoutFormModel(orderPhoneNumber = phoneNumber, country = mock()),
                                          storesManager,
                                          true,
                                          stringResource
        )
        //then
        Truth.assertThat(viewModel.form.orderPhoneNumber).isEqualTo(phoneNumber)
    }

    @Test
    fun should_order_phone_number_be_null_if_no_user_cell_phone() {
        //given
        val viewModel = CheckoutViewModel(checkoutMethod,
                                          mock(), mock(), mock(), mock(), mock(), mock(),
                                          userProfile,
                                          CheckoutViewModel.CheckoutFormModel(orderPhoneNumber = null, country = mock()),
                                          storesManager,
                                          true,
                                          stringResource
        )
        //then
        Truth.assertThat(viewModel.form.orderPhoneNumber).isNull()
    }

    @Test
    fun should_observe_drive_store() {
        //given
        val observer = TestObserver<Store>()
        //when
        viewModel.observeDriveStore().subscribe(observer)
        //then
        observer.assertValueCount(1)
        observer.assertValueAt(0) { it == store }
        observer.assertComplete()
    }

    @Test
    fun should_picking_slot_update_total_payable_with_fees() {
        //given
        val selectedSlot = mock<DeliveryMethod.TimeSlot>()
        given(selectedSlot.fees).willReturn(2.0)
        val method = deliveryMethodsData.drive24Option.copy(locationFees = 2.1, volumeFees = 1.9)
        val cartSummary = ShoppingCartSummary(45.0, 12)
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), mock(), mock(), cartSummary, mock(), userProfile, mock(), storesManager, true, fullMock())
        //when
        viewModel.updateSlot(method, selectedSlot)
        //then
        Truth.assertThat(viewModel.totalPayable).isEqualTo(51.0)
    }

    @Test
    fun should_update_picked_delivery_slot() {
        //given
        val selectedSlot = mock<DeliveryMethod.TimeSlot>()
        //when
        viewModel.updateSlot(driveMock, selectedSlot)
        //then
        Truth.assertThat(viewModel.form.pickedSlot!!.timeSlot).isEqualTo(selectedSlot)
    }

    @Test
    fun should_pick_delivery_method() {
        //given
        val selectedSlot = mock<DeliveryMethod.TimeSlot>()
        val expected = driveMock
        //when
        viewModel.updateSlot(expected, selectedSlot)
        //then
        Truth.assertThat(viewModel.form.pickedDeliveryMethod).isEqualTo(expected)
    }

    @Test
    fun should_position_drive_if_present_at_0() {
        //given
        val deliveryMethod = viewModel.sortedDeliveryMethodList[0]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(driveMock)
    }

    @Test
    fun should_position_pickup_if_present_at_1() {
        //given
        val deliveryMethod = viewModel.sortedDeliveryMethodList[1]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(pickupMock)
    }

    @Test
    fun should_position_drive24_if_present_at_2() {
        //given
        val deliveryMethod = viewModel.sortedDeliveryMethodList[2]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(drive24Mock)
    }

    @Test
    fun should_position_shipping_if_present_at_3() {
        //given
        val deliveryMethod = viewModel.sortedDeliveryMethodList[3]
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(shippingMock)
    }

    @Test
    fun should_validate_shipping_delivery_method() {
        //given
        given(shippingMock.accessMode).willReturn(SHIPPING)
        given(storeRepository.storeTimeSlots(eq(store.id))).willReturn(Single.just(DeliveryMethods(true, true, emptyMap())))
        viewModel.updateLocalShippingAddress(mock())
        viewModel.updateSlot(shippingMock, mock())
        //when
        val validationResult = viewModel.validateDeliveryMethod()
        //then
        Truth.assertThat(validationResult).isEqualTo(Either.OK)
    }

    @Test
    fun should_fail_shipping_validation_when_no_address() {
        //given
        given(shippingMock.accessMode).willReturn(SHIPPING)
        viewModel.updateSlot(shippingMock, mock())
        //when
        val validationResult = viewModel.validateDeliveryMethod()
        //then
        Truth.assertThat(validationResult).isEqualTo(Either(false, R.string.delivery_fragment_validation_err_address))
    }

    @Test
    fun should_be_in_single_tab_mode() {
        //given
        val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.SHIPPING to mock()))
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), mock(), mock(), mock(), mock(), userProfile, mock(), storesManager, true, stringResource)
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
        val form = CheckoutViewModel.CheckoutFormModel(orderPhoneNumber = null,
                                                       country = mock())
        val terminalPaymentOption = mock<DeliveryMethod.PaymentOption>()
        given(terminalPaymentOption.type).willAnswer { DeliveryMethod.PaymentOption.Type.TERMINAL }
        form.paymentMethod = UiPaymentOption("", terminalPaymentOption)
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), mock(), mock(), mock(), mock(), mock(), form, storesManager, true, stringResource)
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
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), storesManager, true, stringResource)

        //then
        Truth.assertThat(viewModel.totalPayable).isEqualTo(45.0)
    }


    @Test
    fun should_update_slot_calculate_fees() {
        //given
        val selectedDeliveryMethod = driveMock
        val selectedTimeSlot = mock<DeliveryMethod.TimeSlot>()
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        given(selectedDeliveryMethod.volumeFees).willAnswer { 1.9 }
        given(selectedDeliveryMethod.locationFees).willAnswer { 2.1 }
        given(selectedTimeSlot.fees).willAnswer { 2.0 }
        given(selectedTimeSlot.freeShipping).willAnswer { false }
        val checkoutMethod = checkoutMethods(mutableMapOf(Store.AccessMode.PICKUP to selectedDeliveryMethod))
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), mock(), mock(), shoppingCartSummary, mock(), userProfile, mock(), storesManager, true, fullMock())

        //when
        viewModel.updateSlot(selectedDeliveryMethod, selectedTimeSlot)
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
        val myStore = store.copy(
                tradeNameLabel = "Intermarché Bastille",
                address = store.address.copy(
                        address = "33 rue du chemin pourpre",
                        townLabel = "Paris",
                        postCode = null
                )
        )
        val expected = UiOrderSummary("N°123",
                                      "45,00 €",
                                      "14 articles",
                                      "Jeudi 18/01 à 11:00",
                                      "Drive",
                                      R.drawable.ic_drive,
                                      "Intermarché Bastille",
                                      "33 rue du chemin pourpre, Paris",
                                      "Paiement à la borne",
                                      myStore)
        /*
         * Store
         */
        given(storesManager.getStoreOrError()).willReturn(Single.just(myStore))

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
         * Payment
         */
        given(formModel.paymentMethod?.label).willAnswer { "Paiement à la borne" }

        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), mock(), mock(), shoppingCartSummary, mock(), userProfile, formModel, storesManager, true, stringResource)
        viewModel.orderRecap = OrderRecap("123")

        //then
        viewModel.orderSummary(Locale.FRANCE).test()
                .assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it == expected }
    }

    @Test
    fun should_create_payment_summary_ui_model() {
        //given
        val formModel = deepMock<CheckoutViewModel.CheckoutFormModel>()
        val expected = UiPaymentSummary(listOf())
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        given(formModel.pickedDeliveryMethod?.paymentsList).willAnswer { listOf<DeliveryMethod.PaymentOption>() }
        val viewModel = CheckoutViewModel(checkoutMethod, mock(), mock(), mock(), mock(), shoppingCartSummary, mock(), userProfile, formModel, storesManager, true, stringResource)

        //then
        Truth.assertThat(viewModel.paymentSummary()).isEqualTo(expected)
    }

    @Test
    fun should_create_cart_footer_ui_model() {
        //given
        val expected = UiCartFooter("45,00 €", "12 articles")
        given(shoppingCartSummary.price).willAnswer { 45.0 }
        given(shoppingCartSummary.itemCount).willAnswer { 12 }
        val viewModel = CheckoutViewModel(mock(), mock(), mock(), mock(), mock(), shoppingCartSummary, mock(), mock(), mock(), storesManager, true, stringResource)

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
        viewModel.form.orderPhoneOptin = true
        viewModel.form.orderPhoneNumber = "0712985212"
        viewModel.form.paymentMethod = paymentOption
        viewModel.form.pickedSlot = pickedSlot
        viewModel.form.pickedDeliveryMethod = deliveryMethod

        val orderExpected = OrderPlacement(storeId = store.id,
                                           useCoupons = false,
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
        viewModel.form.orderPhoneOptin = true
        viewModel.form.orderPhoneNumber = "0712985212"
        viewModel.form.paymentMethod = paymentOption
        viewModel.form.pickedSlot = pickedSlot
        viewModel.form.pickedDeliveryMethod = deliveryMethod

        val orderExpected = OrderPlacement(storeId = store.id,
                                           useCoupons = false,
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
        viewModel.form.orderPhoneOptin = true
        viewModel.form.orderPhoneNumber = "0712985212"
        viewModel.form.paymentMethod = paymentOption
        viewModel.form.pickedSlot = pickedSlot
        viewModel.form.pickedDeliveryMethod = deliveryMethod
        viewModel.form.paymentCard = PaymentCard.CB

        val orderExpected = OrderPlacement(storeId = store.id,
                                           useCoupons = false,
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
        given(shoppingCart.getItems()).willReturn(listOf(Item(product = product.copy(benefits = listOf(amountLoyaltyCardBenefit)), price = 10.0, quantityIncrementCount = 1, acceptsSubstitution = product.isSubstitutable),
                                                         Item(product = product, price = 10.0, quantityIncrementCount = 1, acceptsSubstitution = product.isSubstitutable)))

        // when
        viewModel = CheckoutViewModel(checkoutMethod,
                                      checkoutRepository,
                                      couponRepository,
                                      upsertShippingAddressInteractor,
                                      storeRepository,
                                      shoppingCartSummary,
                                      shoppingCart,
                                      userProfile,
                                      formModel,
                                      storesManager,
                                      false,
                                      stringResource)

        // then
        Truth.assertThat(viewModel.loyaltyBenefitExpirationDate).isNotNull()
    }

    @Test
    fun should_not_have_loyalty_expiration_date() {
        // given
        given(shoppingCart.getItems()).willReturn(listOf(Item(product = product.copy(benefits = emptyList()), price = 10.0, quantityIncrementCount = 1, acceptsSubstitution = product.isSubstitutable),
                                                         Item(product = product.copy(benefits = listOf(amountImmediateReduction.copy(expirationDate = ZonedDateTime.now()))), price = 10.0, quantityIncrementCount = 1, acceptsSubstitution = product.isSubstitutable)))

        // when
        viewModel = CheckoutViewModel(checkoutMethod,
                                      checkoutRepository,
                                      couponRepository,
                                      upsertShippingAddressInteractor,
                                      storeRepository,
                                      shoppingCartSummary,
                                      shoppingCart,
                                      userProfile,
                                      formModel,
                                      storesManager,
                                      false,
                                      stringResource)

        // then
        Truth.assertThat(viewModel.loyaltyBenefitExpirationDate).isNull()
    }

    @Test
    fun should_have_no_item_with_expiration() {
        // given
        given(shoppingCart.getItems()).willReturn(listOf(Item(product = product.copy(benefits = emptyList()), price = 10.0, quantityIncrementCount = 1, acceptsSubstitution = product.isSubstitutable),
                                                         Item(product = product.copy(benefits = listOf(amountLoyaltyCardBenefit.copy(expirationDate = ZonedDateTime.now().plusDays(2)))), price = 10.0, quantityIncrementCount = 1, acceptsSubstitution = product.isSubstitutable),
                                                         Item(product = product.copy(benefits = listOf(amountImmediateReduction.copy(expirationDate = ZonedDateTime.now()))), price = 10.0, quantityIncrementCount = 1, acceptsSubstitution = product.isSubstitutable)))

        // when
        viewModel = CheckoutViewModel(checkoutMethod,
                                      checkoutRepository,
                                      couponRepository,
                                      upsertShippingAddressInteractor,
                                      storeRepository,
                                      shoppingCartSummary,
                                      shoppingCart,
                                      userProfile,
                                      formModel,
                                      storesManager,
                                      false,
                                      stringResource)

        // then
        Truth.assertThat(viewModel.loyaltyBenefitExpirationItemList(ZonedDateTime.now())).isEmpty()
    }

    @Test// TODO this test was not annotated, so it was not played. Find out why !
    fun should_have_one_item_with_expiration() {
        // given
        given(shoppingCart.getItems()).willReturn(listOf(Item(product = product.copy(benefits = emptyList()), price = 10.0, quantityIncrementCount = 1, acceptsSubstitution = product.isSubstitutable),
                                                         Item(product = product.copy(benefits = listOf(amountLoyaltyCardBenefit.copy(expirationDate = ZonedDateTime.now().plusDays(2)))), price = 10.0, quantityIncrementCount = 1, acceptsSubstitution = product.isSubstitutable),
                                                         Item(product = product.copy(benefits = listOf(amountImmediateReduction.copy(expirationDate = ZonedDateTime.now()))), price = 10.0, quantityIncrementCount = 1, acceptsSubstitution = product.isSubstitutable),
                                                         Item(product = product.copy(benefits = listOf(amountLoyaltyCardBenefit.copy(expirationDate = ZonedDateTime.now().minusHours(2)))), price = 10.0, quantityIncrementCount = 1, acceptsSubstitution = product.isSubstitutable)))

        // when
        viewModel = CheckoutViewModel(checkoutMethod,
                                      checkoutRepository,
                                      couponRepository,
                                      upsertShippingAddressInteractor,
                                      storeRepository,
                                      shoppingCartSummary,
                                      shoppingCart,
                                      userProfile,
                                      formModel,
                                      storesManager,
                                      false,
                                      stringResource)

        // then
        Truth.assertThat(viewModel.loyaltyBenefitExpirationItemList(ZonedDateTime.now())).isNotEmpty()
        Truth.assertThat(viewModel.loyaltyBenefitExpirationItemList(ZonedDateTime.now())).hasSize(1)
    }


    @Test
    fun should_refresh_slots_when_delivery_address_changed() {
        // Given
        val deliveryMethod = fullMock<DeliveryMethod>().apply {
            given(accessMode).willReturn(SHIPPING)
        }
        given(storeRepository.storeTimeSlots(eq(store.id))).willReturn(Single.just(DeliveryMethods(true, true, mapOf(
                AccessMode.SHIPPING to deliveryMethod
        ))))

        // When
        viewModel.updateLocalShippingAddress(address.copy(id = 3455987))

        // Then
        val sortedDeliveryMethodList = viewModel.sortedDeliveryMethodList
        assertThat(sortedDeliveryMethodList).hasSize(1)
        assertThat(sortedDeliveryMethodList[0]).isSameAs(deliveryMethod)
    }

    @Test
    fun should_not_refresh_slots_when_delivery_address_did_not_change() {
        val deliveryMethod = fullMock<DeliveryMethod>().apply {
            given(accessMode).willReturn(SHIPPING)
        }
        given(storeRepository.storeTimeSlots(eq(store.id))).willReturn(
                Single.just(DeliveryMethods(true, true, mapOf(
                        AccessMode.SHIPPING to deliveryMethod
                ))),
                Single.error(RuntimeException("Should not invoke twice..."))
        )

        // When
        viewModel.updateLocalShippingAddress(address.copy(id = 17))
        viewModel.updateLocalShippingAddress(address.copy(id = 17))

        // Then
        val sortedDeliveryMethodList = viewModel.sortedDeliveryMethodList
        assertThat(sortedDeliveryMethodList).hasSize(1)
        verify(storeRepository, once()).storeTimeSlots(any())
    }

    @Test
    fun should_fail_silently_when_delivery_address_changed_and_network_error_occurred() {
        // Given
        given(storeRepository.storeTimeSlots(eq(store.id))).willReturn(Single.error(RuntimeException("Test error")))

        // When
        viewModel.updateLocalShippingAddress(address.copy(id = 3455987))

        // Then
        val sortedDeliveryMethodList = viewModel.sortedDeliveryMethodList
        assertThat(sortedDeliveryMethodList).hasSize(4) // the list that was defined at object initialization did not change
    }

    @Test
    fun should_not_use_cashback() {
        // Given
        viewModel.cashbackAmount = 0.0

        // Assert
        assertThat(viewModel.useCashback).isFalse()
    }

    @Test
    fun should_use_cashback() {
        // Given
        viewModel.cashbackAmount = 1.2

        // Assert
        assertThat(viewModel.useCashback).isTrue()
    }

    private val amountImmediateReduction = ImmediateReduction(AMOUNT, 2.5, 2.5, 3, ZonedDateTime.now())
    private val amountLoyaltyCardBenefit = LoyaltyCardBenefit(AMOUNT, 2.5, 2.5, 3, ZonedDateTime.now())

}
