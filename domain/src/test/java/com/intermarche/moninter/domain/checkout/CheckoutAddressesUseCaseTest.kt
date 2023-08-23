package com.intermarche.moninter.domain.checkout

import android.content.SharedPreferences
import com.intermarche.moninter.domain.account.address.UserAddresses
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.domain.account.address.toUserAddressTemplate
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.store.City
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryRepository
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.eq
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import com.intermarche.moninter.domain.account.Data as AccountData
import com.intermarche.moninter.domain.store.Data as StoreData

@RunWith(MockitoJUnitRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class CheckoutAddressesUseCaseTest {
    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule()

    @Mock
    lateinit var checkoutInfosRepository: CheckoutInfosRepository

    @Mock
    lateinit var userAddressesRepository: UserAddressesRepository

    @Mock
    lateinit var userLocalStoreRepository: UserLocalStoreRepository

    @Mock
    lateinit var deliveryRepository: DeliveryRepository

    @Mock
    private lateinit var mockPreferences: SharedPreferences

    @Mock
    lateinit var checkoutData: CheckoutData
    lateinit var useCase: CheckoutAddressesUseCase

    @Before
    fun setUp() {
        FeatureFlippingLocal.init(mockPreferences)
        FeatureFlippingLocal.isTesting = true
        given(checkoutData.isItmOnly).willAnswer { false }
        given(checkoutInfosRepository.checkoutData).willAnswer { checkoutData }
        useCase = CheckoutAddressesUseCase(
            checkoutInfosRepository,
            userAddressesRepository,
            userLocalStoreRepository,
            deliveryRepository,
        )
    }

    @Test
    fun should_have_drive_mode_when_itm_drive() {
        // Given
        given(checkoutInfosRepository.checkoutData).willReturn(
            Data.checkoutData.copy(
                chosenAccessMode = Store.AccessMode.DRIVE,
                pickedPackages = mutableMapOf(),
            ),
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
                                null,
                            ),
                        ),
                    ),
                ),
            ),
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
                                null,
                            ),
                        ),
                    ),
                ),
            ),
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
                                null,
                            ),
                        ),
                    ),
                ),
            ),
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
                pickedPackages = mutableMapOf(),
            ),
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
                                null,
                            ),
                        ),
                    ),
                ),
            ),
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
                                null,
                            ),
                        ),
                    ),
                ),
            ),
        )

        // When
        val isShippingMode = useCase.isShippingMode()

        // Then
        assertFalse(isShippingMode)
    }

    @Test
    fun should_propose_valid_candidate_address() = runTest {
        // Given
        val storeId = StoreData.store.id
        val cities = listOf(City(city = "Paris", postalCode = "75001"))
        given(userLocalStoreRepository.getLocalStore()).willReturn(StoreData.store)

        given(userAddressesRepository.getUserAddresses(eq(true))).willReturn(
            Single.just(
                UserAddresses(
                    billingAddresses = emptyList(),
                    shippingAddresses = listOf(AccountData.address),
                ),
            ),
        )

        // When
        val res = useCase.fetchCandidatesShippingAddresses()

        // Then
        res.onFailure { print(it) }
        assertTrue(res.isSuccess)
        assertTrue(res.getOrNull() is CheckoutAddressesUseCase.CandidateShippingAddress.ActiveAddress)
        assertEquals(
            AccountData.address,
            (res.getOrNull() as CheckoutAddressesUseCase.CandidateShippingAddress.ActiveAddress)
                .userAddress,
        )
    }

    @Test
    fun should_propose_billing_candidate_address() = runTest {
        // Given
        val storeId = StoreData.store.id
        val cities = listOf(City(city = "Paris", postalCode = "75011"))

        val billingAddress = AccountData.billingAddress.toUserAddressTemplate()
        given(userAddressesRepository.getBillingAddress()).willReturn(AccountData.billingAddress)

        given(userLocalStoreRepository.getLocalStore()).willReturn(StoreData.store)

        given(userAddressesRepository.getUserAddresses(eq(true))).willReturn(
            Single.just(
                UserAddresses(
                    billingAddresses = emptyList(),
                    shippingAddresses = emptyList(),
                ),
            ),
        )

        given(
            userAddressesRepository.getShippedCities(
                eq(storeId),
                eq(listOf(billingAddress)),
            ),
        )
            .willReturn(Result.success(cities))

        // When
        val res = useCase.fetchCandidatesShippingAddresses()

        // Then
        assertTrue(res.isSuccess)
        assertTrue(res.getOrNull() is CheckoutAddressesUseCase.CandidateShippingAddress.BillingAddress)
        assertEquals(
            billingAddress,
            (res.getOrNull() as CheckoutAddressesUseCase.CandidateShippingAddress.BillingAddress).billingAddress,
        )
    }

    @Test
    fun should_propose_other_candidate_address() = runTest {
        // Given
        val storeId = StoreData.store.id
        val cities = listOf(City(city = "Paris", postalCode = "75016"))

        val shippingAddresses = listOf(
            AccountData.address.copy(addressInfo = AccountData.address.addressInfo.copy(isValid = true)),
            AccountData.address.let {
                it.copy(
                    addressInfo = it.addressInfo.copy(zipCode = "75016"),
                    isMainAddress = false,
                )
            },
        )

        val billingAddress = AccountData.billingAddress.toUserAddressTemplate()
        given(userAddressesRepository.getBillingAddress()).willReturn(AccountData.billingAddress)

        given(userLocalStoreRepository.getLocalStore()).willReturn(StoreData.store)

        given(userAddressesRepository.getUserAddresses(eq(true))).willReturn(
            Single.just(
                UserAddresses(
                    billingAddresses = emptyList(),
                    shippingAddresses = shippingAddresses,
                ),
            ),
        )

        given(
            userAddressesRepository.getShippedCities(
                eq(storeId),
                eq(shippingAddresses + billingAddress),
            ),
        )
            .willReturn(Result.success(cities))

        // When
        val res = useCase.fetchCandidatesShippingAddresses()

        // Then
        assertTrue(res.isSuccess)
        print(res)
        assertTrue(res.getOrNull() is CheckoutAddressesUseCase.CandidateShippingAddress.OtherShippingAddress)
        assertEquals(
            shippingAddresses[0],
            (res.getOrNull() as CheckoutAddressesUseCase.CandidateShippingAddress.OtherShippingAddress).activeAddress,
        )
    }

    @Test
    fun should_propose_no_candidate_address() = runTest {
        // Given
        val storeId = StoreData.store.id
        val cities = emptyList<City>()

        val shippingAddresses = listOf(
            AccountData.address.copy(addressInfo = AccountData.address.addressInfo.copy(isValid = true)),
            AccountData.address.let {
                it.copy(
                    addressInfo = it.addressInfo.copy(zipCode = "75016"),
                    isMainAddress = false,
                )
            },
        )

        val billingAddress = AccountData.billingAddress.toUserAddressTemplate()
        given(userAddressesRepository.getBillingAddress()).willReturn(AccountData.billingAddress)

        given(userLocalStoreRepository.getLocalStore()).willReturn(StoreData.store)

        given(userAddressesRepository.getUserAddresses(eq(true))).willReturn(
            Single.just(
                UserAddresses(
                    billingAddresses = emptyList(),
                    shippingAddresses = shippingAddresses,
                ),
            ),
        )

        given(
            userAddressesRepository.getShippedCities(
                eq(storeId),
                eq(shippingAddresses + billingAddress),
            ),
        )
            .willReturn(Result.success(cities))

        // When
        val res = useCase.fetchCandidatesShippingAddresses()

        // Then
        assertTrue(res.isSuccess)
        assertTrue(res.getOrNull() is CheckoutAddressesUseCase.CandidateShippingAddress.None)
    }
}
