package com.intermarche.moninter.domain.checkout

import android.content.SharedPreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.CoroutinesTestRule
import io.reactivex.Observable
import junit.framework.Assert.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDate

@RunWith(MockitoJUnitRunner::class)
class TotalCommandUseCaseTest {
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Mock
    lateinit var checkoutInfosRepository: CheckoutInfosRepository

    @Mock
    lateinit var shoppingCart: ShoppingCart

    @Mock
    lateinit var userProfile: UserProfile

    @Mock
    lateinit var sharedPreferences: SharedPreferences

    lateinit var useCase: TotalCommandUseCase

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPreferences)
    }

    @Test
    fun should_add_delivery_fees() = runTest {
        // Given
        val amount = 128.0
        val discount = 2.0

        val locationFees = 1.0
        val volumeFees = 2.0
        val cost = 4.0

        // Packages
        val pkgShippingCost = 8.0

        // Itm delivery
        given(checkoutInfosRepository.checkoutDataObservable).willReturn(
            Observable.just(
                Data.checkoutData.copy(
                    chosenSlotId = 1,
                    chosenAccessMode = Store.AccessMode.SHIPPING,
                    chosenDeliveryProviderId = "deliveryProviderId",
                    deliveries = Data.deliveries.copy(
                        amount = amount,
                        valuations = SynchronizedItems.Valorization(
                            totalDiscount = discount,
                            totalLoyaltyCardBenefit = 0.0,
                            collectors = emptyList()
                        ),
                        itmDeliveryMethods =
                        Data.deliveryMethods.copy(
                            deliveryMethods = mapOf(
                                Store.AccessMode.SHIPPING to
                                    Data.deliveryMethod.copy(
                                        accessMode = Store.AccessMode.SHIPPING,
                                        daysList = listOf(
                                            DeliveryMethod.Day(
                                                date = LocalDate.now(),
                                                timeSlots = listOf(
                                                    com.intermarche.moninter.domain.store.Data.availableSlot1.copy(
                                                        id = 1,
                                                        serviceProviders = listOf(
                                                            DeliveryMethod.ServiceProvider(
                                                                id = "deliveryProviderId",
                                                                minFees = 0.0,
                                                                privateData = "data",
                                                                deliveryCost = DeliveryMethod.DeliveryCost(
                                                                    locationFees = locationFees,
                                                                    volumeFees = volumeFees,
                                                                    cost = cost,
                                                                    totalCost = 0.0
                                                                )
                                                            )
                                                        )
                                                    )
                                                )
                                            )
                                        )
                                    )
                            )
                        )
                    ),
                    pickedPackages = mutableMapOf(
                        Data.seller to listOf(
                            Data.pkg.copy(
                                pickedShippingType =
                                SynchronizedItems.Delivery.Package.ShippingType(
                                    type = null,
                                    name = null,
                                    price = pkgShippingCost
                                )
                            )
                        )
                    )
                )
            )
        )

        useCase = TotalCommandUseCase(checkoutInfosRepository, shoppingCart, userProfile)

        // When
        val res = useCase.totalCommand.first()

        // Then
        assertEquals(-2.0, res.savings)
        assertEquals(143.0, res.balance)
    }

    @Test
    fun should_add_itm_no_providers_shipping_cost() = runTest {
        // Given
        val amount = 128.0

        val locationFees = 1.0
        val volumeFees = 2.0
        val cost = 4.0

        val costOffered = false

        // Itm delivery
        given(checkoutInfosRepository.checkoutDataObservable).willReturn(
            Observable.just(
                Data.checkoutData.copy(
                    chosenSlotId = 1,
                    chosenAccessMode = Store.AccessMode.SHIPPING,
                    chosenDeliveryProviderId = null,
                    deliveries = Data.deliveries.copy(
                        amount = amount,
                        valuations = SynchronizedItems.Valorization(
                            totalDiscount = 0.0,
                            totalLoyaltyCardBenefit = 0.0,
                            collectors = emptyList()
                        ),
                        itmDeliveryMethods =
                        Data.deliveryMethods.copy(
                            deliveryMethods = mapOf(
                                Store.AccessMode.SHIPPING to
                                    Data.deliveryMethod.copy(
                                        accessMode = Store.AccessMode.SHIPPING,
                                        volumeFees = volumeFees,
                                        locationFees = locationFees,
                                        daysList = listOf(
                                            DeliveryMethod.Day(
                                                date = LocalDate.now(),
                                                timeSlots = listOf(
                                                    com.intermarche.moninter.domain.store.Data.availableSlot1.copy(
                                                        id = 1,
                                                        fees = cost,
                                                        freeShipping = costOffered
                                                    )
                                                )
                                            )
                                        )
                                    )
                            )
                        )
                    )
                )
            )
        )

        useCase = TotalCommandUseCase(checkoutInfosRepository, shoppingCart, userProfile)
        // When
        val res = useCase.totalCommand.first()

        // Then
        assertEquals(4.0, res.shippingCost)
        assertEquals(2.0, res.volumeCost)
        assertEquals(1.0, res.housingCost)
        assertEquals(135.0, res.balance)
    }

    @Test
    fun should_handle_offered_delivery() = runTest {
        // Given
        val amount = 128.0

        val locationFees = 1.0
        val volumeFees = 2.0
        val cost = 4.0

        val costOffered = true

        // Itm delivery
        given(checkoutInfosRepository.checkoutDataObservable).willReturn(
            Observable.just(
                Data.checkoutData.copy(
                    chosenSlotId = 1,
                    chosenAccessMode = Store.AccessMode.SHIPPING,
                    chosenDeliveryProviderId = null,
                    deliveries = Data.deliveries.copy(
                        amount = amount,
                        valuations = SynchronizedItems.Valorization(
                            totalDiscount = 0.0,
                            totalLoyaltyCardBenefit = 0.0,
                            collectors = emptyList()
                        ),
                        itmDeliveryMethods =
                        Data.deliveryMethods.copy(
                            deliveryMethods = mapOf(
                                Store.AccessMode.SHIPPING to
                                    Data.deliveryMethod.copy(
                                        accessMode = Store.AccessMode.SHIPPING,
                                        volumeFees = volumeFees,
                                        locationFees = locationFees,
                                        daysList = listOf(
                                            DeliveryMethod.Day(
                                                date = LocalDate.now(),
                                                timeSlots = listOf(
                                                    com.intermarche.moninter.domain.store.Data.availableSlot1.copy(
                                                        id = 1,
                                                        fees = cost,
                                                        freeShipping = costOffered
                                                    )
                                                )
                                            )
                                        )
                                    )
                            )
                        )
                    )
                )
            )
        )

        useCase = TotalCommandUseCase(checkoutInfosRepository, shoppingCart, userProfile)
        // When
        val res = useCase.totalCommand.first()

        // Then
        assertEquals(0.0, res.shippingCost)
        assertEquals(128.0, res.balance)
    }
}
