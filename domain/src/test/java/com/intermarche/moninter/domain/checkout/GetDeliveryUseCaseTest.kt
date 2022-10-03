package com.intermarche.moninter.domain.checkout

import android.content.SharedPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class GetDeliveryUseCaseTest {

    @Mock lateinit var deliveriesRepository: DeliveriesRepository
    @Mock lateinit var userStoresManager: UserStoresManager
    @Mock lateinit var onlinePreferences: OnlinePreferences
    @Mock lateinit var shoppingCartRepository: ShoppingCartRepository
    @Mock lateinit var shoppingCart: ShoppingCart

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
                methods = listOf(DeliveryMethod.PaymentOption.Method.CARD),
                type = DeliveryMethod.PaymentOption.Type.ONLINE
            )
        ),
        hasMobileParking = false,
        isMovingForThePlanet = false
    )

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPreferences)
        useCase = GetDeliveriesUseCase(
            deliveriesRepository,
            userStoresManager,
            onlinePreferences,
            shoppingCartRepository,
            shoppingCart
        )

        given(onlinePreferences.getAuthProfile())
            .willReturn(com.intermarche.moninter.domain.account.Data.authProfile)
        given(userStoresManager.getStoreOrError())
            .willReturn(Single.just(com.intermarche.moninter.domain.store.Data.store))
        val elementsForSync: ElementsForSync = mock()
        given(elementsForSync.snapshot)
            .willReturn(com.intermarche.moninter.domain.cart.Data.cartSnapshot)

        given(shoppingCartRepository.getElementsForSync(true))
            .willReturn(Single.just(elementsForSync))
    }

    private suspend fun testMinDeliveryValidation(
        minDeliveryAmount: Double,
        productPrice: Double
    ): Result<GetDeliveriesUseCase.Deliveries> {
        given(deliveriesRepository.getDeliveries(any(), any(), any()))
            .willReturn(Result.success(buildDeliveriesResponse(minDeliveryAmount)))
        given(shoppingCart.totalPriceItm).willReturn(productPrice)

        // when
        return useCase.getDeliveries() // sub
    }

    @Test
    fun should_succeed_in_cart_validation() = runTest {
        // Given
        val minDeliveryAmount = 40.0
        val productPrice = 41.0

        // when
        val res = testMinDeliveryValidation(minDeliveryAmount, productPrice)

        // then
        assertTrue(res.isSuccess)
        assertEquals(
            minDeliveryAmount,
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods?.values?.firstOrNull()?.minAmount
        )
    }

    @Test
    fun should_succeed_in_cart_validation_when_min_delivery_is_0() = runTest {
        // given
        val minDeliveryAmount = 0.0
        val productPrice = 25.0

        // When
        val res = testMinDeliveryValidation(minDeliveryAmount, productPrice)

        // Then
        assertTrue(res.isSuccess)
        assertEquals(
            minDeliveryAmount,
            res.getOrNull()?.itmDeliveryMethods?.deliveryMethods?.values?.firstOrNull()?.minAmount
        )
    }

    @Test
    fun should_throw_minimum_order_amount_not_reached() = runTest {
        // Given
        val minDeliveryAmount = 40.0
        val productPrice = 39.9

        // When
        val res = testMinDeliveryValidation(minDeliveryAmount, productPrice)

        // then
        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull() is GetDeliveriesUseCase.MinimumOrderAmountNotReachedException)
        assertEquals(
            minDeliveryAmount,
            (res.exceptionOrNull() as GetDeliveriesUseCase.MinimumOrderAmountNotReachedException).minDeliveryAmount,
            0.001
        )
    }

    @Test
    fun should_throw_no_delivery_options() = runTest {
        // Given
        given(deliveriesRepository.getDeliveries(any(), any(), any()))
            .willReturn(Result.success(buildDeliveriesResponse(deliveryMethods = emptyList())))

        // When
        val res = useCase.getDeliveries()

        // Then
        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull() is GetDeliveriesUseCase.NoDeliveryOptionsException)
    }
}
