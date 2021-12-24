package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class CheckoutAddressesUseCaseTest {
    @Mock
    lateinit var checkoutInfosRepository: CheckoutInfosRepository

    @Mock
    lateinit var userAddressesRepository: UserAddressesRepository

    @Mock
    lateinit var userLocalStoreRepository: UserLocalStoreRepository

    @Mock
    lateinit var checkoutData: CheckoutData
    lateinit var useCase: CheckoutAddressesUseCase

    @Before
    fun setUp() {
        given(checkoutData.isItmOnly).willAnswer { false }
        given(checkoutInfosRepository.checkoutData).willAnswer { checkoutData }
        useCase = CheckoutAddressesUseCase(
            checkoutInfosRepository,
            userAddressesRepository,
            userLocalStoreRepository
        )
    }

    @Test
    fun should_have_drive_mode_when_itm_drive() {
        // Given
        given(checkoutInfosRepository.checkoutData).willReturn(
            Data.checkoutData.copy(
                chosenAccessMode = Store.AccessMode.DRIVE,
                pickedPackages = mutableMapOf()
            )
        )

        // When
        val isDriveMode = useCase.isDriveMode()

        // Then
        assertTrue(isDriveMode)
    }

    @Test
    fun should_have_drive_mode_when_mkp_retpdv() {
        // Given
        given(checkoutInfosRepository.checkoutData).willReturn(
            Data.checkoutData.copy(
                chosenAccessMode = null,
                pickedPackages = mutableMapOf(
                    Data.seller to listOf(
                        Data.pkg.copy(
                            pickedShippingType = SynchronizedItems.Delivery.Package.ShippingType(
                                ShippingTypeEnum.RETPDV,
                                null,
                                null
                            )
                        )
                    )
                )
            )
        )

        // When
        val isDriveMode = useCase.isDriveMode()

        // Then
        assertTrue(isDriveMode)
    }

    @Test
    fun should_have_drive_mode_when_itm_drive_and_mkp_retpdv() {
        // Given
        given(checkoutInfosRepository.checkoutData).willReturn(
            Data.checkoutData.copy(
                chosenAccessMode = Store.AccessMode.DRIVE24,
                pickedPackages = mutableMapOf(
                    Data.seller to listOf(
                        Data.pkg.copy(
                            pickedShippingType = SynchronizedItems.Delivery.Package.ShippingType(
                                ShippingTypeEnum.RETPDV,
                                null,
                                null
                            )
                        )
                    )
                )
            )
        )

        // When
        val isDriveMode = useCase.isDriveMode()

        // Then
        assertTrue(isDriveMode)
    }

    @Test
    fun should_not_have_drive_mode_when_all_shipping() {
        // Given
        given(checkoutInfosRepository.checkoutData).willReturn(
            Data.checkoutData.copy(
                chosenAccessMode = Store.AccessMode.SHIPPING,
                pickedPackages = mutableMapOf(
                    Data.seller to listOf(
                        Data.pkg.copy(
                            pickedShippingType = SynchronizedItems.Delivery.Package.ShippingType(
                                ShippingTypeEnum.PDOM,
                                null,
                                null
                            )
                        )
                    )
                )
            )
        )

        // When
        val isDriveMode = useCase.isDriveMode()

        // Then
        assertFalse(isDriveMode)
    }

    @Test
    fun should_have_shipping_mode_when_itm_delivery() {
        // Given
        given(checkoutInfosRepository.checkoutData).willReturn(
            Data.checkoutData.copy(
                chosenAccessMode = Store.AccessMode.SHIPPING,
                pickedPackages = mutableMapOf()
            )
        )

        // When
        val isShippingMode = useCase.isShippingMode()

        // Then
        assertTrue(isShippingMode)
    }

    @Test
    fun should_have_shipping_mode_when_mkp_delivery() {
        // Given
        given(checkoutInfosRepository.checkoutData).willReturn(
            Data.checkoutData.copy(
                chosenAccessMode = null,
                pickedPackages = mutableMapOf(
                    Data.seller to listOf(
                        Data.pkg.copy(
                            pickedShippingType = SynchronizedItems.Delivery.Package.ShippingType(
                                ShippingTypeEnum.PDOM,
                                null,
                                null
                            )
                        )
                    )
                )
            )
        )

        // When
        val isShippingMode = useCase.isShippingMode()

        // Then
        assertTrue(isShippingMode)
    }

    @Test
    fun should_not_have_shipping_mode_when_all_drive() {
        // Given
        given(checkoutInfosRepository.checkoutData).willReturn(
            Data.checkoutData.copy(
                chosenAccessMode = Store.AccessMode.DRIVE,
                pickedPackages = mutableMapOf(
                    Data.seller to listOf(
                        Data.pkg.copy(
                            pickedShippingType = SynchronizedItems.Delivery.Package.ShippingType(
                                ShippingTypeEnum.RETPDV,
                                null,
                                null
                            )
                        )
                    )
                )
            )
        )

        // When
        val isShippingMode = useCase.isShippingMode()

        // Then
        assertFalse(isShippingMode)
    }
}
