package com.intermarche.moninter.ui.checkout

import android.content.SharedPreferences
import android.os.Build
import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.data.order.PlaceOrderService
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.OrderPaymentRedirection
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.domain.checkout.PaymentUseCase
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.product.BenefitType.AMOUNT
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.shopAnimations.GetOrderRecapAnimationsInteractor
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationAction
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.URL
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImage
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.FOREGROUND
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.Amount
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.domain.store.delivery.Fee.Type.DELIVERY
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.ui.checkout.payment.PaymentDetailsViewModel
import com.intermarche.moninter.ui.checkout.shipping.Data.address
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.check
import com.intermarche.moninter.utils.deepMock
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.isNull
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
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class CheckoutViewModelTest {

    private lateinit var viewModel: CheckoutViewModel
    private val driveMock = fullMock<DeliveryMethod>()
    private val drive24Mock = fullMock<DeliveryMethod>()
    private val shippingMock = fullMock<DeliveryMethod>()
    private val pickupMock = fullMock<DeliveryMethod>()
    private val checkoutMethod = checkoutMethods(mapOf(AccessMode.DRIVE to driveMock,
                                                       AccessMode.SHIPPING to shippingMock,
                                                       AccessMode.DRIVE24 to drive24Mock,
                                                       AccessMode.PICKUP to pickupMock))

    val productData = ProductData()
    private val product = productData.domain.product
    private val itemsWithCumbersome = productData.domain.itemsWithCumbersome
    private val itemsWithoutCumbersome = productData.domain.itemsWithoutCumbersome

    private val deliveryMethodsData = DeliveryMethodsData().domain

    @Mock
    private lateinit var shoppingCartSummary: ShoppingCartSummary

    @Mock
    private lateinit var shoppingCart: ShoppingCart

    @Mock
    private lateinit var placeOrderService: PlaceOrderService

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var userAccount: Account

    @Mock
    private lateinit var couponRepository: CouponRepository

    @Mock
    private lateinit var upsertShippingAddressInteractor: UpsertShippingAddressInteractor

    @Mock
    private lateinit var orderAnimationInteractor: GetOrderRecapAnimationsInteractor

    @Mock
    private lateinit var storeRepository: StoreRepository

    @Mock
    private lateinit var storesManager: UserStoresManager

    @Mock lateinit var mockPrefs: SharedPreferences
    private val stringResource = AndroidResources(RuntimeEnvironment.application)
    private val franceCountry = Account.Country("FRA", "France")

    @Mock lateinit var paymentUseCase: PaymentUseCase

    private fun checkoutMethods(deliveryMethod: Map<Store.AccessMode, DeliveryMethod>) = DeliveryMethods(isDiscountActive = false,
                                                                                                         isLoyaltyActive = false,
                                                                                                         deliveryMethods = deliveryMethod)

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(mockPrefs)
        given(userProfile.getAccount()).willAnswer { userAccount }
        given(userAccount.cellPhone).willReturn(null)
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        given(shoppingCart.cartId).willReturn("cartId")
        viewModel = checkoutViewModel()
    }

    @Test
    fun should_extract_cumbersome_items_from_list() {
        // given
        val expected = listOf(Item(product = product.copy(idProduit = "2", isCumbersome = true),
                                   quantityIncrementCount = 2,
                                   acceptsSubstitution = product.isSubstitutable,
                                   isSynced = true))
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
        given(shoppingCart.getItems()).willReturn(itemsWithCumbersome)
        val viewModel = checkoutViewModel(checkoutMethods = checkoutMethod.copy())
        val expected = listOf(Item(product = product.copy(idProduit = "2",
                                                          isCumbersome = true),
                                   quantityIncrementCount = 2,
                                   acceptsSubstitution = product.isSubstitutable,
                                   isSynced = true))
        //then
        Truth.assertThat(viewModel.cumbersomeProducts).isEqualTo(expected)
    }

    @Test
    fun should_cumbersome_products_be_empty_when_no_cumbersome_in_cart() {
        // given
        given(shoppingCart.getItems()).willReturn(itemsWithoutCumbersome)
        val viewModel = checkoutViewModel(checkoutMethods = checkoutMethod.copy())
        val expected = emptyList<Item>()
        //then
        Truth.assertThat(viewModel.cumbersomeProducts).isEqualTo(expected)
    }

    @Test
    fun should_cumbersome_products_be_empty_when_cart_empty() {
        // given
        given(shoppingCart.getItems()).willReturn(emptyList())
        val viewModel = checkoutViewModel(checkoutMethods = checkoutMethod.copy())
        val expected = emptyList<Item>()
        //then
        Truth.assertThat(viewModel.cumbersomeProducts).isEqualTo(expected)
    }

    @Test
    fun should_delete_cumbersome_items_trigger_product_deletion_from_cart() {
        // given
        given(shoppingCart.getItems()).willReturn(itemsWithCumbersome)

        val viewModel = checkoutViewModel(checkoutMethods = checkoutMethod.copy())
        val expected = listOf(ShoppingCart.Item(product = product.copy(idProduit = "2", isCumbersome = true), quantityIncrementCount = 2, acceptsSubstitution = product.isSubstitutable, isSynced = true))
        //when
        viewModel.deleteCumbersomeProducts()
        //then
        then(shoppingCart).should(once()).delete(expected)
    }

    @Test
    fun should_delete_cumbersome_items_do_nothing_when_no_cumbersome() {
        // given
        given(shoppingCart.getItems()).willReturn(itemsWithoutCumbersome)
        val viewModel = checkoutViewModel(checkoutMethods = checkoutMethod.copy())
        //when
        viewModel.deleteCumbersomeProducts()
        //then
        then(shoppingCart).should(never()).delete(eq(emptyList()), isNull())
    }

    @Test
    fun should_delegate_product_count_to_cart_summary() {
        // given
        val viewModel = checkoutViewModel(shoppingCartSummary = ShoppingCartSummary(32.0, 12))
        val expected = 12
        //then
        Truth.assertThat(viewModel.productCount).isEqualTo(expected)
    }

    @Test
    fun should_init_order_phone_number_with_user_cell_phone() {
        //given
        val phoneNumber = "0634127683"
        given(userProfile.getAccount()).willAnswer { userAccount }
        given(userAccount.cellPhone).willReturn("0634127683")
        val viewModel = checkoutViewModel()
        //then
        Truth.assertThat(viewModel.form.orderPhoneNumber).isEqualTo(phoneNumber)
    }

    @Test
    fun should_order_phone_number_be_null_if_no_user_cell_phone() {
        //given
        given(userProfile.getAccount()).willAnswer { userAccount }
        given(userAccount.cellPhone).willReturn(null)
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
        val deliveryCost = deliveryMethodsData.slot11.serviceProviders[0].deliveryCost.copy(locationFees = 2.1, volumeFees = 1.9, cost = 2.0)
        val serviceProvider = deliveryMethodsData.slot11.serviceProviders[0].copy(deliveryCost = deliveryCost)
        val selectedSlot = deliveryMethodsData.slot11.copy(fees = 2.0, freeShipping = false, serviceProviders = listOf(serviceProvider))
        val method = deliveryMethodsData.drive24Option.copy(locationFees = 2.1, volumeFees = 1.9)
        val cartSummary = ShoppingCartSummary(45.0, 12)
        given(shoppingCart.getSnapShotCartTotalPrice()).willReturn(45.0)
        val viewModel = checkoutViewModel(shoppingCartSummary = cartSummary)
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
        val deliveryMethod = (viewModel.sortedDeliveryMethodList)?.get(0)
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(driveMock)
    }

    @Test
    fun should_position_pickup_if_present_at_1() {
        //given
        val deliveryMethod = (viewModel.sortedDeliveryMethodList)?.get(1)
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(pickupMock)
    }

    @Test
    fun should_position_drive24_if_present_at_2() {
        //given
        val deliveryMethod = (viewModel.sortedDeliveryMethodList)?.get(2)
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(drive24Mock)
    }

    @Test
    fun should_position_shipping_if_present_at_3() {
        //given
        val deliveryMethod = (viewModel.sortedDeliveryMethodList)?.get(3)
        //then
        Truth.assertThat(deliveryMethod).isEqualTo(shippingMock)
    }

    @Test
    fun should_validate_shipping_delivery_method() {
        //given
        given(shippingMock.accessMode).willReturn(SHIPPING)
        given(storeRepository.storeTimeSlots(eq(store.id))).willReturn(Single.just(DeliveryMethods(isLoyaltyActive = true,
                                                                                                   isDiscountActive = true,
                                                                                                   deliveryMethods = emptyMap())))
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
        val checkoutMethod = checkoutMethods(mutableMapOf(AccessMode.SHIPPING to mock()))
        val viewModel = checkoutViewModel(checkoutMethods = checkoutMethod)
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
        given(deliveryMethod.paymentsList).willAnswer { listOf(deliveryMethodsData.onlinePaymentWithMaxOrder(60.0)) }
        val deliveryMethod2 = mock<DeliveryMethod>()
        given(deliveryMethod2.minAmount).willAnswer { 30.0 }
        given(deliveryMethod2.paymentsList).willAnswer { listOf(deliveryMethodsData.onlinePaymentWithMaxOrder(40.0), deliveryMethodsData.payment.copy(type = PaymentOption.Type.TERMINAL)) }

        //when
        val isAvailable1 = deliveryMethod.isAvailable(45.0)
        val isAvailable2 = deliveryMethod.isAvailable(45.0)
        //then
        Truth.assertThat(isAvailable1).isInstanceOf(DeliveryMethodAvailable::class.java)
        Truth.assertThat(isAvailable2).isInstanceOf(DeliveryMethodAvailable::class.java)
        //given
    }

    @Test
    fun should_delivery_method_be_available_legacy() {
        //given
        given(FeatureFlippingConfig.isMaxPaymentReachedEnabled()).willAnswer { false }

        val deliveryMethod = mock<DeliveryMethod>()

        given(deliveryMethod.minAmount).willAnswer { 30.0 }
        //when
        val isAvailable = deliveryMethod.isAvailable(45.0)
        //then
        Truth.assertThat(isAvailable).isInstanceOf(DeliveryMethodAvailable::class.java)
    }

    @Test
    fun should_delivery_method_not_be_available_legacy() {
        //given
        given(FeatureFlippingConfig.isMaxPaymentReachedEnabled()).willAnswer { false }
        val deliveryMethod = mock<DeliveryMethod>()
        given(deliveryMethod.minAmount).willAnswer { 30.0 }
        //when
        val isAvailable = deliveryMethod.isAvailable(25.0)
        //then
        Truth.assertThat(isAvailable).isInstanceOf(MinAmountNotReached::class.java)
    }

    @Test
    fun should_delivery_method_not_be_available() {
        //given
        val deliveryMethod = mock<DeliveryMethod>()
        given(FeatureFlippingConfig.isMaxPaymentReachedEnabled()).willAnswer { true }
        given(deliveryMethod.minAmount).willAnswer { 30.0 }
        given(deliveryMethod.paymentsList).willAnswer { listOf(deliveryMethodsData.payment) }
        val deliveryMethod2 = deliveryMethodsData.shippingOption.copy(paymentsList = listOf(deliveryMethodsData.onlinePaymentWithMaxOrder(10.0)))

        //when
        val isAvailable = deliveryMethod.isAvailable(25.0)
        //then
        Truth.assertThat(isAvailable).isInstanceOf(MinAmountNotReached::class.java)
        Truth.assertThat(deliveryMethod2.isAvailable(25.0)).isInstanceOf(OnlineMaximumOrderAmountReached::class.java)
    }

    @Test
    fun should_compute_min_amount_label() {
        //given
        given(FeatureFlippingConfig.isMaxPaymentReachedEnabled()).willAnswer { true }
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
        val terminalPaymentOption = deliveryMethodsData.payment.copy(type = PaymentOption.Type.TERMINAL)
        viewModel.form.paymentMethod = UiPaymentOption("borne", terminalPaymentOption)

        //when
        val isValid = viewModel.validatePaymentOption()
        //then
        Truth.assertThat(isValid.value).isTrue()
    }

    @Test
    fun should_accept_online_payment_option() {
        //given
        val onlinePaymentOption = deliveryMethodsData.payment.copy(type = PaymentOption.Type.ONLINE)
        viewModel.form.paymentMethod = UiPaymentOption("en ligne", onlinePaymentOption)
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
        given(FeatureFlippingConfig.isMarketplacev2Enabled()).willReturn(false)
        val shoppingCartSummary = ShoppingCartSummary(45.0, 2)
        val viewModel = checkoutViewModel(shoppingCartSummary = shoppingCartSummary)

        //then
        Truth.assertThat(viewModel.totalPayable).isEqualTo(45.0)
    }

    @Test
    fun should_init_total_payable_with_total_cart_amount_mkpV2() {
        //given
        given(FeatureFlippingConfig.isMarketplacev2Enabled()).willReturn(true)

        given(shoppingCart.getSnapShotCartTotalPrice()).willReturn(45.0)
        given(shoppingCart.lastValorisationForCartsV2).willReturn(empty())
        val viewModel = checkoutViewModel()

        //then
        Truth.assertThat(viewModel.totalPayable).isEqualTo(45.0)
    }

    @Test
    fun should_update_slot_calculate_fees() {
        //given
        val deliveryCost = deliveryMethodsData.slot11.serviceProviders[0].deliveryCost.copy(locationFees = 2.1, volumeFees = 1.9, cost = 2.0)
        val serviceProvider = deliveryMethodsData.slot11.serviceProviders[0].copy(deliveryCost = deliveryCost)
        val selectedDeliveryMethod = deliveryMethodsData.drive24Option.copy(volumeFees = 1.9, locationFees = 2.1)
        val selectedTimeSlot = deliveryMethodsData.slot11.copy(fees = 2.0, freeShipping = false, serviceProviders = listOf(serviceProvider))
        val shoppingCartSummary = ShoppingCartSummary(45.0, 2)
        val checkoutMethod = checkoutMethods(mutableMapOf(AccessMode.PICKUP to selectedDeliveryMethod))
        val viewModel = checkoutViewModel(checkoutMethods = checkoutMethod,
                                          shoppingCartSummary = shoppingCartSummary)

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
    @Ignore
    fun should_create_order_summary_ui_model() {
        //given
        //Store
        val myStore = store.copy(
                tradeNameLabel = "Intermarché Bastille",
                address = store.address.copy(
                        address = "33 rue du chemin pourpre",
                        townLabel = "Paris",
                        postCode = null
                )
        )
        given(storesManager.getStoreOrError()).willReturn(Single.just(myStore))
        val shopAnimation = ShopAnimation(title = "animationTitle",
                                          text = "animationText",
                                          footerText = "animationFooter",
                                          order = 123,
                                          images = listOf(ShopAnimationImage("animation.jpg", FOREGROUND)),
                                          actions = listOf(ShopAnimationAction("animationAction", "animationUrl", URL)), consentChecked = false, id = 1300)
        val shopAnimations = listOf(shopAnimation)

        given(orderAnimationInteractor.execute("123")).willReturn(Single.just(shopAnimations))

        //Cart
        val shoppingCartSummary = ShoppingCartSummary(45.0, 14)
        val viewModel = checkoutViewModel(shoppingCartSummary = shoppingCartSummary)


        //Slot
        viewModel.form.pickedSlot = TimeSlotInfo(method = DRIVE,
                                                 timeSlot = deliveryMethodsData.slot11.copy(
                                                         start = ZonedDateTime.of(LocalDateTime.of(2018,
                                                                                                   1,
                                                                                                   18,
                                                                                                   11,
                                                                                                   0),
                                                                                  ZONE_ID_PARIS)),
                                                 fees = listOf())

        //Payment
        val paymentDetailsViewModel = PaymentDetailsViewModel(cartPrice = shoppingCartSummary.price, fees = listOf(Fee(DELIVERY, Amount(9.0, false))), cashbackValue = 2.0, couponValue = 3.0, discountValue = 2.0)
        viewModel.paymentDetailsViewModel = paymentDetailsViewModel
        viewModel.form.paymentMethod = UiPaymentOption(label = "Paiement à la borne",
                                                       value = deliveryMethodsData.payment.copy(type = PaymentOption.Type.TERMINAL))
        viewModel.form.pickedDeliveryMethod = deliveryMethodsData.drive24Option
        viewModel.orderRecap = OrderRecap("123", shoppingCart.getItems().toList(), shoppingCart.cartId)//TODO CARTITEM

        //then
        viewModel.orderSummary({}, Locale.FRANCE).test()
                .assertNoErrors()
                .assertValueCount(1)
                .check(0) {
                    assertThat(it.orderNumber).isEqualTo("N°123")
                    assertThat(it.totalPayableLabel.contains("49,00 €")).isTrue()
                    assertThat(it.cartItemCountLabel).isEqualTo("14 produits")
                    assertThat(it.slotLabel).isEqualTo("Jeudi 18/01 à 11:00")
                    assertThat(it.accessModeLabel).isEqualTo("Drive")
                    assertThat(it.accesModeImageRes).isEqualTo(R.drawable.ic_drive)
                    assertThat(it.storeLabel).isEqualTo("Intermarché Bastille")
                    assertThat(it.paymentOptionLabel).isEqualTo("Paiement à la borne")
                    //TagInfos
                    assertThat(it.cartItemCount).isEqualTo(14)
                    assertThat(it.totalFees).isEqualTo(0.0)
                    assertThat(it.totalPayable).isEqualTo(45.00)
                    assertThat(it.orderRecap).isEqualTo(viewModel.orderRecap)
                    //Test toOrderPlacement (Extension method)
                    assertThat(it.shopAnimations).isNotNull()
                    assertThat(it.shopAnimations?.animationViewModels).hasSize(1)
                    assertThat(it.shopAnimations!!.animationViewModels[0].actionName).isEqualTo("animationAction")
                    assertThat(it.shopAnimations!!.animationViewModels[0].footer).isEqualTo("animationFooter")
                    assertThat(it.shopAnimations!!.animationViewModels[0].imageUrl).isEqualTo("animation.jpg")
                    assertThat(it.shopAnimations!!.animationViewModels[0].title).isEqualTo("animationTitle")
                }
    }


    @Test
    fun should_create_payment_summary_ui_model() {
        //given
        val expected = UiPaymentSummary(listOf())
        val viewModel = checkoutViewModel(shoppingCartSummary = ShoppingCartSummary(45.0, 2))
        viewModel.form.pickedDeliveryMethod = deliveryMethodsData.drive24Option.copy(paymentsList = listOf())

        //then
        Truth.assertThat(viewModel.paymentSummary()).isEqualTo(expected)
    }

    @Test
    fun should_create_cart_footer_ui_model() {
        //given
        val expected = UiCartFooter("45,00 €", "12 produits")
        val viewModel = checkoutViewModel(shoppingCartSummary = ShoppingCartSummary(45.0, 12))

        //then
        Truth.assertThat(viewModel.cartFooter(Locale.FRANCE)).isEqualTo(expected)
    }

    @Test
    fun should_observe_placing_order() {
        //given
        val orderRecap = OrderRecap("1234", shoppingCart.getItems().toMutableList(), shoppingCart.cartId)
        val pickedSlot = TimeSlotInfo(method = DRIVE,
                                      timeSlot = deliveryMethodsData.slot11.copy(id = 1234),
                                      fees = emptyList())
        val paymentOption = UiPaymentOption(label = "Borne",
                                            value = deliveryMethodsData.payment.copy(type = PaymentOption.Type.TERMINAL))
        val deliveryMethod = deliveryMethodsData.drive24Option.copy(accessMode = DRIVE, deliveryType = DRIVE.value)
        viewModel.form.orderPhoneOptin = true
        viewModel.form.orderPhoneNumber = "0712985212"
        viewModel.form.paymentMethod = paymentOption
        viewModel.form.pickedSlot = pickedSlot
        viewModel.form.pickedDeliveryMethod = deliveryMethod

        given(shoppingCart.getItems(ITM))
                .willReturn(listOf(Item(product = product.copy(benefits = listOf(amountLoyaltyCardBenefit)),
                                        quantityIncrementCount = 1,
                                        acceptsSubstitution = product.isSubstitutable,
                                        isSynced = true),
                                   Item(product = product,
                                        quantityIncrementCount = 1,
                                        acceptsSubstitution = product.isSubstitutable,
                                        isSynced = true)))
        given(viewModel.onlinePreferences.getAnimationAcceptedId()).willReturn(null)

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
                                           paymentType = PaymentOption.Type.TERMINAL)

        given(paymentUseCase.placeOrderOffline()).will{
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
        val orderRecap = OrderRecap("1234", shoppingCart.getItems().toList(), shoppingCart.cartId)
        val pickedSlot = deepMock<TimeSlotInfo>()
        val paymentOption = deepMock<UiPaymentOption>()
        val deliveryMethod = mock<DeliveryMethod>()
        given(paymentOption.value.type).willAnswer { PaymentOption.Type.TERMINAL }
        given(deliveryMethod.deliveryType).willAnswer { AccessMode.DRIVE.value }
        given(pickedSlot.timeSlot.id).willAnswer { 1234 }
        given(viewModel.onlinePreferences.getAnimationAcceptedId()).willReturn(null)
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
                                           paymentType = PaymentOption.Type.TERMINAL)

        given(paymentUseCase.placeOrderOffline()).will{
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

        given(paymentUseCase.placeOrderOffline()).will{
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
        FeatureFlippingLocal.init(mockPrefs)
        given(viewModel.onlinePreferences.getAnimationAcceptedId()).willReturn(null)

        val orderPaymentRedirection = OrderPaymentRedirection("url", shoppingCart.getItems().toList(), shoppingCart.cartId)
        val pickedSlot = deepMock<TimeSlotInfo>()
        val paymentOption = deepMock<UiPaymentOption>()
        val deliveryMethod = mock<DeliveryMethod>()
        given(paymentOption.value.type).willAnswer { PaymentOption.Type.ONLINE }
        given(deliveryMethod.deliveryType).willAnswer { AccessMode.DRIVE.value }
        given(pickedSlot.timeSlot.id).willAnswer { 1234 }
        given(pickedSlot.timeSlot.start).willAnswer { now() }
        given(viewModel.onlinePreferences.getAnimationAcceptedId()).willReturn(null)

        given(shoppingCart.getItems(ITM))
                .willReturn(listOf(Item(product = product.copy(benefits = listOf(amountLoyaltyCardBenefit)),
                                        quantityIncrementCount = 1,
                                        acceptsSubstitution = product.isSubstitutable,
                                        isSynced = true),
                                   Item(product = product,
                                        quantityIncrementCount = 1,
                                        acceptsSubstitution = product.isSubstitutable,
                                        isSynced = true)))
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
                                           paymentType = PaymentOption.Type.ONLINE,
                                           paymentCard = PaymentCard.CB)

        given(paymentUseCase.placeOrderOnline()).will{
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
        given(shoppingCart.getItems())
                .willReturn(listOf(Item(product = product.copy(benefits = listOf(amountLoyaltyCardBenefit)),
                                        quantityIncrementCount = 1,
                                        acceptsSubstitution = product.isSubstitutable,
                                        isSynced = true),
                                   Item(product = product,
                                        quantityIncrementCount = 1,
                                        acceptsSubstitution = product.isSubstitutable,
                                        isSynced = true)))

        // when
        viewModel = checkoutViewModel()

        // then
        Truth.assertThat(viewModel.loyaltyBenefitExpirationDate).isNotNull()
    }

    @Test
    fun should_not_have_loyalty_expiration_date() {
        // given
        given(shoppingCart.getItems()).willReturn(listOf(Item(product = product.copy(benefits = emptyList()),
                                                              quantityIncrementCount = 1,
                                                              acceptsSubstitution = product.isSubstitutable,
                                                              isSynced = true),
                                                         Item(product = product.copy(
                                                                 benefits = listOf(amountImmediateReduction
                                                                                           .copy(expirationDate = ZonedDateTime.now()))),
                                                              quantityIncrementCount = 1,
                                                              acceptsSubstitution = product.isSubstitutable,
                                                              isSynced = true)))

        // when
        viewModel = checkoutViewModel()

        // then
        Truth.assertThat(viewModel.loyaltyBenefitExpirationDate).isNull()
    }

    @Test
    fun should_have_no_item_with_expiration() {
        // given
        given(shoppingCart.getItems()).willReturn(listOf(Item(product = product.copy(benefits = emptyList()),
                                                              quantityIncrementCount = 1,
                                                              acceptsSubstitution = product.isSubstitutable,
                                                              isSynced = true),
                                                         Item(product = product.copy(
                                                                 benefits = listOf(amountLoyaltyCardBenefit.copy(
                                                                         expirationDate = ZonedDateTime.now().plusDays(2)))),
                                                              quantityIncrementCount = 1,
                                                              acceptsSubstitution = product.isSubstitutable,
                                                              isSynced = true),
                                                         Item(product = product.copy(
                                                                 benefits = listOf(amountImmediateReduction.copy(
                                                                         expirationDate = ZonedDateTime.now()))),
                                                              quantityIncrementCount = 1,
                                                              acceptsSubstitution = product.isSubstitutable,
                                                              isSynced = true)))

        // when
        viewModel = checkoutViewModel()

        // then
        Truth.assertThat(viewModel.loyaltyBenefitExpirationItemList(ZonedDateTime.now())).isEmpty()
    }

    @Test// TODO this test was not annotated, so it was not played. Find out why !
    fun should_have_one_item_with_expiration() {
        // given
        val item1 = Item(product = product.copy(benefits = emptyList()),
                         quantityIncrementCount = 1,
                         acceptsSubstitution = product.isSubstitutable,
                         isSynced = true)
        val item2 = Item(product =
                         product.copy(benefits = listOf(amountLoyaltyCardBenefit.copy(expirationDate =
                                                                                      ZonedDateTime.now()
                                                                                              .plusDays(2)))),
                         quantityIncrementCount = 1,
                         acceptsSubstitution = product.isSubstitutable,
                         isSynced = true)
        val item3 = Item(product =
                         product.copy(benefits = listOf(amountImmediateReduction.copy(expirationDate =
                                                                                      ZonedDateTime.now()))),
                         quantityIncrementCount = 1,
                         acceptsSubstitution = product.isSubstitutable,
                         isSynced = true)
        val item4 = Item(product =
                         product.copy(benefits = listOf(amountLoyaltyCardBenefit.copy(expirationDate =
                                                                                      ZonedDateTime.now()
                                                                                              .minusHours(2)))),
                         quantityIncrementCount = 1,
                         acceptsSubstitution = product.isSubstitutable,
                         isSynced = true)
        given(shoppingCart.getItems()).willReturn(listOf(item1, item2, item3, item4))

        // when
        viewModel = checkoutViewModel()

        // then
        Truth.assertThat(viewModel.loyaltyBenefitExpirationItemList(ZonedDateTime.now())).isNotEmpty()
        Truth.assertThat(viewModel.loyaltyBenefitExpirationItemList(ZonedDateTime.now())).hasSize(1)
    }

    @Test
    fun should_refresh_slots_when_delivery_address_changed() {
        // Given
        val deliveryMethod = deliveryMethodsData.shippingOption
        viewModel.blockRefreshTimeSlot = false

        given(storeRepository.storeTimeSlots(eq(store.id)))
                .willReturn(Single.just(DeliveryMethods(isLoyaltyActive = true,
                                                        isDiscountActive = true,
                                                        deliveryMethods = mapOf(AccessMode.SHIPPING to deliveryMethod))))
        // When
        viewModel.updateLocalShippingAddress(address.copy(id = 3455987))

        // Then
        val sortedDeliveryMethodList = viewModel.sortedDeliveryMethodList
        assertThat(sortedDeliveryMethodList).hasSize(1)
        assertThat(sortedDeliveryMethodList?.get(0)).isSameAs(deliveryMethod)
    }

    @Test
    fun should_not_refresh_slots_when_delivery_address_did_not_change() {
        val deliveryMethod = deliveryMethodsData.shippingOption
        viewModel.blockRefreshTimeSlot = false
        given(storeRepository.storeTimeSlots(eq(store.id))).willReturn(
                Single.just(DeliveryMethods(isLoyaltyActive = true,
                                            isDiscountActive = true,
                                            deliveryMethods = mapOf(AccessMode.SHIPPING to deliveryMethod))),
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

    @Test
    fun should_format_total_payable_amount() {
        //given
        val shoppingCartSummary = ShoppingCartSummary(45.0, 2)
        val viewModel = checkoutViewModel(shoppingCartSummary = shoppingCartSummary)

        //then
        assertThat(viewModel.totalPayableLabel(Locale.FRANCE)).isEqualTo("45,00 €")

    }

    @Test
    fun should_invoke_service_when_order_was_paid() {
        // Given
        given(placeOrderService.orderWasPaid()).willReturn(Completable.complete())

        // When
        val test = viewModel.orderWasPaid().test()

        // Then
        test.assertComplete()
        verify(placeOrderService).orderWasPaid()
    }

    @Test
    fun should_complete_even_when_order_payment_post_operations_failed() {
        // Given
        given(placeOrderService.orderWasPaid()).willReturn(Completable.error(RuntimeException("Test error on local basket")))

        // When
        val test = viewModel.orderWasPaid().test()

        // Then
        test.assertComplete()
        verify(placeOrderService).orderWasPaid()
    }

    private fun checkoutViewModel(checkoutMethods: DeliveryMethods = checkoutMethod,
                                  shoppingCartSummary: ShoppingCartSummary = this.shoppingCartSummary): CheckoutViewModel {
        return CheckoutViewModel(checkoutInfosRepository = mock(),
                                 checkoutMethods = checkoutMethods,
                                 couponRepository = couponRepository,
                                 upsertShippingAddressInteractor = upsertShippingAddressInteractor,
                                 storeRepository = storeRepository,
                                 shoppingCartSummary = shoppingCartSummary,
                                 shoppingCart = shoppingCart,
                                 placeOrderService = placeOrderService,
                                 orderAnimationsInteractor = orderAnimationInteractor,
                                 userProfile = userProfile,
                                 storesManager = storesManager,
                                 androidResources = stringResource,
                                 country = franceCountry,
                                 getDeliveriesUseCase = mock(),
                                 usualProductsRepository = mock(),
                                 userSession = mock(),
                                 onlinePreferences = mock(),
                                 tagContext = mock(),
                                 adsFactory = mock(),
                                 tagManager = mock(),
                                 packages = mock(),
                                 orderErrorMapper = mock(),
                                 paymentUseCase = paymentUseCase)
    }

    private val amountImmediateReduction = ImmediateReduction(AMOUNT, 2.5, 2.5, 3, ZonedDateTime.now())
    private val amountLoyaltyCardBenefit = LoyaltyCardBenefit(AMOUNT, 2.5, 2.5, 3, ZonedDateTime.now())

}
