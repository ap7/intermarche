package com.intermarche.moninter.domain.checkout

import android.content.SharedPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.newcheckout.DeliveriesRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.eq
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class GetDeliveryUseCaseTest {

    @Mock lateinit var shoppingCart: ShoppingCart
    @Mock lateinit var deliveryMethodsRepository: DeliveryMethodsRepository
    @Mock lateinit var deliveriesRepository: DeliveriesRepository
    @Mock lateinit var sharedPreferences: SharedPreferences

    lateinit var useCase: GetDeliveriesUseCase

    private fun buildDeliveriesResponse(
            itmMinDeliveryAmount: Double = 0.0,
            maxOrderAmount: Double? = null,
            deliveryMethods: List<DeliveryMethod>? = null
    ): SynchronizedItems.FilledSynchronizedItems {
        val carts = ArrayList<SynchronizedItems.Cart>()
            val itmCart = SynchronizedItems.Cart(
                    cartId = null,
                    animations = null,
                    valorization = null,
                    items = emptyList(),
                    acceptsSubstitution = false,
                    cartType = SynchronizedItems.CartType.PDV,
                    amount = 0.0,
                    numberItems = 0,
                    seller = null,
                    conflict = null,
                    delivery = SynchronizedItems.Delivery(
                            catalog = SynchronizedItems.CartType.PDV,
                            timeSlots = buildDeliveryMethodsResponse(
                                    minDeliveryAmount = itmMinDeliveryAmount,
                                    maxOrderAmount = maxOrderAmount,
                                    deliveryMethods = deliveryMethods
            ),
                            packages = null))
            carts.add(itmCart)

        return SynchronizedItems.FilledSynchronizedItems(
                lastSynchronizedDateTime = ZonedDateTime.now(),
                items = emptyList(),
                totalLoyaltyCardBenefit = 0.0,
                totalDiscount = 0.0,
                acceptsSubstitution = false,
                amount = 0.0,
                animations = emptyList(),
                carts = carts)
    }

    private fun buildDeliveryMethodsResponse(
         minDeliveryAmount: Double = 0.0,
         maxOrderAmount: Double? = null,
         deliveryMethods: List<DeliveryMethod>? = null
    ): DeliveryMethods {
        return DeliveryMethods(deliveryMethods = if (deliveryMethods != null) {
            deliveryMethods.map { it.accessMode to it }.toMap() } else {
                mapOf(Store.AccessMode.SHIPPING to deliveryMethod(minAmount = minDeliveryAmount, maxOrderAmount = maxOrderAmount))
        })
    }



    private fun deliveryMethod(
            minAmount: Double = 0.0,
            accessMode: Store.AccessMode = Store.AccessMode.SHIPPING,
            maxOrderAmount: Double? = null) = DeliveryMethod(
            accessMode = accessMode,
            deliveryType = accessMode.value,
            serviceStatus = null,
            volumeFees = 0.0,
            locationFees = 0.0,
            minAmount = minAmount,
            firstDeliveryMsg = null,
            smallCartThreshold = 0,
            bigCartThreshold = 0,
            smallCartNormalPricing = 0.0,
            normalCartNormalPricing = 0.0,
            bigCartNormalPricing = 0.0,
            smallCartIncreasedPricing = 0.0,
            normalCartIncreasedPricing = 0.0,
            bigCartIncreasedPricing = 0.0,
            smallCartPromoPricing = 0.0,
            normalCartPromoPricing = 0.0,
            bigCartPromoPricing = 0.0,
            hasLocationExtraCost = false,
            locationExtraCostAmount = 0.0,
            floorType = 0,
            hasVolumeExtraCost = false,
            volumeExtraCostAmount = 0.0,
            volumeExtraCost = 0,
            daysList = listOf(),
            paymentsList = if (maxOrderAmount == null) emptyList() else listOf(DeliveryMethod.PaymentOption(
                    method = DeliveryMethod.PaymentOption.Method.CARD,
                    type = DeliveryMethod.PaymentOption.Type.ONLINE,
                    isBlockingOrderAmount = true,
                    maxOrderAmount = maxOrderAmount,
                    isBlockingFirstOrderAmount = false,
                    maxFirstOrderAmount = 0.0,
                    isBlockingAlcoholOrderAmount = false,
                    maxAlcoholOrderAmount = 0.0,
                    paymentCardsList = emptyList())),
            hasMobileParking = false,
            isMovingForThePlanet = false)

    private fun givenFFMarketplacev2(enabled: Boolean) {
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getMarketplacev2Id()), any())).willReturn(enabled)
    }

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPreferences)
        useCase = GetDeliveriesUseCase(deliveryMethodsRepository, deliveriesRepository, shoppingCart)
    }

    @Test
    fun should_use_deliverymethod_when_ff_mkpV2_is_off() {
        // Given
        givenFFMarketplacev2(false)


        val storeId = "a"
        given(deliveryMethodsRepository.getDeliveryMethods(storeId)).willReturn(Single.just(buildDeliveryMethodsResponse()))

        // When
        val res = useCase.getDeliveries(storeId).test()

        // Then
        res.assertComplete()
    }

    @Test
    fun should_use_deliveries_when_ff_mkpV2_is_on() {
        // Given
        givenFFMarketplacev2(true)

        val storeId = "a"
        given(deliveriesRepository.getDeliveries(storeId)).willReturn(Single.just(buildDeliveriesResponse()))

        // When
        val res = useCase.getDeliveries(storeId).test()

        // Then
        res.assertComplete()
    }


    private fun testMinDeliveryValidation(ffMkpv2Enabled: Boolean, minDeliveryAmount: Double, productPrice: Double): TestObserver<GetDeliveriesUseCase.Deliveries> {
        givenFFMarketplacev2(ffMkpv2Enabled)

        val storeId = "a"
        if (ffMkpv2Enabled) {
            given(deliveriesRepository.getDeliveries(storeId))
                    .willReturn(Single.just(buildDeliveriesResponse(minDeliveryAmount)))
        } else {
            given(deliveryMethodsRepository.getDeliveryMethods(any())).willReturn(Single.just(buildDeliveryMethodsResponse(minDeliveryAmount)))
        }
        given(shoppingCart.totalPriceItm).willReturn(productPrice)

        //when
        return useCase.getDeliveries(storeId).test() //sub
    }

    @Test
    fun should_succeed_in_cart_validation_mkpv2on() {
        // Given
        val minDeliveryAmount = 40.0
        val productPrice = 41.0
        val ffMkpv2Enabled = true

        //when
        val observer = testMinDeliveryValidation(ffMkpv2Enabled, minDeliveryAmount, productPrice)

        //then
        observer.assertValue {
            // Check we get the expected object.
            it.itmDeliveryMethods?.deliveryMethods?.values?.firstOrNull()
                    ?.minAmount == minDeliveryAmount }
        observer.assertNoErrors()
        observer.assertComplete()
    }

    @Test
    fun should_succeed_in_cart_validation_mkpv2off() {
        // Given
        val minDeliveryAmount = 40.0
        val productPrice = 41.0
        val ffMkpv2Enabled = false

        //when
        val observer = testMinDeliveryValidation(ffMkpv2Enabled, minDeliveryAmount, productPrice)

        //then
        observer.assertValue {
            // Check we get the expected object.
            it.itmDeliveryMethods?.deliveryMethods?.values?.firstOrNull()
                    ?.minAmount == minDeliveryAmount }
        observer.assertNoErrors()
        observer.assertComplete()
    }

    @Test
    fun should_succeed_in_cart_validation_when_min_delivery_is_0_mkpv2on() {
        //given
        val minDeliveryAmount = 0.0
        val productPrice = 25.0
        val ffMkpv2Enabled = true

        // When
        val observer = testMinDeliveryValidation(ffMkpv2Enabled, minDeliveryAmount, productPrice)

        // Then
        observer.assertValue {
            // Check we get the expected object.
            it.itmDeliveryMethods?.deliveryMethods?.values?.firstOrNull()
                    ?.minAmount == minDeliveryAmount }
        observer.assertNoErrors()
        observer.assertComplete()
    }

    @Test
    fun should_succeed_in_cart_validation_when_min_delivery_is_0_mkpv2off() {
        //given
        val minDeliveryAmount = 0.0
        val productPrice = 25.0
        val ffMkpv2Enabled = false

        // When
        val observer = testMinDeliveryValidation(ffMkpv2Enabled, minDeliveryAmount, productPrice)

        // Then
        observer.assertValue {
            // Check we get the expected object.
            it.itmDeliveryMethods?.deliveryMethods?.values?.firstOrNull()
                    ?.minAmount == minDeliveryAmount }
        observer.assertNoErrors()
        observer.assertComplete()
    }

        @Test
    fun should_throw_minimum_order_amount_not_reached_mkpv2on() {
        // Given
        val minDeliveryAmount = 40.0
        val productPrice = 39.9
        val ffMkpv2Enabled = true

        // When
        val observer = testMinDeliveryValidation(ffMkpv2Enabled, minDeliveryAmount, productPrice)

        //then
        observer.assertError(GetDeliveriesUseCase.MinimumOrderAmountNotReachedException::class.java)
        observer.assertError {
            it is GetDeliveriesUseCase.MinimumOrderAmountNotReachedException
            && it.minDeliveryAmount == minDeliveryAmount
        }
    }

    @Test
    fun should_throw_minimum_order_amount_not_reached_mkpv2off() {
        // Given
        val minDeliveryAmount = 40.0
        val productPrice = 39.9
        val ffMkpv2Enabled = false

        // When
        val observer = testMinDeliveryValidation(ffMkpv2Enabled, minDeliveryAmount, productPrice)

        //then
        observer.assertError(GetDeliveriesUseCase.MinimumOrderAmountNotReachedException::class.java)
        observer.assertError {
            it is GetDeliveriesUseCase.MinimumOrderAmountNotReachedException
                    && it.minDeliveryAmount == minDeliveryAmount
        }
    }

    @Test
    fun should_throw_no_delivery_options_mkpv2on() {
        // Given
        givenFFMarketplacev2(true)
        given(deliveriesRepository.getDeliveries(any())).willReturn(Single.just(buildDeliveriesResponse(deliveryMethods = emptyList())))

        // When
        val observer = useCase.getDeliveries("a").test()

        // Then
        observer.assertError(GetDeliveriesUseCase.NoDeliveryOptionsException::class.java)
    }

    @Test
    fun should_throw_no_delivery_options_mkpv2off() {
        // Given
        givenFFMarketplacev2(false)
        given(deliveryMethodsRepository.getDeliveryMethods(any())).willReturn(Single.just(buildDeliveryMethodsResponse(deliveryMethods = emptyList())))

        // When
        val observer = useCase.getDeliveries("a").test()

        // Then
        observer.assertError(GetDeliveriesUseCase.NoDeliveryOptionsException::class.java)
    }


    @Test
    fun should_throw_max_online_payment_reached_mkpv2on() {
        // Given
        val maxOrderAmount = 3000.0
        val productPrice = 4000.0

        givenFFMarketplacev2(true)
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getMaxPaymentReachedId()), any())).willReturn(true)
        given(deliveriesRepository.getDeliveries(any())).willReturn(Single.just(buildDeliveriesResponse(maxOrderAmount = maxOrderAmount)))
        given(shoppingCart.totalPriceItm).willReturn(productPrice)

        // When
        val observer = useCase.getDeliveries("a").test()

        // Then
        observer.assertError(GetDeliveriesUseCase.StorePaimentOnlineOnlyMaxReachedException::class.java)
    }

    @Test
    fun should_throw_max_online_payment_reached_mkpv2off() {
        // Given
        val maxOrderAmount = 3000.0
        val productPrice = 4000.0

        givenFFMarketplacev2(false)
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getMaxPaymentReachedId()), any())).willReturn(true)
        given(deliveryMethodsRepository.getDeliveryMethods(any())).willReturn(Single.just(buildDeliveryMethodsResponse(maxOrderAmount = maxOrderAmount)))
        given(shoppingCart.totalPriceItm).willReturn(productPrice)

        // When
        val observer = useCase.getDeliveries("a").test()

        // Then
        observer.assertError(GetDeliveriesUseCase.StorePaimentOnlineOnlyMaxReachedException::class.java)
    }

    @Test
    fun should_throw_min_delivery_mode_amount() {
        // Given
        val itmAccessMode = Store.AccessMode.SHIPPING
        val itmAccessModeMinAmount = 40.0
        val productPrice = 29.0

        val deliveryMethods = listOf(
                deliveryMethod(minAmount = itmAccessModeMinAmount, accessMode = itmAccessMode),
                deliveryMethod(accessMode = Store.AccessMode.DRIVE)
        )

        given(shoppingCart.retryStepOne()).willReturn(Observable.just(
                GetDeliveriesUseCase.Deliveries(itmDeliveryMethods = buildDeliveryMethodsResponse(
                deliveryMethods = deliveryMethods
        ))))

        given(shoppingCart.totalPriceItm).willReturn(productPrice)

        // When
        val observer = useCase.retryStepOne(accessMode = itmAccessMode).test()

        // Then
        observer.assertError(GetDeliveriesUseCase.MinModeOrderAmountException::class.java)
    }
}
