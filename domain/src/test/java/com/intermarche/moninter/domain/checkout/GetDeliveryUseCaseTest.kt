package com.intermarche.moninter.domain.checkout

import android.content.SharedPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class GetDeliveryUseCaseTest {

    @Mock lateinit var shoppingCart: ShoppingCart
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
                packages = null
            )
        )
        carts.add(itmCart)

        return SynchronizedItems.FilledSynchronizedItems(
            lastSynchronizedDateTime = ZonedDateTime.now(),
            items = emptyList(),
            totalLoyaltyCardBenefit = 0.0,
            totalDiscount = 0.0,
            acceptsSubstitution = false,
            amount = 0.0,
            animations = emptyList(),
            carts = carts
        )
    }

    private fun buildDeliveryMethodsResponse(
        minDeliveryAmount: Double = 0.0,
        maxOrderAmount: Double? = null,
        deliveryMethods: List<DeliveryMethod>? = null
    ): DeliveryMethods {
        return DeliveryMethods(
            deliveryMethods = if (deliveryMethods != null) {
                deliveryMethods.map { it.accessMode to it }.toMap()
            } else {
                mapOf(
                    Store.AccessMode.SHIPPING to deliveryMethod(
                        minAmount = minDeliveryAmount,
                        maxOrderAmount = maxOrderAmount
                    )
                )
            }
        )
    }

    private fun deliveryMethod(
        minAmount: Double = 0.0,
        deliveryType: DeliveryType = DeliveryType.DOMICILE,
        maxOrderAmount: Double? = null
    ) = DeliveryMethod(
        accessMode = deliveryType.toAccessMode(),
        deliveryType = deliveryType,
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
        paymentsList = if (maxOrderAmount == null) emptyList() else listOf(
            DeliveryMethod.PaymentOption(
                method = DeliveryMethod.PaymentOption.Method.CARD,
                type = DeliveryMethod.PaymentOption.Type.ONLINE,
                isBlockingOrderAmount = true,
                maxOrderAmount = maxOrderAmount,
                isBlockingFirstOrderAmount = false,
                maxFirstOrderAmount = 0.0,
                isBlockingAlcoholOrderAmount = false,
                maxAlcoholOrderAmount = 0.0,
                paymentCardsList = emptyList()
            )
        ),
        hasMobileParking = false,
        isMovingForThePlanet = false
    )

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPreferences)
        useCase = GetDeliveriesUseCase(deliveriesRepository, shoppingCart)
    }

    private fun testMinDeliveryValidation(minDeliveryAmount: Double, productPrice: Double): TestObserver<GetDeliveriesUseCase.Deliveries> {

        val storeId = "a"
        given(deliveriesRepository.getDeliveries(storeId))
            .willReturn(Single.just(buildDeliveriesResponse(minDeliveryAmount)))
        given(shoppingCart.totalPriceItm).willReturn(productPrice)

        // when
        return useCase.getDeliveries(storeId).test() // sub
    }

    @Test
    fun should_succeed_in_cart_validation() {
        // Given
        val minDeliveryAmount = 40.0
        val productPrice = 41.0

        // when
        val observer = testMinDeliveryValidation(minDeliveryAmount, productPrice)

        // then
        observer.assertValue {
            // Check we get the expected object.
            it.itmDeliveryMethods?.deliveryMethods?.values?.firstOrNull()
                ?.minAmount == minDeliveryAmount
        }
        observer.assertNoErrors()
        observer.assertComplete()
    }

    @Test
    fun should_succeed_in_cart_validation_when_min_delivery_is_0() {
        // given
        val minDeliveryAmount = 0.0
        val productPrice = 25.0

        // When
        val observer = testMinDeliveryValidation(minDeliveryAmount, productPrice)

        // Then
        observer.assertValue {
            // Check we get the expected object.
            it.itmDeliveryMethods?.deliveryMethods?.values?.firstOrNull()
                ?.minAmount == minDeliveryAmount
        }
        observer.assertNoErrors()
        observer.assertComplete()
    }

    @Test
    fun should_throw_minimum_order_amount_not_reached() {
        // Given
        val minDeliveryAmount = 40.0
        val productPrice = 39.9

        // When
        val observer = testMinDeliveryValidation(minDeliveryAmount, productPrice)

        // then
        observer.assertError(GetDeliveriesUseCase.MinimumOrderAmountNotReachedException::class.java)
        observer.assertError {
            it is GetDeliveriesUseCase.MinimumOrderAmountNotReachedException &&
                it.minDeliveryAmount == minDeliveryAmount
        }
    }

    @Test
    fun should_throw_no_delivery_options() {
        // Given
        given(deliveriesRepository.getDeliveries(any())).willReturn(Single.just(buildDeliveriesResponse(deliveryMethods = emptyList())))

        // When
        val observer = useCase.getDeliveries("a").test()

        // Then
        observer.assertError(GetDeliveriesUseCase.NoDeliveryOptionsException::class.java)
    }

    @Test
    fun should_throw_min_delivery_mode_amount() {
        // Given
        val itmDeliveryType = DeliveryType.DOMICILE
        val itmAccessModeMinAmount = 40.0
        val productPrice = 29.0

        val deliveryMethods = listOf(
            deliveryMethod(minAmount = itmAccessModeMinAmount, deliveryType = itmDeliveryType),
            deliveryMethod(deliveryType = DeliveryType.DRIVELIGHT)
        )

        given(shoppingCart.retryStepOne()).willReturn(
            Observable.just(
                GetDeliveriesUseCase.Deliveries(
                    itmDeliveryMethods = buildDeliveryMethodsResponse(
                        deliveryMethods = deliveryMethods
                    )
                )
            )
        )

        given(shoppingCart.totalPriceItm).willReturn(productPrice)

        // When
        val observer = useCase.retryStepOne(accessMode = itmDeliveryType.toAccessMode()).test()

        // Then
        observer.assertError(GetDeliveriesUseCase.MinModeOrderAmountException::class.java)
    }
}
